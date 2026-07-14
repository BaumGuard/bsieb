package gui.elements;

import gui.actions.Action;
import gui.Font;
import kernel.Kernel;

/*
Text label

The label text is given as a String and the maximum length
can be set in case the text length changes.
*/

public class Label extends GUIElement {
    public Label( int ul_x, int ul_y, String label, int max_label_length ) {
        if( label.length() > max_label_length ) {
            max_label_length = label.length();
        }

        max_text_length = max_label_length;

        width = max_label_length*(Font.FONT_WIDTH+Font.SPACE_WIDTH) + 2*padding;
        height = Font.FONT_HEIGHT + 2*padding;

        upper_left_x = ul_x;
        upper_left_y = ul_y;
        lower_right_x = upper_left_x + width;
        lower_right_y = upper_left_y + height;

        image = new int[width*height];

        for( int y = 0; y < height; y++ ) {
            for( int x = 0; x < width; x++ ) {
                image[y*width+x] = label_background_color;
            }
        }

        Font.printToArray( label, image, width, padding, padding, label_color );
    } /* Label() */

    public void setText( char[] _text ) {
        text = _text;

        if ( text.length > max_text_length ) {
            return;
        }

        for ( int y = 0; y < height; y++ ) {
            for( int x = 0; x < width; x++ ) {
                image[y*width+x] = label_background_color;
            }
        }

        Font.printToArray( text, image, width, padding, padding, label_color );
    } /* setText() */

    public char[] getText() {
        return text;
    }

    public void onHover( int x, int y ) {}

    public void onUntouched( int x, int y ) {
        display();
    }

    public boolean onClick( int x, int y ) { return true; }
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


    /*--------------------------------------------------------------*/


    private int width, height;
    private int
        upper_left_x,  upper_left_y,
        lower_right_x, lower_right_y;

    private int label_background_color = 0x555555;

    private char[] text;

    private int padding = 0;

    private Action
        on_hover_action = null,
        on_click_action = null,
        on_drag_action = null,
        on_untouched_action = null;

    private int max_text_length;

    private int[] image;

}

