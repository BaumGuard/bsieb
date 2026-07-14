package kernel;

import programs.Program;
import kernel.io.Console;

/*
The scheduler has a list of programs and notifies
all programs in case user input from the keyboard or mouse arrives.
The input data given to the programs are usually preprocessed
by the keyboard and mouse processor to allow for easier processing.

Keyboard:
The class KeyboardProcessor converts the input bytes into the
corresponding symbol and a bunch of special symbols defined in
kernel/io/keyboard/ControlKeys.java
The information is only conveyed in byte1 and byte2/byte3 can be ignored

Mouse:
The class Mouse multiplies the movement offsets by a speed factor
In this case all three bytes contain information
*/

public class Scheduler {
    private static Program[] programs;
    private static int programs_arr_idx = 0;
    private static int N_MAX_PROGRAMS = 10;

    private static int ebp, esp;

    public static boolean scheduler_running;

    private static boolean memory_allocated = false;


    public static void init() {
        // Allocate memory for the programs the scheduler
        // should work with
        if ( !memory_allocated ) {
            programs = new Program [N_MAX_PROGRAMS];
            memory_allocated = true;
        }

        for ( int i = 0; i < N_MAX_PROGRAMS; i++ ) {
            programs[i] = null;
        }

        // Save the EBP and ESP registers
        MAGIC.inline(0x89, 0x2D); MAGIC.inlineOffset(4, ebp); //mov [addr(v1)],ebp
        MAGIC.inline(0x89, 0x25); MAGIC.inlineOffset(4, esp); //mov [addr(v1)],esp
    }

    /*
    Add a program to the list of programs so that the scheduler can
    notifiy the programs when the user has pressed a key
    */
    public static void addProgram( Program program ) {
        int idx;
        boolean place_found = false;

        for ( idx = 0; idx < N_MAX_PROGRAMS; idx++ ) {
            if ( programs[idx] == null ) {
                place_found = true;
                break;
            }
        }

        if ( place_found )
            programs[idx] = program;
        else
            return;

        programs[idx].init();

        //return programs[idx];
    }

    /*
    Remove a program from the list of programs so that the scheduler
    doesn't notify it anymore
    */
    public static void removeProgram( int idx ) {
        if ( idx < N_MAX_PROGRAMS ) {
            programs[idx] = null;
        }
    }

    /*
    Kill all running programs when F10 is pressed
    */
    public static void killPrograms() {
        for ( int i = 0; i < N_MAX_PROGRAMS; i++ ) {
            removeProgram( i );
        }

        scheduler_running = false;
        Console.println( "KILLING ALL PROGRAMS" );

        // Restore the EBP and ESP registers
        MAGIC.inline(0x8B, 0x2D); MAGIC.inlineOffset(4, ebp); //mov ebp,[addr(v1)]
        MAGIC.inline(0x8B, 0x25); MAGIC.inlineOffset(4, esp); //mov esp,[addr(v1)]
    }


    /*
    Send the character entered by the user to the programs
    (also includes special keys like Enter, Delete and Arrow keys)
    */
    public static void notifyPrograms( boolean from_keyboard, byte byte1, byte byte2, byte byte3 ) {
        for ( int i = 0; i < N_MAX_PROGRAMS; i++ ) {
            if ( programs[i] != null ) {
                programs[i].update( from_keyboard, byte1, byte2, byte3 );
            }
        }
    }
}
