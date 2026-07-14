package gui.elements;

import gui.actions.Action;
import gui.Font;
import kernel.Kernel;
import kernel.io.Console;
import programs.FractalZoomer.ColorGradient;

/*
Drop down menu for color scales.

Instead of text the entries of this menu are color scales
displayed as bars.
The menu is not expanded by default and can be expanded by
clicking on it. The background color of the entries becomes
brighter when hovering over it.
A color scale can be selected by clicking it.

An action to be performed when an entry is selected can be set
by using an implementation of the Action class

This GUI element determines the selected entry internally.
The function getSelectedEntry() returns the selected entry index.

The entries for the color scale picker are hard-coded and use the
color scales defined in programs/FractalZoomer/ColorGradient.java
*/

public class ColorScalePicker extends GUIElement {
    public ColorScalePicker( int x_ul, int y_ul, int default_entry ) {
        selected_entry = default_entry;
        n_entries = ColorGradient.getNumberOfScales();

        entry_height        = Font.FONT_HEIGHT + 2*padding + 1;
        width               = color_scale_length + 3*padding + Font.FONT_HEIGHT;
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

        // Color scale entries
        int entry_start_x = padding;
        int entry_start_y = padding + (Font.FONT_HEIGHT-color_scale_height) / 2;

        for ( int y = 0; y < color_scale_height; y++ ) {
            for ( int x = 0; x < color_scale_length; x++ ) {
                image[(y+entry_start_y)*width+x+padding] = ColorGradient.rainbow( x*2 );
            }
        }
        for ( int x = padding-1; x < padding+color_scale_length+1; x++ ) {
            image[(entry_start_y-1)*width+x] = 0xFFFFFF;
            image[(entry_start_y+padding-1)*width+x] = 0xFFFFFF;
        }
        for ( int y = entry_start_y-1; y < entry_start_y+padding; y++ ) {
            image[y*width+entry_start_x-1] = 0xFFFFFF;
            image[y*width+entry_start_x+color_scale_length] = 0xFFFFFF;
        }
        entry_start_y += entry_height;

        for ( int y = 0; y < color_scale_height; y++ ) {
            for ( int x = 0; x < color_scale_length; x++ ) {
                image[(y+entry_start_y)*width+x+padding] = ColorGradient.other_colorscale( x*2 );
            }
        }
        for ( int x = padding-1; x < padding+color_scale_length+1; x++ ) {
            image[(entry_start_y-1)*width+x] = 0xFFFFFF;
            image[(entry_start_y+padding-1)*width+x] = 0xFFFFFF;
        }
        for ( int y = entry_start_y-1; y < entry_start_y+padding; y++ ) {
            image[y*width+entry_start_x-1] = 0xFFFFFF;
            image[y*width+entry_start_x+color_scale_length] = 0xFFFFFF;
        }
        entry_start_y += entry_height;

        for ( int y = 0; y < color_scale_height; y++ ) {
            for ( int x = 0; x < color_scale_length; x++ ) {
                image[(y+entry_start_y)*width+x+padding] = ColorGradient.greyscale( x*2 );
            }
        }
        for ( int x = padding-1; x < padding+color_scale_length+1; x++ ) {
            image[(entry_start_y-1)*width+x] = 0xFFFFFF;
            image[(entry_start_y+padding-1)*width+x] = 0xFFFFFF;
        }
        for ( int y = entry_start_y-1; y < entry_start_y+padding; y++ ) {
            image[y*width+entry_start_x-1] = 0xFFFFFF;
            image[y*width+entry_start_x+color_scale_length] = 0xFFFFFF;
        }
        entry_start_y += entry_height;

        for ( int y = 0; y < color_scale_height; y++ ) {
            for ( int x = 0; x < color_scale_length; x++ ) {
                image[(y+entry_start_y)*width+x+padding] = ColorGradient.blue( x*2 );
            }
        }
        for ( int x = padding-1; x < padding+color_scale_length+1; x++ ) {
            image[(entry_start_y-1)*width+x] = 0xFFFFFF;
            image[(entry_start_y+padding-1)*width+x] = 0xFFFFFF;
        }
        for ( int y = entry_start_y-1; y < entry_start_y+padding; y++ ) {
            image[y*width+entry_start_x-1] = 0xFFFFFF;
            image[y*width+entry_start_x+color_scale_length] = 0xFFFFFF;
        }
        entry_start_y += entry_height;


        for ( int y = 0; y < color_scale_height; y++ ) {
            for ( int x = 0; x < color_scale_length; x++ ) {
                image[(y+entry_start_y)*width+x+padding] = ColorGradient.iceCrystal( x*2 );
            }
        }
        for ( int x = padding-1; x < padding+color_scale_length+1; x++ ) {
            image[(entry_start_y-1)*width+x] = 0xFFFFFF;
            image[(entry_start_y+padding-1)*width+x] = 0xFFFFFF;
        }
        for ( int y = entry_start_y-1; y < entry_start_y+padding; y++ ) {
            image[y*width+entry_start_x-1] = 0xFFFFFF;
            image[y*width+entry_start_x+color_scale_length] = 0xFFFFFF;
        }
        entry_start_y += entry_height;


        entry_start_y = selected_entry * entry_height;
        for ( int i = entry_height; i < entry_start_y+entry_height; i++ ) {
            for ( int x = 0; x < width; x++ ) {
                if ( image[i*width+x] == background_color ) {
                    image[i*width+x] = hover_color;
                }
            }
        }

        // Set the default entry
        entry_start_y = n_entries * entry_height + padding + (Font.FONT_HEIGHT-color_scale_height) / 2 + 1;

        for ( int y = 0; y < color_scale_height; y++ ) {
            for ( int x = 0; x < color_scale_length; x++ ) {
                image[(y+entry_start_y)*width+x+padding] = ColorGradient.rainbow( (int)(x*2) );
            }
        }
        for ( int x = padding-1; x < padding+color_scale_length+1; x++ ) {
            image[(entry_start_y-1)*width+x] = 0xFFFFFF;
            image[(entry_start_y+padding-1)*width+x] = 0xFFFFFF;
        }
        for ( int y = entry_start_y-1; y < entry_start_y+padding; y++ ) {
            image[y*width+entry_start_x-1] = 0xFFFFFF;
            image[y*width+entry_start_x+color_scale_length] = 0xFFFFFF;
        }


        // Draw the arrow
        entry_start_x = color_scale_length + 2*padding;
        entry_start_y = n_entries * entry_height + padding;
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
    } /* ColorScalePicker() */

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

        int _selected_entry = (int)( ((double)y / (double)height) * (n_entries+1) );
        if( _selected_entry < n_entries && !expanded )
            return false;

        selected_entry = _selected_entry;

        // Find the entry pointed to by the cursor
        selected_entry = (int)( ((double)y / (double)height) * (n_entries+1) );

        int
            entry_start_x = padding,
            entry_start_y = n_entries*entry_height+padding+2+3;

        if ( selected_entry < n_entries ) {
            entry_start_x = padding;
            entry_start_y = n_entries * entry_height + padding + (Font.FONT_HEIGHT-color_scale_height) / 2 + 1;

            switch( selected_entry ) {
                case ColorGradient.RAINBOW:
                    for ( int _y = 0; _y < color_scale_height; _y++ ) {
                        for ( int _x = 0; _x < color_scale_length; _x++ ) {
                            image[(_y+entry_start_y)*width+_x+padding] = ColorGradient.rainbow( _x*2 );
                        }
                    }
                    break;

                case ColorGradient.OTHER_COLORSCALE:
                    for ( int _y = 0; _y < color_scale_height; _y++ ) {
                        for ( int _x = 0; _x < color_scale_length; _x++ ) {
                            image[(_y+entry_start_y)*width+_x+padding] = ColorGradient.other_colorscale( _x*2 );
                        }
                    }
                    break;

                case ColorGradient.GREYSCALE:
                    for ( int _y = 0; _y < color_scale_height; _y++ ) {
                        for ( int _x = 0; _x < color_scale_length; _x++ ) {
                            image[(_y+entry_start_y)*width+_x+padding] = ColorGradient.greyscale( _x*2 );
                        }
                    }
                    break;

                case ColorGradient.BLUE:
                    for ( int _y = 0; _y < color_scale_height; _y++ ) {
                        for ( int _x = 0; _x < color_scale_length; _x++ ) {
                            image[(_y+entry_start_y)*width+_x+padding] = ColorGradient.blue( _x*2 );
                        }
                    }
                    break;

                case ColorGradient.ICE_CRYSTAL:
                    for ( int _y = 0; _y < color_scale_height; _y++ ) {
                        for ( int _x = 0; _x < color_scale_length; _x++ ) {
                            image[(_y+entry_start_y)*width+_x+padding] = ColorGradient.iceCrystal( _x*2 );
                        }
                    }
                    break;
            } /* switch( selected_entry ) */
        } /* if ( selected_entry < n_entries ) */

        entry_start_x = color_scale_length + 2*padding;
        entry_start_y = n_entries * entry_height + padding;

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

        int display_height = height;
        if ( !expanded ) {
            display_height -= select_block_height;
        }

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


    private void saveBackground() {
        for ( int y = 0; y < select_block_height; y++ ) {
            for ( int x = 0; x < width; x++ ) {
                background[y*width+x] = Kernel.vesa.getPixel( x+upper_left_x, y+upper_left_y );
            }
        }
    } /* saveBackground() */

    private void restoreBackground() {
        for ( int y = 0; y < select_block_height; y++ ) {
            for ( int x = 0; x < width; x++ ) {
                Kernel.vesa.setPixel( x+upper_left_x, y+upper_left_y, background[y*width+x] );
            }
        }
    } /* restoreBackground() */


    public int getSelectedEntry() {
        return selected_entry;
    }

    public int getUpperLeftX() { return upper_left_x; }
    public int getUpperLeftY() { return upper_left_y; }
    public int getLowerRightX() { return lower_right_x; }
    public int getLowerRightY() { return lower_right_y; }


    /*---------------------------------------------------------*/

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


    /*---------------------------------------------------------*/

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
    private int[] background;

    private int color_scale_length = 128;
    private int color_scale_height = 9;
    private int entry_height;
    private int select_block_height;
    private int n_entries;
    private int selected_entry = 0;

    private boolean expanded = false;
    private boolean clicked = false;
    private boolean restore_background = true;

}
