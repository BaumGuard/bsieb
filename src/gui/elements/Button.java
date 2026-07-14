package gui.elements;

import gui.actions.Action;
import gui.Font;
import kernel.Kernel;

/*
Button class

Creates a button with a label.
The background becomes brighter when hovering over it
An action to be performed when the button is clicked can be
set using an implementation of the Action class.
*/

public class Button extends GUIElement {
    public Button( int upper_left_x, int upper_left_y, String label ) {
        this.label = label;
        int label_length = label.length();

        width  = label_length * (Font.FONT_WIDTH + Font.SPACE_WIDTH) + 2*padding + 2;
        label_width = label_length * (Font.FONT_WIDTH + Font.SPACE_WIDTH);
        height = Font.FONT_HEIGHT + 2*padding + 2;

        this.upper_left_x = upper_left_x;
        this.upper_left_y = upper_left_y;
        lower_right_x = upper_left_x + width;
        lower_right_y = upper_left_y + height;

        label_start_x = upper_left_x + padding;
        label_start_y = upper_left_y + padding + Font.FONT_HEIGHT;

        image = new int[width*height];

        // Coloring the Background
        for ( int y = 0; y < height; y++ ) {
            for ( int x = 0; x < width; x++ ) {
                image[y*width+x] = background_color;
            }
        }

        // Horizontal margins
        for ( int x = 0; x < width; x++ ) {
            image[x] = margin_color;
            image[(height-1)*width+x] = margin_color;
        }

        // Vertical margins
        for ( int y = 0; y < height; y++ ) {
            image[y*width] = margin_color;
            image[y*width+width-1] = margin_color;
        }

        // Round corners
        for ( int y = 0; y < 5; y++ ) {
            for ( int x = 0; x < 5; x++ ) {
                if ( CORNER_UPPER_LEFT[y*corner_radius+x] == 1 ) {
                    image[ y*width+x ] = margin_color;
                }
                else if ( CORNER_UPPER_LEFT[y*corner_radius+x] == -1 ) {
                    image[ y*width+x ] = transparent;
                }

                if ( CORNER_UPPER_RIGHT[y*corner_radius+x] == 1 ) {
                    image[ y*width+width-corner_radius+x ] = margin_color;
                }
                else if ( CORNER_UPPER_RIGHT[y*corner_radius+x] == -1 ) {
                    image[ y*width+width-corner_radius+x ] = transparent;
                }

                if ( CORNER_LOWER_LEFT[y*corner_radius+x] == 1 ) {
                    image[ (y+height-corner_radius)*width+x ] = margin_color;
                }
                else if ( CORNER_LOWER_LEFT[y*corner_radius+x] == -1 ) {
                    image[ (y+height-corner_radius)*width+x ] = transparent;
                }

                if ( CORNER_LOWER_RIGHT[y*corner_radius+x] == 1 ) {
                    image[ (y+height-corner_radius)*width+width-corner_radius+x ] = margin_color;
                }
                else if ( CORNER_LOWER_RIGHT[y*corner_radius+x] == -1 ) {
                    image[ (y+height-corner_radius)*width+width-corner_radius+x ] = transparent;
                }
            }
        }

        Font.printToArray( label, image, width, padding+1, padding+1, label_color );
    }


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
        for ( int _y = 0; _y < height; _y++ ) {
            for ( int _x = 0; _x < width; _x++ ) {
                if ( image[_y*width+_x] == background_color ) {
                    image[ _y*width+_x ] = hover_color;
                }
            }
        }
        display();
    }

    public void onUntouched( int x, int y ) {
        for ( int _y = 0; _y < height; _y++ ) {
            for ( int _x = 0; _x < width; _x++ ) {
                if ( image[_y*width+_x] == hover_color ) {
                    image[ _y*width+_x ] = background_color;
                }
            }
        }
        display();
    }

    public boolean onClick( int x, int y ) {
        if ( on_click_action != null ) {
            on_click_action.execute();
        }

        return true;
    }

    public void onDrag( int x, int y, int dx, int dy ) {}

    public void display() {
        for ( int y = 0; y < height; y++ ) {
            for ( int x = 0; x < width; x++ ) {
                if ( image[y*width+x] > -1 ) {
                    Kernel.vesa.setPixel( upper_left_x+x, upper_left_y+y, image[y*width+x] );
                }
            }
        }
    }

    public int getUpperLeftX() { return upper_left_x; }
    public int getUpperLeftY() { return upper_left_y; }
    public int getLowerRightX() { return lower_right_x; }
    public int getLowerRightY() { return lower_right_y; }

    /*---------------------------------------------------------------------*/

    private String label;
    private int label_width;
    private int label_start_x, label_start_y;

    private int corner_radius = 5;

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



    /*---------------------------------------------------------------------*/


    private static int[] CORNER_UPPER_LEFT = {
        -1,-1, 1, 1, 1,
        -1, 1, 1, 0, 0,
         1, 1, 0, 0, 0,
         1, 0, 0, 0, 0,
         1, 0, 0, 0, 0
    };

    private static int[] CORNER_UPPER_RIGHT = {
        1, 1, 1,-1,-1,
        0, 0, 1, 1,-1,
        0, 0, 0, 1, 1,
        0, 0, 0, 0, 1,
        0, 0, 0, 0, 1
    };

    private static int[] CORNER_LOWER_LEFT = {
         1, 0, 0, 0, 0,
         1, 0, 0, 0, 0,
         1, 1, 0, 0, 0,
        -1, 1, 1, 0, 0,
        -1,-1, 1, 1, 1
    };

    private static int[] CORNER_LOWER_RIGHT = {
        0, 0, 0, 0, 1,
        0, 0, 0, 0, 1,
        0, 0, 0, 1, 1,
        0, 0, 1, 1,-1,
        1, 1, 1,-1,-1
    };
}
