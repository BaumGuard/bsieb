package gui;

import gui.elements.GUIElement;

/*
Event handler to check whether a GUI element is clicked, dragged
or hovered over. If so, the GUI element triggers the corresponding
action.
*/

public class GUIEventHandler {
    /*
    Initialize the event handler
    */
    public static void init() {
        elements = new GUIElement[elements_arr_length];
    }

    /*
    Add a GUI element to the list of elements
    */
    public static void addGUIElement( GUIElement element ) {
         elements[n_elements++] = element;
    }

    /*
    Check if the cursor is located inside or outside a GUI element
    and perform the corresponding action.
    Therefore the function checks whether the cursor is between the
    upper-left and lower-right corner of the element.

    Args:
     - cursor_x     : x coordinate of the cursor tip
     - cursor_y     : y coordinate of the cursor tip
     - dx           : Relative horizontal movement of the cursor
                      (used for dragging)
     - dy           : Relative vertical movement of the cursor
                      (used for dragging)
     - event_type   : Event type (HOVER, CLICK, DRAG, UNTOUCHED)
                      (see gui/EventTypes.java)

    Returns:
     - Boolean flag : True if an event (HOVER, CLICK, DRAG) was noticed
                      and an action was triggered
                      False if no event was noticed and no action except
                      for UNTOUCHED was triggered
    */
    public static boolean checkAndTrigger( int cursor_x, int cursor_y, int dx, int dy, int event_type ) {
        boolean found_element = false;

        for ( int i = 0; i < n_elements; i++ ) {
            int x_in_element = cursor_x - elements[i].getUpperLeftX();
            int y_in_element = cursor_y - elements[i].getUpperLeftY();

            if (
                cursor_x >= elements[i].getUpperLeftX()  &&
                cursor_x <= elements[i].getLowerRightX() &&
                cursor_y >= elements[i].getUpperLeftY()  &&
                cursor_y <= elements[i].getLowerRightY()
            )
            {
                switch( event_type ) {
                    case EventTypes.HOVER:
                        elements[i].onHover( x_in_element, y_in_element );
                        found_element = true;
                        break;

                    case EventTypes.CLICK:
                        boolean status = elements[i].onClick( x_in_element, y_in_element );
                        found_element = status;
                        break;

                    case EventTypes.DRAG:
                        elements[i].onDrag( x_in_element, y_in_element, dx, dy );
                        found_element = true;
                        break;
                }


            }
            else {
                elements[i].onUntouched( x_in_element, y_in_element );
            }
        }

        return found_element;
    } /* checkAndTrigger() */


    /*------------------------------------------------------------*/


    private static GUIElement[] elements;
    private static int elements_arr_length = 20;
    private static int n_elements = 0;
}
