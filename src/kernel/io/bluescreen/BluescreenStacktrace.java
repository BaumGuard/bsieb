package kernel.io.bluescreen;

import kernel.io.Console;
import kernel.io.VGATextColors;
import symbols.SymbolInfo;
import symbols.SymbolResolver;

public class BluescreenStacktrace {

    public static void show( int ebp ) {
        Console.setColor( VGATextColors.GREY, VGATextColors.BLUE );
        Console.clearConsole();
        Console.setCursor( 0, 0 );

        Console.println( "BLUESCREEN" );
        Console.println();
        Console.println();

        Console.print( "Registers:" );

        Console.print( "\n  EAX " );
        Console.printHex( MAGIC.rMem32(ebp+32) );
        Console.print( "\n  ECX " );
        Console.printHex( MAGIC.rMem32(ebp+28) );
        Console.print( "\n  EDX " );
        Console.printHex( MAGIC.rMem32(ebp+24) );
        Console.print( "\n  EBX " );
        Console.printHex( MAGIC.rMem32(ebp+20) );
        Console.print( "\n  ESP " );
        Console.printHex( MAGIC.rMem32(ebp+16) );
        Console.print( "\n  EBP " );
        Console.printHex( MAGIC.rMem32(ebp+12) );
        Console.print( "\n  ESI " );
        Console.printHex( MAGIC.rMem32(ebp+8) );
        Console.print( "\n  EDI " );
        Console.printHex( MAGIC.rMem32(ebp+4) );
        Console.println();
        Console.println();

        int eip = MAGIC.rMem32( ebp+36 );



        Console.println( "Stacktrace:" );
        int count = 0;
        while ( ebp >= 0x61000 && ebp <= 0x9BFFC && count < 10 ) {
            Console.print( "  " );
            Console.print( (long)count );
            Console.print( ":    EIP " );
            Console.printHex( (long)eip );
            Console.setCursor( 22, count+14 );
            Console.print( "EBP " );
            Console.printHex( (long)ebp );
            Console.print( "  " );

            SymbolInfo syminfo = SymbolResolver.resolve( eip );

            if ( syminfo.syminfo_found ) {
                Console.print( syminfo.class_name );
                Console.print( '.' );
                Console.print( syminfo.method_name );
            }
            else {
                Console.print( "-- NOT RESOLVABLE --" );
            }

            Console.println();

            ebp = MAGIC.rMem32( ebp );
            eip = MAGIC.rMem32( ebp+4 );

            count++;
        }

        while (true);
    }
}
