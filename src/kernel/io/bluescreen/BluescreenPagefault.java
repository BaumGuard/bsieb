package kernel.io.bluescreen;

import kernel.io.Console;
import kernel.io.VGATextColors;
import kernel.memory.VirtualMemory;

public class BluescreenPagefault {

    public static void show( int error_code ) {
        Console.setColor( VGATextColors.GREY, VGATextColors.BLUE );
        Console.clearConsole();
        Console.print( "PAGE FAULT - " );

        if ( (error_code & 1) == 0 ) {
            Console.print( "Page not available " );
        }
        else {
            Console.print( "Writing not allowed " );
        }

        if ( (error_code & 2) >> 1 == 1 ) {
            Console.print( "(write)" );
        }
        else {
            Console.print( "(read)" );
        }

        Console.println();

        Console.print( "Error code: " );
        Console.printHex( (long)error_code );

        Console.println();

        Console.print( "CR2:        " );
        Console.printHex( (long)VirtualMemory.getCR2() );
    }
}
