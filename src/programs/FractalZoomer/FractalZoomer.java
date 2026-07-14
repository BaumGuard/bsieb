package programs.FractalZoomer;

import gui.*;
import gui.actions.*;
import gui.elements.*;
import lib.Math;
import kernel.io.keyboard.ControlKeys;
import kernel.Kernel;
import programs.Program;

/*
GUI for controlling the fractal zoom

Offers the following features
 - Select between three fractal types (Mandelbrot, Multibrot 3, Burning Ship)
 - Select between a variety of color scales for rendering
 - Select the maximum number of iterations to be performed
 - Select the resolution reduction factor (decimation)
 - Select a zoom speed
 - Zoom in and out of a fractal using mouse clicks or the + or - button on the
   keyboard
 - Zoom in/out at the point the cursor is poiting to

The GUI elements are rendered separately from the fractal. After every zoom
the elements are rendered from new.
*/

public class FractalZoomer extends Program {
    // State variables
    private static int width, total_height, use_height;
    private static double aspect;
    private static int cursor_x, cursor_y;
    private static int cursor_speed = 10;

    private static int fractal_type = Fractal.MANDELBROT;
    private static int color_scale  = ColorGradient.RAINBOW;
    private static int iterations   = 128;
    private static int decimate     = 1;
    private static int zoom_speed   = 2;

    private static double
        center_x = -0.5, center_y = 0.0,
        radius = 1.75;

    // GUI Components
    public static GUIContainer container;
    public static GUIContainer zoom_container;

    public static DropDown fractal_type_picker;
    public static Label fractal_type_label;
    private static String[] entries = {"MANDELBROT", "BURNING SHIP", "MULTIBROT 3"};

    public static ColorScalePicker color_scale_picker;
    public static Label color_scale_label;
    private static String color_scale_label_text = "COLOR SCALE";

    public static Button iterations_plus_button;
    public static Button iterations_minus_button;
    public static Label iterations_description_label;
    public static Label iterations_label;
    public static char[] iterations_label_text;

    public static Button decimate_plus_button;
    public static Button decimate_minus_button;
    public static Label decimate_description_label;
    public static Label decimate_label;
    public static char[] decimate_label_text;

    public static Slider zoom_slider;
    public static Label zoom_label;

    /*-----------------------------------------------------------------------*/

    /*
    Initialize the screen and the GUI elements and add them to the event handler
    */
    public void init() {
        Fractal.init( width, use_height );
        setFractalType( Fractal.MANDELBROT );
        drawFractal();

        iterations_label_text = new char[3];
        Math.intToString( iterations, iterations_label_text );

        decimate_label_text = new char[3];
        Math.intToString( decimate, decimate_label_text );


        // Initialize the GUI elements
        container                    = new GUIContainer( 0, 410, 640, 70, 0x555555 );

        iterations_minus_button      = new Button( 350, 420, "-" );
        iterations_label             = new Label( 390, 431, "   ", 3 );
        iterations_plus_button       = new Button( 425, 420, "+" );
        iterations_description_label = new Label( 350, 460, "ITERATIONS", 0 );

        decimate_minus_button        = new Button( 480, 420, "-" );
        decimate_label               = new Label( 510, 431, "   ", 2 );
        decimate_plus_button         = new Button( 555, 420, "+" );
        decimate_description_label   = new Label( 480, 460, "DECIMATION", 0   );

        color_scale_picker           = new ColorScalePicker( 160, 420, 0 );
        fractal_type_picker          = new DropDown( 10, 420, entries, 0 );
        color_scale_label            = new Label( 160, 460, "COLOR SCALE", 0 );
        fractal_type_label           = new Label( 10, 460, "FRACTAL TYPE", 0  );

        zoom_container               = new GUIContainer( 425, 0, 215, 60, 0x555555 );
        zoom_slider                  = new Slider( 430, 25, 150, 1, 15, 2 );
        zoom_label                   = new Label( 430, 5, "ZOOM SPEED", 0 );


        // Configure the GUI elements
        fractal_type_picker.setClickAction( new FractalSelectAction() );
        color_scale_picker.setClickAction( new ColorScaleSelectAction() );
        zoom_slider.setDragAction( new ZoomSpeedSelectAction() );
        iterations_minus_button.setClickAction( new IterationsMinusButtonAction() );
        iterations_label.setText( iterations_label_text );
        iterations_plus_button.setClickAction( new IterationsPlusButtonAction() );
        decimate_minus_button.setClickAction( new DecimateMinusButtonAction() );
        decimate_label.setText( decimate_label_text );
        decimate_plus_button.setClickAction( new DecimatePlusButtonAction() );


        // Add GUI elements to the event handler
        GUIEventHandler.init();
        GUIEventHandler.addGUIElement( container );
        GUIEventHandler.addGUIElement( iterations_minus_button );
        GUIEventHandler.addGUIElement( iterations_label );
        GUIEventHandler.addGUIElement( iterations_plus_button );
        GUIEventHandler.addGUIElement( iterations_description_label );
        GUIEventHandler.addGUIElement( decimate_minus_button );
        GUIEventHandler.addGUIElement( decimate_label );
        GUIEventHandler.addGUIElement( decimate_plus_button );
        GUIEventHandler.addGUIElement( decimate_description_label );
        GUIEventHandler.addGUIElement( fractal_type_picker );
        GUIEventHandler.addGUIElement( color_scale_picker );
        GUIEventHandler.addGUIElement( color_scale_label );
        GUIEventHandler.addGUIElement( fractal_type_label );
        GUIEventHandler.addGUIElement( zoom_container );
        GUIEventHandler.addGUIElement( zoom_slider );
        GUIEventHandler.addGUIElement( zoom_label );


        // Display the GUI elements
        container.display();
        iterations_minus_button.display();
        iterations_label.display();
        iterations_plus_button.display();
        iterations_description_label.display();
        decimate_minus_button.display();
        decimate_label.display();
        decimate_plus_button.display();
        decimate_description_label.display();
        fractal_type_picker.display();
        color_scale_picker.display();
        color_scale_label.display();
        fractal_type_label.display();
        zoom_container.display();
        zoom_slider.display();
        zoom_label.display();
    } /* init() */

    /*
    Configure the fractal zoomer

    Args:
     - _width       : Width of the screen in pixels
     - _height      : Total height of the screen in pixels
     - _use_height  : Height of the screen part used to draw the fractal
    */
    public void configure( int _width, int _total_height, int _use_height ) {
        width = _width;
        total_height = _total_height;
        use_height = _use_height;
        aspect = (double)width / (double)use_height;
    } /* configure() */

    /*
    Receive user input from the scheduler and act accordingly
    */
    public void update( boolean from_keyboard, byte byte1, byte byte2, byte byte3 ) {
        int
            cursor_x = Kernel.cursor.getCursorX(),
            cursor_y = Kernel.cursor.getCursorY();

        int kbd_speed = Kernel.cursor.getKeyboardCursorSpeed();

        if( !from_keyboard ) {
            setCenterInPixel( byte2, byte3 );
        }
        else {
            setCenterInPixel( byte2*kbd_speed, byte3*kbd_speed );
        }

        boolean status = true;

        if( !from_keyboard ) {
            if( (byte1 & 1) != 0 || (byte1 & 2) != 0 ) {
                if( byte2 == 0 && byte3 == 0 ) {
                    status = GUIEventHandler.checkAndTrigger(
                        cursor_x, cursor_y, byte2, byte3, EventTypes.CLICK );
                }
                else {
                    status = GUIEventHandler.checkAndTrigger(
                        cursor_x, cursor_y, byte2, byte3, EventTypes.DRAG );
                }

                if( !status ) {
                    if( (byte1 & 1) != 0 )
                        zoom( true );
                    else
                        zoom( false );

                    drawFractal();
                    zoom_container.enableRerendering();
                    Kernel.cursor.saveCursorBackground();
                    Kernel.cursor.disableRestoreBackground();
                    Kernel.cursor.setCursorToCenter();
                }
            }
            else {
                GUIEventHandler.checkAndTrigger(
                    cursor_x, cursor_y, byte2, byte3, EventTypes.HOVER );
            }
        }
        else {
            switch( byte1 ) {
                case ControlKeys.CHAR_ARROW_LEFT:
                    if( cursor_x - kbd_speed > 0 ) {
                        cursor_x -= kbd_speed;
                    }
                    break;

                case ControlKeys.CHAR_ARROW_RIGHT:
                    if( cursor_x + kbd_speed < width ) {
                        cursor_x += kbd_speed;
                    }
                    break;

                case ControlKeys.CHAR_ARROW_UP:
                    if( cursor_y - kbd_speed > 0 ) {
                        cursor_y -= kbd_speed;
                    }
                    break;

                case ControlKeys.CHAR_ARROW_DOWN:
                    if( cursor_y + kbd_speed < total_height ) {
                        cursor_y += kbd_speed;
                    }
                    break;

                case (byte)'+':
                    zoom( true );
                    status = false;
                    break;

                case (byte)'-':
                    zoom( false );
                    status = false;
                    break;

                case ControlKeys.CHAR_ENTER:
                    status = GUIEventHandler.checkAndTrigger(
                        cursor_x, cursor_y, byte2, byte3, EventTypes.CLICK );
                    break;
            }

            GUIEventHandler.checkAndTrigger(
                cursor_x, cursor_y, byte2, byte3, EventTypes.HOVER );

            if( !status ) {
                drawFractal();
                zoom_container.display();
                zoom_label.display();
                zoom_slider.display();
                Kernel.cursor.saveCursorBackground();
                Kernel.cursor.disableRestoreBackground();
                Kernel.cursor.setCursorToCenter();
            }
        }
    }

    /*-----------------------------------------------------------------------*/

    /*
    Draw the currently selected fractal to the screen
    */
    public static void draw() {
        drawFractal();
        Kernel.cursor.disableRestoreBackground();
        fractal_type_picker.disableRestoreBackground();

        for( int y = 410; y < 420; y++ ) {
            for( int x = 0; x < 640; x++ ) {
                Kernel.vesa.setPixel( x, y, 0x555555 );
            }
        }
    }

    public static void drawFractal() {
        switch( fractal_type ) {
            case Fractal.MANDELBROT:
                Fractal.drawMandelbrot(
                    center_x, center_y, radius, iterations, decimate, color_scale );
                break;

            case Fractal.MULTIBROT_3:
                Fractal.drawMultibrot3(
                    center_x, center_y, radius, iterations, decimate, color_scale );
                break;

            case Fractal.BURNING_SHIP:
                Fractal.drawBurningShip(
                    center_x, center_y, radius, iterations, decimate, color_scale );
                break;
        }
    }

    public static void zoom( boolean zoom_in ) {
        if ( zoom_in )
            radius /= zoom_speed;
        else
            radius *= zoom_speed;
    } /* zoom() */

    /*-----------------------------------------------------------------------*/

    public static void setCenterInPixel( int x, int y ) {
        double dx = (double)x / (double)width * 2.0*radius;
        double dy = (double)y / (double)use_height * 2.0*(1.0/aspect)*radius;

        center_x += dx;

        if( fractal_type == Fractal.BURNING_SHIP )
            center_y += dy;
        else
            center_y -= dy;
    }

    public static void setFractalType( int _fractal_type ) {
        fractal_type = _fractal_type;

        switch( fractal_type ) {
            case Fractal.MANDELBROT:
                center_x = -0.5;
                center_y = 0.0;
                radius = 1.9;
                break;

            case Fractal.MULTIBROT_3:
                center_x = 0.0;
                center_y = 0.0;
                radius = 2.2;
                break;

            case Fractal.BURNING_SHIP:
                center_x = 0.5;
                center_y = -1.375;
                radius = 3.0;
                break;
        }
    }

    public static void setColorScale( int _color_scale ) {
        color_scale = _color_scale;
    }

    public static void setMaxIterations( int _max_iterations ) {
        iterations = _max_iterations;
    }

    public static void setDecimation( int _decimate ) {
        decimate = _decimate;
    }

    public static void setZoomSpeed( int _zoom_speed ) {
        zoom_speed = _zoom_speed;
    }

    public static void halfIterations() {
        if( iterations > 1 ) {
            iterations /= 2;
        }
    }
    public static void doubleIterations() {
        if( iterations < 256 ) {
            iterations *= 2;
        }
    }
    public static void halfDecimation() {
        if( decimate > 1 ) {
            decimate /= 2;
        }
    }
    public static void doubleDecimation() {
        if( decimate < 8 ) {
            decimate *= 2;
        }
    }


    public static int getFractalType() {
        return fractal_type;
    }
    public static int getColorScale() {
        return color_scale;
    }
    public static int getIterations() {
        return iterations;
    }
    public static int getDecimation() {
        return decimate;
    }
}
