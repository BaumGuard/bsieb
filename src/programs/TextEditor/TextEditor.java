package programs.TextEditor;

import programs.Program;
import kernel.io.Console;
import kernel.io.VGATextColors;
import kernel.io.keyboard.ControlKeys;

/*
Text editor for writing and editing text on the screen

Offers two modes (Toggle with F10):
 - Insert mode: Insert text between to characters
 - Overwrite mode: Overwrite the successive characters
*/

public class TextEditor extends Program {
    final static int SYMBOL_BUFFER_SIZE = 2000;
    public static TextChar[] symbols;

    static int start = 0;   // Array index of the first character
    static int end = 0;     // Array index of the last character

    static int cursor_pos = 0;  // Array index of the current cursor position in the list

    static int next_free = 1;   // Array index to the next free element in the array
    static int array_end = 1;   // Largest current array index

    static int first_deleted_field = -1;    // Array index of the first deleted element (for linking the deleted elements)
    static int prev_deleted_field = -1;

    static boolean insert_mode_enabled = true;


    /*
    Initialize the text editor and place the cursor in the top left corner
    */
    public void init() {
        symbols = new TextChar[SYMBOL_BUFFER_SIZE];

        for ( int i = 0; i < SYMBOL_BUFFER_SIZE; i++ ) {
            symbols[i] = new TextChar();
        }

        // Set the end element
        symbols[0].prev = '\0';
        symbols[0].prev = -1;
        symbols[0].next = -1;

        printTextScreen();
    }


    /*
    Receive user input from the scheduler and act accordingly
    */
    public void update( boolean from_keyboard, byte byte1, byte byte2, byte byte3 ) {
        switch( byte1 ) {
            case ControlKeys.CHAR_DELETE:
                deleteSymbol( true ); break;

            case ControlKeys.CHAR_ARROW_LEFT:
                moveCursorLeft(); break;

            case ControlKeys.CHAR_ARROW_RIGHT:
                moveCursorRight(); break;

            case ControlKeys.CHAR_CTRL_I:
                switchToInsertMode(); break;

            case ControlKeys.CHAR_CTRL_O:
                switchToOverwriteMode(); break;

            case ControlKeys.CHAR_CTRL_ARROW_LEFT:
                do {
                    moveCursorLeft();
                }
                while (
                    symbols[cursor_pos].symbol != ' ' &&
                    symbols[cursor_pos].symbol != ControlKeys.CHAR_ENTER &&
                    cursor_pos != start
                );
                break;

            case ControlKeys.CHAR_CTRL_ARROW_RIGHT:
                do {
                    moveCursorRight();
                }
                while (
                    symbols[cursor_pos].symbol != ' ' &&
                    symbols[cursor_pos].symbol != ControlKeys.CHAR_ENTER &&
                    cursor_pos != end
                );
                break;

            default:
                if ( byte1 != 0 ) {
                    addSymbol( byte1 );
                }
                break;
        }

        printTextScreen();
    }

    /*
    Move the cursor one character to the left (no wrap around)
    */
    public static void moveCursorLeft() {
        if ( symbols[cursor_pos].prev != -1 ) {
            cursor_pos = symbols[cursor_pos].prev;
            Console.moveCursorLeft();
        }
    }

    /*
    Move the cursor one character to the right (no wrap around)
    */
    public static void moveCursorRight() {
        if ( symbols[cursor_pos].next != -1 ) {
            cursor_pos = symbols[cursor_pos].next;
            Console.moveCursorRight();
        }
    }

    /*
    Insert or overwrite a symbol at the current cursor position
    */
    public static void addSymbol( char c ) {
        if ( insert_mode_enabled ) {
            if ( cursor_pos == start ) {
                symbols[next_free].prev = -1;
                symbols[next_free].next = cursor_pos;
                symbols[cursor_pos].prev = next_free;
                start = next_free;
            }

            else {
                symbols[next_free].prev = symbols[cursor_pos].prev;
                symbols[next_free].next = cursor_pos;
                symbols[ symbols[cursor_pos].prev ].next = next_free;
                symbols[cursor_pos].prev = next_free;
            }

            symbols[next_free].symbol = c;
            //next_free++;
        }

        else {
            if ( cursor_pos == start && array_end == 1 ) {
                symbols[next_free].prev = -1;
                symbols[next_free].next = cursor_pos;
                symbols[cursor_pos].prev = next_free;
                start = next_free;
                symbols[next_free].symbol = c;
                next_free++;
            }

            else if ( cursor_pos == end ) {
                symbols[next_free].prev = symbols[cursor_pos].prev;
                symbols[next_free].next = cursor_pos;
                symbols[ symbols[cursor_pos].prev ].next = next_free;
                symbols[cursor_pos].prev = next_free;
                symbols[next_free].symbol = c;
                next_free++;
            }

            else {
                symbols[cursor_pos].symbol = c;

                if ( symbols[cursor_pos].next != -1 ) {
                    cursor_pos = symbols[cursor_pos].next;
                }
            }
        }

        // Determine the next unoccupied array index
        if ( first_deleted_field != -1 ) {
            next_free = first_deleted_field;

            if ( symbols[first_deleted_field].next != -1 ) {
                first_deleted_field = symbols[first_deleted_field].next;
            }
            else {
                next_free = ++array_end;
                first_deleted_field = -1;
                prev_deleted_field = -1;
            }
        }
        else {
            next_free = ++array_end;
        }
    }

    /*
    Delete the symbol at the current cursor position
    */
    public static void deleteSymbol( boolean before_cursor ) {
        int deleted_field;

        if ( before_cursor ) {
            deleted_field = symbols[cursor_pos].prev;

            if ( symbols[cursor_pos].prev == start ) {
                symbols[ symbols[cursor_pos].prev ].next = -1;
                symbols[cursor_pos].prev = -1;
                start = cursor_pos;
            }
            else if ( cursor_pos != start ) {
                int old_cursor_pos = cursor_pos;
                cursor_pos = symbols[cursor_pos].prev;
                symbols[ symbols[cursor_pos].prev ].next = symbols[cursor_pos].next;
                symbols[ symbols[cursor_pos].next ].prev = symbols[cursor_pos].prev;
                symbols[cursor_pos].next = -1;
                symbols[cursor_pos].prev = -1;
                cursor_pos = old_cursor_pos;
            }
            else {
                return;
            }
        }

        else {
            deleted_field = cursor_pos;

            if ( cursor_pos == start ) {
                cursor_pos = symbols[cursor_pos].next;
                symbols[ symbols[cursor_pos].prev ].next = -1;
                symbols[cursor_pos].prev = -1;
                start = cursor_pos;
            }
            else if ( cursor_pos != end ) {
                int new_cursor_pos = symbols[cursor_pos].next;
                symbols[ symbols[cursor_pos].prev ].next = symbols[cursor_pos].next;
                symbols[ symbols[cursor_pos].next ].prev = symbols[cursor_pos].prev;
                cursor_pos = new_cursor_pos;
            }
            else {
                return;
            }
        }


        // Chaining the deleted elements for reusing them
        if ( first_deleted_field == -1 ) {
            first_deleted_field = deleted_field;
        }

        if ( prev_deleted_field == -1 ) {
            prev_deleted_field = deleted_field;
        }
        else {
            symbols[prev_deleted_field].next = deleted_field;
            prev_deleted_field = deleted_field;
        }

    }


    public static void switchToInsertMode() {
        insert_mode_enabled = true;
    }
    public static void switchToOverwriteMode() {
        insert_mode_enabled = false;
    }


    /*
    Update the text screen
    */
    public static void printTextScreen() {
        Console.clearConsole();
        Console.setCursor( 0, 0 );

        int cursor_x = 0;
        int cursor_y = 0;

        boolean cursor_pos_found = false;

        int it = start;
        while( symbols[it].symbol != '\0' ) {
            if ( symbols[it].symbol == (char)ControlKeys.CHAR_ENTER ) {
                Console.println();
            }
            else {
                Console.print( symbols[it].symbol );
            }


            if ( it == cursor_pos ) {
                cursor_pos_found = true;
            }

            if ( !cursor_pos_found ) {
                if ( symbols[it].symbol == ControlKeys.CHAR_ENTER ) {
                    cursor_y++;
                    cursor_x = 0;
                }
                else {
                    cursor_x++;
                }
            }

            it = symbols[it].next;
        }

        if ( insert_mode_enabled )
            Console.directPrintString( "INSERT MODE - PRESS CTRL+O FOR OVERWRITE MODE", 0, Console.screen_height-1, VGATextColors.GREY | VGATextColors.BG_BLUE );
        else
            Console.directPrintString( "OVERWRITE MODE - PRESS CTRL+I FOR INSERT MODE", 0, Console.screen_height-1, VGATextColors.GREY | VGATextColors.BG_BLUE );

        Console.setCursor( cursor_x, cursor_y );
    }
}
