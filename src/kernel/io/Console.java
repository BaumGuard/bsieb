package kernel.io;

import lib.Math;

public class Console {
    private static int vidMem = 0xB8000;
    private static byte color;

    private static int cursor_pos_x, cursor_pos_y;
    public static int screen_width, screen_height;
    private static int addr_start = 0xB8000, addr_end;
    private static int n_screen_bytes;
    private static int n_pixels;

    /*-----------------------------------------------------------------*/

    /*
    Initialize the console

    Args:
     - _screen_width    : Screen width in characters (in VGA typically 80)
     - _screen_height   : Screen height in characters (in VGA typically 25)
     - fg_color         : Foreground color (see kernel/io/VGATextColors.java)
     - bg_color         : Background color (see kernel/io/VGATextColors.java)
    */
    public static void initConsole( int _screen_width, int _screen_height, int fg_color, int bg_color ) {
        cursor_pos_x = 0;
        cursor_pos_y = 0;
        screen_width = _screen_width;
        screen_height = _screen_height;

        n_screen_bytes = 2*screen_width*screen_height;
        n_pixels = n_screen_bytes >> 1;
        addr_start = 0xB8000;
        addr_end   = addr_start + n_screen_bytes;

        color = (byte)( (bg_color << 4) | fg_color);
    }


    /*-----------------------------------------------------------------*/
    // SET OUTPUT OPTIONS

    /*
    Set the foreground and background color of the console

    Args:
     - fg_color         : Foreground color (see kernel/io/VGATextColors.java)
     - bg_color         : Background color (see kernel/io/VGATextColors.java)
    */
    public static void setColor( int fg, int bg ) {
        color = (byte)( fg | (bg << 4) );
    }

    /*
    Set the position of the cursor (origin in the upper-left corner)

     - newX : New x coordinate of the cursor
     - newY : New y coordinate of the cursor
    */
    public static void setCursor( int newX, int newY ) {
         int offset = 2 * (newY * screen_width + newX);

         if ( offset < n_screen_bytes ) {
            vidMem = addr_start + offset;
         }
         else {
            vidMem = addr_start;
            cursor_pos_x = 0;
            cursor_pos_y = 0;
            return;
         }

         cursor_pos_x = newX;
         cursor_pos_y = newY;

         int pos = cursor_pos_y * screen_width + cursor_pos_x;
         MAGIC.wIOs8( 0x3D4, (byte)0x0F );
         MAGIC.wIOs8( 0x3D5, (byte)(pos & 0xFF) );
         MAGIC.wIOs8( 0x3D4, (byte)0x0E );
         MAGIC.wIOs8( 0x3D5, (byte)((pos >> 8) & 0xFF) );
    }

    /*
    Move the cursor by dx/dy characters

    Args:
     - dx   : Number of characters to shift the cursor horizontally
     - dy   : Number of characters to shift the cursor vertically
    */
    public static void moveCursor( int dx, int dy ) {
        if (
            cursor_pos_x+dx >= 0 && cursor_pos_x+dx < screen_width &&
            cursor_pos_y+dy >= 0 && cursor_pos_y+dy < screen_height
        ) {
            setCursor( cursor_pos_x+dx, cursor_pos_y+dy );
        }
    }

    /*
    Move the cursor one character to the right
    */
    public static void moveCursorRight() {
        vidMem += 2;
        if ( vidMem > addr_end ) {
            vidMem = addr_start;
        }

        cursor_pos_x = ((vidMem-addr_start) / 2) % screen_width;
        cursor_pos_y = ((vidMem-addr_start) / 2) / screen_width;

        setCursor( cursor_pos_x, cursor_pos_y );
    }
    /*
    Move the cursor one character to the left
    */
    public static void moveCursorLeft() {
        vidMem -= 2;
        if ( vidMem < addr_start ) {
            vidMem = addr_start;
        }

        cursor_pos_x = ((vidMem-addr_start) / 2) % screen_width;
        cursor_pos_y = ((vidMem-addr_start) / 2) / screen_width;

        setCursor( cursor_pos_x, cursor_pos_y );
    }
    /*
    Move the cursor one character upwards
    */
    public static void moveCursorUp() {
        vidMem -= 2 * screen_width;
        if ( vidMem < addr_start ) {
            vidMem += 2 * screen_width;
        }

        cursor_pos_x = ((vidMem-addr_start) / 2) % screen_width;
        cursor_pos_y = ((vidMem-addr_start) / 2) / screen_width;

        setCursor( cursor_pos_x, cursor_pos_y );
    }
    /*
    Move the cursor one character downwards
    */
    public static void moveCursorDown() {
        vidMem += 2 * screen_width;
        if ( vidMem > addr_end ) {
            vidMem -= 2 * screen_width;
        }

        cursor_pos_x = ((vidMem-addr_start) / 2) % screen_width;
        cursor_pos_y = ((vidMem-addr_start) / 2) / screen_width;

        setCursor( cursor_pos_x, cursor_pos_y );
    }

    /*
    Delete all characters on the screen and color the screen
    with the currently set background color.
    Also moves the cursor to (0,0)
    */
    public static void clearConsole () {
        vidMem = addr_start;
        for ( int i = 0; i < n_pixels; i++ ) {
            MAGIC.wMem8( vidMem++, (byte)0 );
            MAGIC.wMem8( vidMem++, color );
        }
        setCursor( 0, 0 );
    }

    /*-----------------------------------------------------------------*/
    // STANDARD PRINTING FUNCTIONS

    public static void print( String str ) {
        for ( int i = 0; i < str.length(); i++ ) {
            print( str.charAt(i) );
        }
    }

    public static void print( char c ) {
        if ( c == '\n' ) {
            println();
            return;
        }

        MAGIC.wMem8( vidMem++, (byte)c );
        MAGIC.wMem8( vidMem++, color );

        if ( vidMem > addr_end ) {
            vidMem = addr_start;
        }

        cursor_pos_x = ((vidMem-addr_start) / 2) % screen_width;
        cursor_pos_y = ((vidMem-addr_start) / 2) / screen_width;

        setCursor( cursor_pos_x, cursor_pos_y );
    }

    public static void println() {
        setCursor( 0, cursor_pos_y+1 );
    }

    public static void println( boolean value ) {
        if ( value ) {
            println( "true" );
        }
        else {
            println( "false" );
        }
    }

    public static void print( long x ) {
        if ( x == 0 ) {
            print( '0' );
            return;
        }
        if ( x < 0 ) {
            print( '-' );
        }

        long x_abs   = Math.abs(x);
        long x_log10 = Math.log(x_abs, 10);

        long divider = (long)Math.pow( 10, x_log10 );

        for ( long i = 0; i <= x_log10; i++ ) {
            long cifre = x_abs / divider;
            print( (char)(cifre+48) );

            x_abs -= cifre * divider;
            divider /= 10;
        }
    }

    public static void print( double d, int dec_places ) {
        if ( d < 0.0 ) {
            d = -d;
            print( '-' );
        }

        long d_whole = (long) d;
        print( d_whole );

        long d_dec = (long)( (d - (double)d_whole) * Math.pow(10, dec_places) );
        print( '.' );

        for ( int i = dec_places-1; i >= 0; i-- ) {
            print( (char)( (int)(d_dec/Math.pow(10, i))%10+48) );
        }
    }

    public static void print( double d ) {
        print( d, 5 );
    }

    public static void println( char c ) {
        print( c );
        println();
    }

    public static void println( long l ) {
        print( l );
        println();
    }

    public static void println( double d ) {
        print( d );
        println();
    }

    public static void println( String str ) {
        print( str );
        println();
    }

    /*-----------------------------------------------------------------*/
    // PRINT HEXADECIMAL NUMBERS

    public static void printHex( long x ) {
        if ( x == 0 ) {
            print( '0' );
            return;
        }
        if ( x < 0 ) {
            print( '-' );
        }

        long x_abs = (int) Math.abs(x);
        long x_log16 = (int) Math.log(x_abs, 16);

        int divider = (int) Math.pow( 16, x_log16 );

        for ( int i = 0; i <= x_log16; i++ ) {
            long cifre = x_abs / divider;

            if ( cifre < 10 )
                print( (char)(cifre+48) );
            else
                print( (char)(cifre+87) );

            x_abs -= cifre * divider;
            divider /= 16;
        }
    }


    /*-----------------------------------------------------------------*/
    // PRINT BINARY NUMBERS

    public static void printBinary( long x ) {
        if ( x == 0 ) {
            print( '0' );
            return;
        }
        if ( x < 0 ) {
            print( '-' );
        }

        long x_abs  = (int) Math.abs(x);
        long x_log2 = (int) Math.log(x_abs, 2);

        int divider = (int) Math.pow( 2, x_log2 );

        for ( int i = 0; i <= x_log2; i++ ) {
            long cifre = x_abs / divider;

            if ( cifre == 0 )
                print( '0' );
            else
                print( '1' );

            x_abs -= cifre * divider;
            divider /= 2;
        }
    }


    /*-----------------------------------------------------------------*/
    // DEBUGGING FUNCTIONS

    /*
    Print a long value to the console at a specified position

    Args:
     - value    : Value to be printed to the console
     - base     : Numerical base of the number
     - len      : Maximum length of the outputted number
     - x        : x coordinate of the text start
     - y        : y coordinate of the text start
     - color    : Color of the outputted text (see kernel/io/VGATextColors.java)
    */
    public static void directPrintLong( long value, int base, int len, int x, int y, int color ) {
        setColor( (byte)(color & 0x07), (byte)((color & 0x70) >> 4) );
        setCursor( x, y );

        if ( value < 0 ) {
            print( '-' );
        }

        int n_places = (int) Math.log( Math.abs(value), base ) + 1;
        int n_leading_zeros = len - n_places;

        if ( value == 0 ) {
            n_leading_zeros--;
        }

        for ( int i = 0; i < n_leading_zeros; i++ ) {
            print( '0' );
        }

        switch( base ) {
            case 2:
                printBinary( Math.abs(value) );
                break;

            case 10:
                print( Math.abs(value) );
                break;

            case 16:
                printHex( Math.abs(value) );
                break;
        }
    }

    /*
    Print a character to the console at a specified position

    Args:
     - c        : Character to be printed to the console
     - x        : x coordinate of the text start
     - y        : y coordinate of the text start
     - _color   : Color of the outputted character (see kernel/io/VGATextColors.java)
    */
    public static void directPrintChar( char c, int x, int y, int color ) {
        setColor( (byte)(color & 0x07), (byte)((color & 0x70) >> 4) );
        setCursor( x, y );
        print( c );
    }

    /*
    Print a String to the console at a specified position

    Args:
     - s        : String to be printed to the console
     - x        : x coordinate of the text start
     - y        : y coordinate of the text start
     - _color   : Color of the outputted character (see kernel/io/VGATextColors.java)
    */
    public static void directPrintString( String s, int x, int y, int _color ) {
        int cursor_old_x = cursor_pos_x;
        int cursor_old_y = cursor_pos_y;
        int old_color = color;

        color = (byte)_color;
        setCursor( x, y );
        print( s );

        color = (byte)old_color;
        setCursor( cursor_old_x, cursor_old_y );
    }
}
