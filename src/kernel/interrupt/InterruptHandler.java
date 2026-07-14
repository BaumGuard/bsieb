package kernel.interrupt;

import kernel.io.keyboard.KeyboardProcessor;
import kernel.io.bluescreen.BluescreenStacktrace;
import kernel.io.bluescreen.BluescreenPagefault;
import kernel.io.keyboard.ControlKeys;
import kernel.Scheduler;
import kernel.io.mouse.MouseProcessor;

public class InterruptHandler {
    /*
    System error -> Show bluescreen with stacktrace
    */
    @SJC.Interrupt
    private static void InterruptHandler_03 () {
        int ebp = 0;
        MAGIC.inline( 0x89, 0x6D );
        MAGIC.inlineOffset( 1, ebp ); //mov [ebp+xx],ebp

        BluescreenStacktrace.show( ebp );
    }

    /*
    Page fault -> Show page fault bluescreen
    */
    @SJC.Interrupt
    private static void InterruptHandler_0E( int error_code ) {
        BluescreenPagefault.show( error_code );
        while( true );
    }

    @SJC.Interrupt
    private static void InterruptHandler_20 () {
        Interrupt.confirmInterrupt( false );
    }

    /*
    Keyboard
    */
    @SJC.Interrupt
    private static void InterruptHandler_21 () {
        byte input = MAGIC.rIOs8( 0x60 );

        if ( input == ControlKeys.F10 ) {
            Scheduler.killPrograms();
        }
        else {
            KeyboardProcessor.processNextByte( input );
        }
        Interrupt.confirmInterrupt( false );
    }

    /*
    Mouse
    */
    @SJC.Interrupt
    private static void InterruptHandler_2C () {
        MouseProcessor.addInputByte( MAGIC.rIOs8(0x60) );
        Interrupt.confirmInterrupt( true );
    }

}
