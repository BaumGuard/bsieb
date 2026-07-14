package kernel.io.keyboard;

import kernel.Scheduler;

/*
Class for processing input bytes from the keyboard
and sending them to the scheduler.
*/

public class KeyboardProcessor {

    private static boolean
        capital         = false,
        shift_pressed   = false,
        ctrl_pressed    = false,
        esc_pressed     = false;

    private static byte recent_byte;
    private static boolean extended = false;


    /*
    Process a byte coming from the keyboard and if the input
    for one symbol is complete send it to the scheduler
    */
    public static void processNextByte( byte new_byte ) {
        int scancode = new_byte & ~0x80;
        char read_char = '\0';
        byte byte2 = 0, byte3 = 0;

        // Check if the key was pressed or released
        if ( (byte)(new_byte & 0x80) != 0 ) {
            switch( (byte)(scancode & 0xFF) ) {
                case ControlKeys.SHIFT_LEFT:
                    capital = false; shift_pressed = false; break;

                case ControlKeys.SHIFT_RIGHT:
                    capital = false; shift_pressed = false; break;

                case ControlKeys.CTRL:
                    ctrl_pressed = false; break;

                case ControlKeys.ESC:
                    esc_pressed = false; break;
            }
            return;
        }


        if( !extended ) {
            // Only one byte
            if( new_byte <= 0xDF ) {
                switch( (byte)(scancode & 0xFF) ) {
                    case ControlKeys.CAPS_LOCK:
                        capital = !capital; break;

                    case ControlKeys.SHIFT_LEFT:
                        capital = true; shift_pressed = true; break;

                    case ControlKeys.SHIFT_RIGHT:
                        capital = true; shift_pressed = true; break;

                    case ControlKeys.ENTER:
                        read_char = (char)ControlKeys.CHAR_ENTER; break;

                    case ControlKeys.DELETE:
                        read_char = (char)ControlKeys.CHAR_DELETE; break;

                    case ControlKeys.CTRL:
                        ctrl_pressed = true; break;

                    case ControlKeys.ESC:
                        esc_pressed = true; break;

                    case ControlKeys.LEFT_ARROW:
                        read_char = (char)ControlKeys.CHAR_ARROW_LEFT;
                        byte2 = -1;
                        break;

                    case ControlKeys.RIGHT_ARROW:
                        read_char = (char)ControlKeys.CHAR_ARROW_RIGHT;
                        byte2 = 1;
                        break;

                    case ControlKeys.UP_ARROW:
                        read_char = (char)ControlKeys.CHAR_ARROW_UP;
                        byte3 = -1;
                        break;

                    case ControlKeys.DOWN_ARROW:
                        read_char = (char)ControlKeys.CHAR_ARROW_DOWN;
                        byte3 = 1;
                        break;


                    default: //Other keys
                        if ( capital )
                            read_char = KeyboardLayouts.SCANCODES_DE[KeyboardLayouts.UPPER][scancode];
                        else
                            read_char = KeyboardLayouts.SCANCODES_DE[KeyboardLayouts.LOWER][scancode];
                        break;
                }
            }
/*
            // More than 1 byte (extended)
            else if( new_byte == 0xE0 ) {
                extended = true;
            }*/
        }


        if ( ctrl_pressed && shift_pressed && esc_pressed ) {
            MAGIC.inline( 0xCC );
        }

        else if ( ctrl_pressed && (read_char=='i' || read_char == 'I') ) {
            read_char = (char)ControlKeys.CHAR_CTRL_I;
        }

        else if ( ctrl_pressed && (read_char=='o' || read_char=='O') ) {
            read_char = (char)ControlKeys.CHAR_CTRL_O;
        }

        else if ( ctrl_pressed && read_char == ControlKeys.CHAR_ARROW_LEFT ) {
            read_char = (char)ControlKeys.CHAR_CTRL_ARROW_LEFT;
        }

        else if ( ctrl_pressed && read_char == ControlKeys.CHAR_ARROW_RIGHT ) {
            read_char = (char)ControlKeys.CHAR_CTRL_ARROW_RIGHT;
        }

        else if ( ctrl_pressed && (read_char == 'c' || read_char == 'C') ) {
            Scheduler.killPrograms();
        }

        // If the symbol info is complete use the scheduler to distribute
        // the symbol to the running programs
        if( !extended )
            Scheduler.notifyPrograms( true, (byte)read_char, byte2, byte3 );
    }
}

