package programs;

import kernel.io.Console;

/*
Program for running an infinite loop to test Task Break

After starting qemu press any key except for F10 to start the loop
Interrupt the loop by pressing F10
*/
public class InfiniteLoop extends Program {
    public void init() {}
    public void update( boolean from_keyboard, byte byte1, byte byte2, byte byte3 ) {
        Console.println( "INFINITE LOOP RUNNING" );

        while( true );
    }
}
