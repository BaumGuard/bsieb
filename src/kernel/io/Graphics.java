package kernel.io;

import lib.Math;

public class Graphics {
    private static int
        screen_width = 320,
        screen_height = 200;

    private static int n_pixels = 64000; // 320*200
    private static int GRAPHICS_ADDRESS_START = 0xA0000;

    private static byte
        background_color =  0, // Default: Black
        foreground_color = 15; // Default: White


    /*
    Set the color of a pixel on the screen

    Args:
     - x        : x coordinate of the pixel to be colored
     - y        : y coordinate of the pixel to be colored
     - color    : Color of the pixel
    */
    public static void setPixel( int x, int y, byte color ) {
        if ( x < 0 || x >= screen_width || y < 0 || y >= screen_height ) {
            return;
        }

        int offset = y * screen_width + x;
        MAGIC.wMem8( GRAPHICS_ADDRESS_START+offset, color );
    }

    /*
    Make the pixel at x/y black
    */
    public static void resetPixel( int x, int y ) {
        if ( x < 0 || x >= screen_width || y < 0 || y >= screen_height ) {
            return;
        }

        int offset = y * screen_width + x;
        MAGIC.wMem8( GRAPHICS_ADDRESS_START+offset, (byte)0 );
    }

    /*
    Overwrite all pixels with the currently set background color
    */
    public static void clearScreen() {
        for ( int i = 0; i < n_pixels; i++ ) {
            MAGIC.wMem8( GRAPHICS_ADDRESS_START+i, background_color );
        }
    }

    /*
    Set the screen background color

    Args:
     - color    : Color
    */
    public static void setBackgroundColor( byte color ) {
        background_color = color;
    }

    /*
    Draw a line on the screen

    Args:
     - x_start  : Start x coordinate of the line
     - y_start  : Start y coordinate of the line
     - x_end    : End x coordinate of the line
     - y_end    : End y coordinate of the line
     - color    : Color of the line
    */
    public static void drawLine( int x_start, int y_start, int x_end, int y_end, byte color ) {
        // Draw a line from the start point to the end point using Bresenham's algorithm
        int
            dx = (int) Math.abs( x_end - x_start ),
            dy = (int) Math.abs( y_end - y_start );

        if ( dx > dy ) {
            if ( x_end < x_start ) {
                int tmp = x_start;
                x_start = x_end;
                x_end = tmp;

                tmp = y_start;
                y_start = y_end;
                y_end = tmp;
            }

            int x = x_start;
            int y = y_start;
            int e = dx;
            int step = 2 * dy;
            int corr = 2 * dx;

            for ( ; x <= x_end; x++ ) {
                e -= step;

                if ( e < 0 ) {
                    if ( y_end > y_start ) {
                        y++;
                    }
                    else {
                        y--;
                    }
                    e += corr;
                }

                setPixel( x, y, color );
            }
        }
        else {
            if ( y_end < y_start ) {
                int tmp = x_start;
                x_start = x_end;
                x_end = tmp;

                tmp = y_start;
                y_start = y_end;
                y_end = tmp;
            }

            int x = x_start;
            int y = y_start;
            int e = dy;
            int step = 2 * dx;
            int corr = 2 * dy;

            for ( ; y <= y_end; y++ ) {
                e -= step;

                if ( e < 0 ) {
                    if ( x_end > x_start ) {
                        x++;
                    }
                    else {
                        x--;
                    }
                    e += corr;
                }

                setPixel( x, y, color );
            }
        }
    }

    /*
    Draw an unfilled rectangle on the screen

    Args:
     - upper_left_x     : x coordinate of the upper left rectangle corner
     - upper_left_y     : y coordinate of the upper left rectangle corner
     - lower_right_x    : x coordinate of the lower right rectangle corner
     - lower_right_y    : y coordinate of the lower right rectangle corner
     - color            : Color of the rectangle's margin
    */
    public static void drawUnfilledBlock( int upper_left_x, int upper_left_y, int lower_right_x, int lower_right_y, byte color ) {
        if ( upper_left_x >= lower_right_x || upper_left_y >= lower_right_y  ) {
            return;
        }

        for ( int i = upper_left_x; i <= lower_right_x; i++ ) {
            setPixel( i, upper_left_y, color );
            setPixel( i, lower_right_y, color );
        }
        for ( int i = upper_left_y; i <= lower_right_y; i++ ) {
            setPixel( upper_left_x, i, color );
            setPixel( lower_right_x, i, color );
        }
    }

    /*
    Draw a filled rectangle on the screen

    Args:
     - upper_left_x     : x coordinate of the upper left rectangle corner
     - upper_left_y     : y coordinate of the upper left rectangle corner
     - lower_right_x    : x coordinate of the lower right rectangle corner
     - lower_right_y    : y coordinate of the lower right rectangle corner
     - color            : Color of the rectangle
    */
    public static void drawFilledBlock( int upper_left_x, int upper_left_y, int lower_right_x, int lower_right_y, byte color ) {
        if ( upper_left_x >= lower_right_x || upper_left_y >= lower_right_y  ) {
            return;
        }

        for ( int y = upper_left_y; y <= lower_right_y; y++ ) {
            for ( int x = upper_left_x; x <= lower_right_x; x++ ) {
                setPixel( x, y, color );
            }
        }
    }

    /*
    Draw a filled triangle on the screen

    Args:
     - x1       : x coordinate of the first triangle's point
     - y1       : x coordinate of the first triangle's point
     - x2       : x coordinate of the second triangle's point
     - y2       : x coordinate of the second triangle's point
     - x3       : x coordinate of the third triangle's point
     - y3       : x coordinate of the third triangle's point
     - color    : Color of the triangle
    */
    public static void drawFilledTriangle( int x1, int y1, int x2, int y2, int x3, int y3, byte color ) {
        if ( y1 > y2 ) {
            int tmp = y1;
            y1 = y2;
            y2 = tmp;

            tmp = x1;
            x1 = x2;
            x2 = tmp;
        }

        if ( y2 > y3 ) {
            int tmp = y2;
            y2 = y3;
            y3 = tmp;

            tmp = x2;
            x2 = x3;
            x3 = tmp;
        }

        if ( y1 > y2 ) {
            int tmp = y1;
            y1 = y2;
            y2 = tmp;

            tmp = x1;
            x1 = x2;
            x2 = tmp;
        }


        double m1, m2, m3;

        if ( x1 != x2 )
            m1 = (double)(y2-y1) / (double)(x2-x1);
        else
            m1 = 1000.0;

        if ( x2 != x3 )
            m2 = (double)(y3-y2) / (double)(x3-x2);
        else
            m2 = 1000.0;

        if ( x1 != x3 )
            m3 = (double)(y1-y3) / (double)(x1-x3);
        else
            m3 = 1000.0;

        double t1 = y1 - m1 * x1;
        double t2 = y2 - m2 * x2;
        double t3 = y3 - m3 * x3;


        for ( int y = y1; y < y2; y++ ) {
            int x_left = (int)( ((double)y-t1)/m1 );
            int x_right = (int)( ((double)y-t3)/m3 );

            if ( x_left > x_right ) {
                int tmp = x_left;
                x_left = x_right;
                x_right = tmp;
            }

            for ( int x = x_left; x <= x_right; x++ ) {
                setPixel( x, y, color );
            }
        }

        for ( int y = y2; y <= y3; y++ ) {
            int x_left = (int)( ((double)y-t2)/m2 );
            int x_right = (int)( ((double)y-t3)/m3 );

            if ( x_left > x_right ) {
                int tmp = x_left;
                x_left = x_right;
                x_right = tmp;
            }

            for ( int x = x_left; x <= x_right; x++ ) {
                setPixel( x, y, color );
            }
        }
    }

    /*
    Draw an unfilled triangle on the screen

    Args:
     - x1       : x coordinate of the first triangle's point
     - y1       : x coordinate of the first triangle's point
     - x2       : x coordinate of the second triangle's point
     - y2       : x coordinate of the second triangle's point
     - x3       : x coordinate of the third triangle's point
     - y3       : x coordinate of the third triangle's point
     - color    : Color of the triangle' margin
    */
    public static void drawUnfilledTriangle( int x1, int y1, int x2, int y2, int x3, int y3, byte color ) {
        drawLine( x1, y1, x2, y2, color );
        drawLine( x1, y1, x3, y3, color );
        drawLine( x2, y2, x3, y3, color );
    }

    /*
    Draw an unfilled circle on the screen

    Args:
     - x_center : x coordinate of the circle's center
     - y_center : y coordinate of the circle's center
     - radius   : Radius in pixels
     - color    : Color of the circle's margin
    */
    public static void drawUnfilledCircle( int x_center, int y_center, int radius, byte color ) {
        int x, y;
        for ( double angle = 0.0; angle < Math.HALF_PI; angle += 0.001 ) {
            x = (int)( (double)radius * Math.cos(angle) );
            y = (int)( (double)radius * Math.sin(angle) );

            setPixel( x_center+x, y_center+y, color );
            setPixel( x_center+x, y_center-y, color );
            setPixel( x_center-x, y_center+y, color );
            setPixel( x_center-x, y_center-y, color );
        }
    }

    /*
    Draw a filled circle on the screen

    Args:
     - x_center : x coordinate of the circle's center
     - y_center : y coordinate of the circle's center
     - radius   : Radius in pixels
     - color    : Color of the circle
    */
    public static void drawFilledCircle( int x_center, int y_center, int radius, byte color ) {
        int x;
        for ( int y = 0; y < radius; y++ ) {
            x = (int)Math.sqrt( (double)(radius*radius - y*y) );

            for ( int i = -x; i <= x; i++ ) {
                setPixel( x_center+i, y_center+y, color );
                setPixel( x_center+i, y_center-y, color );
            }
        }
    }


    // Same functions as above but without color (uses foreground color instead)
    public static void drawLine( int x_start, int y_start, int x_end, int y_end ) {
        drawLine( x_start, y_start, x_end, y_end, (byte)foreground_color );
    }

    public static void drawUnfilledBlock( int upper_left_x, int upper_left_y, int lower_right_x, int lower_right_y ) {
        drawUnfilledBlock( upper_left_x, upper_left_y, lower_right_x, lower_right_y, (byte)foreground_color );
    }

    public static void drawFilledBlock( int upper_left_x, int upper_left_y, int lower_right_x, int lower_right_y ) {
        drawFilledBlock( upper_left_x, upper_left_y, lower_right_x, lower_right_y, (byte)foreground_color );
    }

    public static void drawFilledTriangle( int x1, int y1, int x2, int y2, int x3, int y3 ) {
        drawFilledTriangle( x1, y1, x2, y2, x3, y3, (byte)foreground_color );
    }

    public static void drawUnfilledTriangle( int x1, int y1, int x2, int y2, int x3, int y3 ) {
        drawUnfilledTriangle( x1, y1, x2, y2, x3, y3, (byte)foreground_color );
    }

    public static void drawUnfilledCircle( int x_center, int y_center, int radius ) {
        drawUnfilledCircle( x_center, y_center, radius, (byte)foreground_color );
    }

    public static void drawFilledCircle( int x_center, int y_center, int radius ) {
        drawFilledCircle( x_center, y_center, radius, (byte)foreground_color );
    }


}
