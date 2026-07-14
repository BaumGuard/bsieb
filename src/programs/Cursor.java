package programs;

import kernel.io.keyboard.ControlKeys;
import kernel.Kernel;

/*
Mouse cursor
*/

public class Cursor extends Program {
    private int cursor_x, cursor_y;
    private int width=640, height=480, image_height;
    private double speed = 1.0;
    private int keyboard_cursor_step = 10;

    private boolean restore_background = true;

    private int[] cursor_background;

    private static int[] CURSOR = {
        1,0,0,0,0,0,0,0,
        1,1,0,0,0,0,0,0,
        1,1,1,0,0,0,0,0,
        1,1,1,1,0,0,0,0,
        1,1,1,1,1,1,0,0,
        1,1,1,1,1,1,1,0,
        1,1,1,1,1,1,1,1,
        1,1,1,1,1,1,0,0,
        1,1,1,1,1,0,0,0,
        1,1,0,1,1,0,0,0,
        0,0,0,0,1,1,0,0,
        0,0,0,0,1,1,0,0,
        0,0,0,0,0,1,1,0,
        0,0,0,0,0,1,1,0,
        0,0,0,0,0,0,0,0,
        0,0,0,0,0,0,0,0
    };

    /*
    Initialize the mouse cursor and draw it in the center of the screen
    */
    public void init() {
        cursor_x = width / 2;
        cursor_y = image_height / 2;

        cursor_background = new int[16*8];

        saveCursorBackground();
        drawCursor();
    }

    /*
    Configure the screen for the cursor

    Args:
     - _width       : Width of the screen in pixels
     - _height      : Total height of the screen in pixels
     - _use_height  : Height of the screen part used to draw the fractal
    */
    public void configure( int _width, int _total_height, int _use_height ) {
        width = _width;
        height = _total_height;
        image_height = _use_height;
    }

    /*
    Receive user input from the scheduler and act accordingly
    */
    public void update( boolean from_keyboard, byte byte1, byte byte2, byte byte3 ) {
        if( restore_background )
            restoreCursorBackground();

        if( !from_keyboard ) {
            if( cursor_x+(int)(byte2*speed) >= 0 && cursor_x+(int)(byte2*speed) < width ) {
                cursor_x += (int)( byte2 * speed );
            }
            if( cursor_y+(int)(byte3*speed) >= 0 && cursor_y+(int)(byte3*speed) < height ) {
                cursor_y += (int)( byte3 * speed );
            }
        }
        else {
            switch( byte1 ) {
                case ControlKeys.CHAR_ARROW_LEFT:
                    if( cursor_x - keyboard_cursor_step > 0 ) {
                        cursor_x -= keyboard_cursor_step;
                    }
                    break;

                case ControlKeys.CHAR_ARROW_RIGHT:
                    if( cursor_x + keyboard_cursor_step < width ) {
                        cursor_x += keyboard_cursor_step;
                    }
                    break;

                case ControlKeys.CHAR_ARROW_UP:
                    if( cursor_y - keyboard_cursor_step > 0 ) {
                        cursor_y -= keyboard_cursor_step;
                    }
                    break;

                case ControlKeys.CHAR_ARROW_DOWN:
                    if( cursor_y + keyboard_cursor_step < height ) {
                        cursor_y += keyboard_cursor_step;
                    }
                    break;
            }
        }

        enableRestoreBackground();

        saveCursorBackground();
        drawCursor();
    }

    /*
    Set a speed factor for the cursor
    The offsets from the mouse movement are multiplied by the
    factor to make the cursor move slower or faster.

    If speed is <1 then the cursor moves slower
    If speed is >1 the the cursor moves faster
    */
    public void setSpeed( double speed ) {
        this.speed = speed;
    }

    /*
    Return the number of pixels the cursor moves when
    pressing the arrow keys
    */
    public int getKeyboardCursorSpeed() {
        return keyboard_cursor_step;
    }

    public int getCursorX() { return cursor_x; }
    public int getCursorY() { return cursor_y; }

    /*
    Draw the cursor on the screen
    */
    public void drawCursor() {
        for( int y = 0; y < 16; y++ ) {
            for( int x = 0; x < 8; x++ ) {
                if( CURSOR[y*8+x] != 0 )
                    Kernel.vesa.setPixel( x+cursor_x, y+cursor_y, CURSOR[y*8+x]*0xFFFFFF );
            }
        }
    }

    /*
    Remove the cursor from the screen and set all pixels in the
    region of the cursor to black
    */
    public void deleteCursor() {
        for( int y = cursor_y; y < cursor_y+16; y++ ) {
            for( int x = cursor_x; x < cursor_x+8; x++ ) {
                Kernel.vesa.setPixel( x, y, 0 );
            }
        }
    }

    /*
    Put the cursor to the center of the screen
    */
    public void setCursorToCenter() {
        cursor_x = width / 2;
        cursor_y = image_height / 2;
    }

    /*
    Save the cursor's background for restoring it when the cursor
    moves to another position.

    IMPORTANT:
    This function should be called before drawing the cursor!
    */
    public void saveCursorBackground() {
        for ( int y = 0; y < 16; y++ ) {
            for ( int x = 0; x < 8; x++ ) {
                cursor_background[y*8+x] =
                    Kernel.vesa.getPixel( x+cursor_x, y+cursor_y );
            }
        }
    }

    /*
    Restore the saved cursor background to the current cursor position
    */
    public void restoreCursorBackground() {
        int idx = 0;
        for ( int y = 0; y < 16; y++ ) {
            for ( int x = 0; x < 8; x++ ) {
                Kernel.vesa.setPixel( x+cursor_x, y+cursor_y, cursor_background[idx++] );
            }
        }
    }

    public void disableRestoreBackground() {
        restore_background = false;
    }
    public void enableRestoreBackground() {
        restore_background = true;
    }
}
