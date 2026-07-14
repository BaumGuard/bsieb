package gui.elements;

import gui.actions.Action;
import gui.Font;

/*
Abstract representation of a GUI element

Currently the following elements are available:
 - Button
 - ColorScalePicker (Dropdown menu for color scales)
 - Dropdown menu (Dropdown menu for text)
 - Label
 - Slider
*/

public abstract class GUIElement {
    // Return the x/y coordinate of the upper-left/lower-right corner
    public abstract int getUpperLeftX();
    public abstract int getUpperLeftY();
    public abstract int getLowerRightX();
    public abstract int getLowerRightY();

    // Set the action handler to be run when detecing a
    // - hovering
    // - clicking
    // - dragging
    // - not touching
    // action
    public abstract void setHoverAction( Action action );
    public abstract void setClickAction( Action action );
    public abstract void setDragAction( Action action );
    public abstract void setUntouchedAction( Action action );

    public abstract void onHover( int x, int y );
    public abstract boolean onClick( int x, int y );
    public abstract void onDrag( int x, int y, int dx, int dy );
    public abstract void onUntouched( int x, int y );


    /*
    Display the GUI element in the specified position
    */
    public abstract void display();

    /*-------------------------------------------------------*/


    protected int
        background_color = 0x777777,
        hover_color      = 0x999999,
        margin_color     = 0xFFFFFF,
        label_color      = 0xFFFFFF,
        transparent      = -1;

    private int width, height;
    private int
        upper_left_x,  upper_left_y,
        lower_right_x, lower_right_y;

    private Action
        on_hover_action = null,
        on_click_action = null,
        on_drag_action = null,
        on_untouched_action = null;

    private int[] image;
}
