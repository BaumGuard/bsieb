package gui.elements;

import kernel.Kernel;
import gui.actions.Action;
import lib.Math;
import gui.Font;

/*
Slider to select a number on a number scale

A minimum, maximum value and default value should be set.
The minimum value is then displayed on the left side of the slider
and the maximum value on the right side of the slider
The slider knob can be dragged by the mouse and the slider
automatically determines the selected value.
Although the slider moves continuously, the selected value is
always an integer
*/

public class Slider extends GUIElement {
    public Slider( int x_ul, int y_ul, int width, int min_value, int max_value, int default_value ) {
        this.x_ul = x_ul;
        this.y_ul = y_ul;
        this.min_value = min_value;
        this.max_value = max_value;
        this.default_value = default_value;

        range = max_value - min_value;

        min_string_length = Math.integerLength( min_value );
        max_string_length = Math.integerLength( max_value );
        min_string_width = min_string_length * (Font.FONT_WIDTH+Font.SPACE_WIDTH);
        max_string_width = max_string_length * (Font.FONT_WIDTH+Font.SPACE_WIDTH);

        slider_width = width;
        box_height = Font.FONT_HEIGHT + 2*padding;
        box_width = slider_width + 4*padding + min_string_width + max_string_width;

        slider_ul_x = 2*padding + min_string_width;
        slider_ul_y = padding;
        slider_lr_x = slider_ul_x + slider_width;
        slider_lr_y = slider_ul_y + slider_height;

        x_lr = this.x_ul + box_width;
        y_lr = this.y_ul + box_height;

        knob_ul_x = 2*padding + min_string_width + (int)((double)(default_value-min_value)/(double)range*(slider_width - slider_height));
        knob_ul_y = padding;

        min_label_ul_x = padding;
        min_label_ul_y = padding;
        max_label_ul_x = 3*padding + slider_width + min_string_width;
        max_label_ul_y = padding;

        image = new int[box_height*box_width];
        knob = new int[slider_height*slider_height];

        // Box background
        for( int y = 0; y < box_height; y++ ) {
            for( int x = 0; x < box_width; x++ ) {
                image[y*box_width+x] = background_color;
            }
        }

        for( int x = 0; x < box_width; x++ ) {
            image[x] = margin_color;
            image[(box_height-1)*box_width+x] = margin_color;
        }

        for( int y = 0; y < box_height; y++ ) {
            image[y*box_width] = margin_color;
            image[y*box_width+box_width-1] = margin_color;
        }

        // Knob color
        for( int y = 0; y < slider_height; y++ ) {
            for( int x = 0; x < slider_height; x++ ) {
                knob[y*slider_height+x] = 0xDDDDDD;
            }
        }

        Font.printIntToArray( min_value, image, box_width, min_label_ul_x, min_label_ul_y, 0xFFFFFF );
        Font.printIntToArray( max_value, image, box_width, max_label_ul_x, max_label_ul_y, 0xFFFFFF );

        drawSliderPart();
    }


    public int getUpperLeftX() { return x_ul; }
    public int getUpperLeftY() { return y_ul; }
    public int getLowerRightX() { return x_lr; }
    public int getLowerRightY() { return y_lr; }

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
        clicked = false;
    }
    public boolean onClick( int x, int y ) {
        display();
        return true;
    }
    public void onDrag( int x, int y, int dx, int dy ) {
        if(
            (x > knob_ul_x && x <= knob_ul_x+slider_height &&
            y > knob_ul_y && y <= knob_ul_y+slider_height)
            ||
            (x > knob_ul_x && x <= knob_ul_x+slider_height && clicked)
        ) {
            if( !clicked ) clicked = true;

            if( knob_ul_x+dx > slider_ul_x && knob_ul_x+dx < slider_lr_x-slider_height ) {
                knob_ul_x += dx;
            }
            drawSliderPart();
            display();
            on_drag_action.execute();
        }
    }
    public void onUntouched( int x, int y ) {
        display();
    }

    public void display() {
        for( int y = 0; y < box_height; y++ ) {
            for( int x = 0; x < box_width; x++ ) {
                Kernel.vesa.setPixel( x+x_ul, y+y_ul, image[y*box_width+x] );
            }
        }
    }

    public int getValue() {
        double knob_ratio = (double)(knob_ul_x-slider_ul_x) / (double)(slider_width);
        return (int)( knob_ratio*range + min_value );
    }


    private void drawSliderPart() {
        // Slider background
        for( int y = slider_ul_y; y < slider_lr_y; y++ ) {
            for( int x = slider_ul_x; x < slider_lr_x; x++ ) {
                image[y*box_width+x] = 0x444444;
            }
        }

        for( int y = 0; y < slider_height; y++ ) {
            for( int x = 0; x < slider_height; x++ ) {
                image[(y+knob_ul_y)*box_width+x+knob_ul_x] = knob[y*slider_height+x];
            }
        }
    }


    /*----------------------------------------------------*/

    private int x_ul, y_ul, x_lr, y_lr;
    private int knob_ul_x, knob_ul_y;
    private int slider_width, slider_height = 12, box_width, box_height;
    private int slider_ul_x, slider_ul_y, slider_lr_x, slider_lr_y;
    private int padding = 8;
    private int min_value, max_value, default_value;
    private int[] image;
    private int[] knob;
    private int range;
    private int
        min_string_length, max_string_length,
        min_string_width, max_string_width;

    private int
        min_label_ul_x, min_label_ul_y,
        max_label_ul_x, max_label_ul_y;


    private boolean clicked = false;

    private Action
        on_hover_action = null,
        on_click_action = null,
        on_drag_action = null,
        on_untouched_action = null;
}
