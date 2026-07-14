package gui.elements;

import gui.actions.Action;
import gui.Font;
import kernel.Kernel;
import kernel.io.Console;

/*
Drop down menu with text

The entries should be given as an array of Strings and a
default entry should be set by the user.
The menu is not expanded by default and can be expanded by
clicking on it. The background color of the entries becomes
brighter when hovering over it.
An entry can be selected by clicking on it.

An action to be performed when an entry is selected can be set
by using an implementation of the Action class

This GUI element determines the selected entry internally.
The function getSelectedEntry() returns the selected entry index.
*/

public class DropDown extends GUIElement {
    public DropDown( int x_ul, int y_ul, String[] entries, int default_entry ) {
        this.entries   = entries;
        selected_entry = default_entry;
        n_entries      = entries.length;

        // Find the longest string length
        int max_string_length = entries[0].length();
        for ( int i = 1; i < n_entries; i++ ) {
            if ( entries[i].length() > max_string_length ) {
                max_string_length = entries[i].length();
            }
        }

        text_field_width = max_string_length * (Font.FONT_WIDTH + Font.SPACE_WIDTH);
        entry_height     = Font.FONT_HEIGHT + 2*padding + 1;

        width               = text_field_width + 3*padding + 12;
        height              = n_entries*entry_height + 2 + entry_height-1;
        select_block_height = n_entries * entry_height + 1;

        upper_left_x  = x_ul;
        upper_left_y  = y_ul - select_block_height;
        lower_right_x = x_ul + width;
        lower_right_y = upper_left_y + height;

        image = new int[height*width];
        background = new int[select_block_height*width];

        // Background color
        for ( int y = 0; y < height; y++ ) {
            for ( int x = 0; x < width; x++ ) {
                image[y*width+x] = background_color;
            }
        }

        // Horizontal separation lines
        for ( int y = 1; y < n_entries; y++ ) {
            for ( int x = 0; x < width; x++ ) {
                image[(y*entry_height)*width+x] = 0xFFFFFF;
            }
        }

        for ( int y = 0; y < 2; y++ ) {
            for ( int x = 0; x < width; x++ ) {
                image[(y+n_entries*entry_height)*width+x] = 0xFFFFFF;
            }
        }

        // Entries
        int entry_start_y = padding;

        for ( int entry = 0; entry < n_entries; entry++ ) {
            Font.printToArray( entries[entry], image, width, padding, entry_start_y, 0xFFFFFF );
            entry_start_y += entry_height;
        }

        entry_start_y = selected_entry * entry_height;
        for ( int i = entry_height; i < entry_start_y+entry_height; i++ ) {
            for ( int x = 0; x < width; x++ ) {
                if ( image[i*width+x] == background_color ) {
                    image[i*width+x] = hover_color;
                }
            }
        }

        // Set the default entry
        entry_start_y = n_entries * entry_height + padding + 2;
        Font.printToArray( entries[selected_entry], image, width, padding, entry_start_y, label_color );


        // Draw the arrow
        int entry_start_x = text_field_width + 2*padding;
        for ( int y = 0; y < Font.FONT_HEIGHT; y++ ) {
            for ( int x = 0; x < Font.FONT_HEIGHT; x++ ) {
                if ( ARROW[y*12+x] == 1 ) {
                    image[(entry_start_y+y)*width+x+entry_start_x] = 0xFFFFFF;
                }
            }
        }

        // Margin around the image opener
        entry_start_y = n_entries * entry_height;
        for ( int y = entry_start_y; y < height; y++ ) {
            image[y*width] = 0xFFFFFF;
            image[y*width+width-1] = 0xFFFFFF;
        }

        for ( int x = 0; x < width; x++ ) {
            image[(height-1)*width+x] = 0xFFFFFF;
        }

        saveBackground();
    } /* DropDown() */

    public void display() {
        if( clicked && !expanded && restore_background )
            restoreBackground();

        int start_y = 0;
        if ( !expanded ) {
            start_y = select_block_height;
        }

        for ( int y = start_y; y < height; y++ ) {
            for ( int x = 0; x < width; x++ ) {
                if ( image[y*width+x] > -1 ) {
                    Kernel.vesa.setPixel( upper_left_x+x, upper_left_y+y, image[y*width+x] );
                }
            }
        }

        restore_background = true;
    } /* display() */

    public void onHover( int x, int y ) {
        // Find the entry pointed to by the cursor
        int entry = (int)( ((double)y / (double)height) * (n_entries+1) );
        if( entry > n_entries ) {
            return;
        }

        int entry_upper_y = entry * entry_height;
        int entry_lower_y = entry_upper_y + entry_height;

        // Reset the background color first
        for ( int _y = 0; _y < height; _y++ ) {
            for ( int _x = 0; _x < width; _x++ ) {
                if ( image[_y*width+_x] == hover_color ) {
                    image[_y*width+_x] = background_color;
                }
            }
        }

        // Color the entry pointed to by the cursor
        for ( int _y = entry_upper_y; _y < entry_lower_y; _y++ ) {
            for ( int _x = 0; _x < width; _x++ ) {
                if ( image[_y*width+_x] == background_color ) {
                    image[_y*width+_x] = hover_color;
                }
            }
        }

        restore_background = false;
        display();
    } /* onHover() */

    public boolean onClick( int x, int y ) {
        clicked = true;

        // Find the entry pointed to by the cursor
        int _selected_entry = (int)( ((double)y / (double)height) * (n_entries+1) );
        if( _selected_entry < n_entries && !expanded )
            return false;

        selected_entry = _selected_entry;

        int entry_start_x, entry_start_y;

        if ( selected_entry < n_entries ) {
            entry_start_y = n_entries * entry_height + 2;

            for ( int _y = 0; _y < entry_height-2; _y++ ) {
                for ( int _x = 1; _x < width-1; _x++ ) {
                    image[(_y+entry_start_y)*width+_x] = background_color;
                }
            }

            entry_start_y += padding - 1;
            Font.printToArray( entries[selected_entry], image, width, padding, entry_start_y, label_color );
        }

        entry_start_x = text_field_width + 2*padding;
        entry_start_y = n_entries * entry_height + padding + 2;


        expanded = !expanded;

        for ( int _y = 0; _y < Font.FONT_HEIGHT; _y++ ) {
            for ( int _x = 0; _x < Font.FONT_HEIGHT; _x++ ) {
                image[(entry_start_y+_y)*width+_x+entry_start_x] = background_color;
            }
        }

        if ( expanded ) {
            saveBackground();

            for ( int _y = 0; _y < Font.FONT_HEIGHT; _y++ ) {
                for ( int _x = 0; _x < Font.FONT_HEIGHT; _x++ ) {
                    if ( ARROW[(11-_y)*12+_x] == 1 ) {
                        image[(entry_start_y+_y)*width+_x+entry_start_x] = 0xFFFFFF;
                    }
                }
            }
        }
        else {
            for ( int _y = 0; _y < Font.FONT_HEIGHT; _y++ ) {
                for ( int _x = 0; _x < Font.FONT_HEIGHT; _x++ ) {
                    if ( ARROW[_y*12+_x] == 1 ) {
                        image[(entry_start_y+_y)*width+_x+entry_start_x] = 0xFFFFFF;
                    }
                }
            }
        }

        if( on_click_action != null && selected_entry < n_entries ) {
            on_click_action.execute();
        }

        display();

        return true;
    } /* onClick() */

    public void onUntouched( int x, int y ) {
        if ( !expanded )
            saveBackground();

        for ( int _y = 0; _y < height; _y++ ) {
            for ( int _x = 0; _x < width; _x++ ) {
                if ( image[_y*width+_x] == hover_color ) {
                    image[_y*width+_x] = background_color;
                }
            }
        }

        display();
    } /* onUntouched() */

    public void onDrag( int x, int y, int dx, int dy ) {}


    public void setHoverAction( Action action ) {
        on_hover_action = action;
    }
    public void setClickAction( Action action ) {
        on_click_action = action;
    }
    public void setDragAction( Action action ) {
        on_drag_action = action;
    }
    public void setUntouchedAction( Action action ) {
        on_untouched_action = action;
    }




    private void saveBackground() {
        for ( int y = 0; y < select_block_height; y++ ) {
            for ( int x = 0; x < width; x++ ) {
                background[y*width+x] = Kernel.vesa.getPixel( x+upper_left_x, y+upper_left_y );
            }
        }
    }

    private void restoreBackground() {
        for ( int y = 0; y < select_block_height; y++ ) {
            for ( int x = 0; x < width; x++ ) {
                Kernel.vesa.setPixel( x+upper_left_x, y+upper_left_y, background[y*width+x] );
            }
        }
    }

    public int getSelectedEntry() {
        return selected_entry;
    }

    public int getUpperLeftX() { return upper_left_x; }
    public int getUpperLeftY() { return upper_left_y; }
    public int getLowerRightX() { return lower_right_x; }
    public int getLowerRightY() { return lower_right_y; }


    public void enableRestoreBackground() {
        restore_background = true;
    }
    public void disableRestoreBackground() {
        restore_background = false;
    }


    private static int[] ARROW = {
        0,0,0,0,0,1,1,0,0,0,0,0,
        0,0,0,0,0,1,1,0,0,0,0,0,
        0,0,0,0,0,1,1,0,0,0,0,0,
        0,0,0,0,1,1,1,1,0,0,0,0,
        0,0,0,0,1,1,1,1,0,0,0,0,
        0,0,0,1,1,1,1,1,1,0,0,0,
        0,0,0,1,1,1,1,1,1,0,0,0,
        0,0,1,1,1,1,1,1,1,1,0,0,
        0,0,1,1,1,1,1,1,1,1,0,0,
        0,1,1,1,1,1,1,1,1,1,1,0,
        0,1,1,1,1,1,1,1,1,1,1,0,
        1,1,1,1,1,1,1,1,1,1,1,1
    };


    /*---------------------------------------------------------------*/


    private int width, height;
    private int
        upper_left_x,  upper_left_y,
        lower_right_x, lower_right_y;

    private int padding = 10;

    private Action
        on_hover_action = null,
        on_click_action = null,
        on_drag_action = null,
        on_untouched_action = null;

    private int[] image;
    private String[] entries;
    private int[] background;

    private int text_field_width;
    private int entry_height;
    private int select_block_height;
    private int n_entries;
    private int selected_entry = 0;

    private boolean expanded = false;
    private boolean clicked = false;
    private boolean restore_background = true;
}
