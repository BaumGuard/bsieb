package kernel.io.mouse;

import kernel.Scheduler;

/*
Class for processing input bytes from the mouse and
sending the mouse status and movement to be scheduler.
*/

public class MouseProcessor {
    private static byte[] mouse_input;
    private static int idx = 0;

    private static boolean
        left_button_pressed   = false,
        right_button_pressed  = false,
        middle_button_pressed = false;

    private static double speed = 1.0;

    /*
    Initialize and enable the mouse interrupts
    */
    public static void init( double _speed ) {
        // Enable auxiliary devices
        MAGIC.wIOs8( 0x64, (byte)0xA8 );

        // Get Compaq status byte
        MAGIC.wIOs8( 0x64, (byte)0x20 );
        byte status = (byte)( MAGIC.rIOs8( 0x60 ) | 2 ); // 2: Enable IRQ12

        // Set Compaq status byte
        MAGIC.wIOs8( 0x64, (byte)0x60 );
        MAGIC.wIOs8( 0x60, status );

        // Enable automatic packet sending by the mouse
        MAGIC.wIOs8( 0x64, (byte)0xD4 );
        MAGIC.wIOs8( 0x60, (byte)0xF4 );
        status = MAGIC.rIOs8( 0x60 );

        speed = _speed;
        mouse_input = new byte[3];
    }

    /*
    Process an input byte from the mouse
    If the third byte has arrived, the information
    is sent to the scheduler.
    */
    public static void addInputByte( byte input ) {
        mouse_input[idx++] = input;
        if( idx >= 3 ) {
            if( (mouse_input[0] & 1) != 0 )
                left_button_pressed = true;
            else
                left_button_pressed = false;

            if( (mouse_input[0] & 2) != 0 )
                right_button_pressed = true;
            else
                right_button_pressed = false;

            if( (mouse_input[0] & 4) != 0 )
                middle_button_pressed = true;
            else
                middle_button_pressed = false;

            Scheduler.notifyPrograms( false, mouse_input[0], (byte)(mouse_input[1]*speed), (byte)(-mouse_input[2]*speed) );

            idx = 0;
        }
    }
}
