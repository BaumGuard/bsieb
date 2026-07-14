package gui.elements;

import gui.actions.Action;
import kernel.Kernel;

/*
Background that "contains" the GUI elements

Elements of this type should be created before any other
GUI elements, since they would otherways overwrite the other
GUI elements.
*/

public class GUIContainer extends GUIElement {

    public GUIContainer( int ul_x, int ul_y, int _width, int _height, int _color ) {
        width = _width;
        height = _height;
        color = _color;

        upper_left_x = ul_x;
        upper_left_y = ul_y;
        lower_right_x = upper_left_x + width;
        lower_right_y = upper_left_y + height;

        image = new int[width*height];

        for( int y = 0; y < height; y++ ) {
            for( int x = 0; x < width; x++ ) {
                image[y*width+x] = color;
            }
        }
    }

    public void display() {
        for( int y = 0; y < height; y++ ) {
            for( int x = 0; x < width; x++ ) {
                Kernel.vesa.setPixel( x+upper_left_x, y+upper_left_y, image[y*width+x] );
            }
        }
    }


    public int getUpperLeftX() { return upper_left_x; }
    public int getUpperLeftY() { return upper_left_y; }
    public int getLowerRightX() { return lower_right_x; }
    public int getLowerRightY() { return lower_right_y; }

    public void setHoverAction( Action action ) {}
    public void setClickAction( Action action ) {}
    public void setDragAction( Action action ) {}
    public void setUntouchedAction( Action action ) {}

    public void onHover( int x, int y ) {}
    public boolean onClick( int x, int y ) { return true; }
    public void onDrag( int x, int y, int dx, int dy ) {}
    public void onUntouched( int x, int y ) {
        if( rerender )
            display();

        rerender = false;
    }

    public void enableRerendering() {
        rerender = true;
    }

    public void disableRerendering() {
        rerender = false;
    }


    /*--------------------------------------------------------*/


    private int width, height;
    private int
        upper_left_x,  upper_left_y,
        lower_right_x, lower_right_y;

    private int color;

    private int[] image;

    private boolean rerender = false;

}
