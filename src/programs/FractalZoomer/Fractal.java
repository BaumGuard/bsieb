package programs.FractalZoomer;

import kernel.Kernel;
import lib.Math;

/*
Class for drawing different types of fractals on the screen
Currently offers the following fractals:
 - Mandelbrot Set
 - Multibrot 3 (Mandelbrot set with exponent 3)
 - Burning Ship
*/

public class Fractal {
    public static final int
        MANDELBROT   = 0,
        BURNING_SHIP = 1,
        MULTIBROT_3  = 2;

    private static int width, height;
    private static double aspect;

    private static double[] x_trajectory;
    private static double[] y_trajectory;
    private static int idx_trajectory = 0;

    /*-----------------------------------------------------------------------*/

    /*
    Initialize the Fractal drawer

    Args:
     - _width   : Width of the fractal
     - _height  : Height of the fractal
    */
    public static void init( int _width, int _height ) {
        width  = _width;
        height = _height;

        aspect = (double)width / (double)height;

        x_trajectory = new double[512];
        y_trajectory = new double[512];

    }

    /*-----------------------------------------------------------------------*/

    /*
    Draw the Mandelbrot set on the screen

    Args:
     - center_x         : x coordinate of the center of the fractal section
                          (real part of the complex number)
     - center_y         : y coordinate of the center of the fractal section
                          (imaginary part of the complex number)
     - radius           : Horizontal radius (Distance between the center point
                          and the left/right screen margin)
     - max_iterations   : Maximum number of iterations to perform
     - decimate         : Resolution reduction factor
     - color_scale      : Color scale (see CONSTANTS in ColorGradients.java)
    */
    public static void drawMandelbrot(
        double center_x, double center_y, double radius,
        int max_iterations, int decimate, int color_scale
    )
    {
        double
            x_ul = center_x - radius,
            y_ul = center_y + radius * 1.0/aspect;

        double z_re, z_im, c_re, c_im, res_re, res_im;

        double delta_x = 2.0 * radius;
        double delta_y = delta_x * 1.0/aspect;

        int pseudo_width  = width  / decimate;
        int pseudo_height = height / decimate;


        int progress_step = 0;

        for ( int y_pseudo = 0; y_pseudo < pseudo_height; y_pseudo++ ) {
            for ( int x_pseudo = 0; x_pseudo < pseudo_width; x_pseudo++ ) {

                c_re = x_ul + (double)x_pseudo/(double)pseudo_width * delta_x;
                c_im = y_ul - (double)y_pseudo/(double)pseudo_height * delta_y;

                res_re = 0.0;
                res_im = 0.0;
                z_re = 0.0;
                z_im = 0.0;

                int i;
                for ( i = 0; i < max_iterations; i++ ) {

                    res_re = z_re*z_re - z_im*z_im + c_re;
                    res_im = 2.0*z_re*z_im + c_im;

                    double res_abs = res_re*res_re + res_im*res_im;

                    if ( res_abs > 4.0 ) {
                        break;
                    }

                    z_re = res_re;
                    z_im = res_im;
                }

                if ( i == max_iterations ) {
                    i = 0;
                }

                i *= 2;
                i = (int)( i / (max_iterations/255.0) );

                for ( int y = 0; y < decimate; y++ ) {
                    for ( int x = 0; x < decimate; x++ ) {
                        int index = (y_pseudo*decimate+y)*width + x_pseudo*decimate+x;

                        switch( color_scale ) {
                            case ColorGradient.RAINBOW:
                                Kernel.vesa.setPixel( x_pseudo*decimate+x, y_pseudo*decimate+y, ColorGradient.rainbow(i) );
                                break;

                            case ColorGradient.OTHER_COLORSCALE:
                                Kernel.vesa.setPixel( x_pseudo*decimate+x, y_pseudo*decimate+y, ColorGradient.other_colorscale(i) );
                                break;

                            case ColorGradient.GREYSCALE:
                                Kernel.vesa.setPixel( x_pseudo*decimate+x, y_pseudo*decimate+y, ColorGradient.greyscale(i) );
                                break;

                            case ColorGradient.BLUE:
                                Kernel.vesa.setPixel( x_pseudo*decimate+x, y_pseudo*decimate+y, ColorGradient.blue(i) );
                                break;

                            case ColorGradient.ICE_CRYSTAL:
                                Kernel.vesa.setPixel( x_pseudo*decimate+x, y_pseudo*decimate+y, ColorGradient.iceCrystal(i) );
                                break;
                        }
                    }
                }
            }
        }
    } /* drawMandelbrot() */


    /*
    Draw the Multibrot 3 fractal on the screen

    Args:
     - center_x         : x coordinate of the center of the fractal section
                          (real part of the complex number)
     - center_y         : y coordinate of the center of the fractal section
                          (imaginary part of the complex number)
     - radius           : Horizontal radius (Distance between the center point
                          and the left/right screen margin)
     - max_iterations   : Maximum number of iterations to perform
     - decimate         : Resolution reduction factor
     - color_scale      : Color scale (see CONSTANTS in ColorGradients.java)
    */
    public static void drawMultibrot3(
        double center_x, double center_y, double radius,
        int max_iterations, int decimate, int color_scale
    )
    {
        double
            x_ul = center_x - radius,
            y_ul = center_y + radius * ( (double)height / (double)width );

        double z_re, z_im, c_re, c_im, res_re, res_im;

        double delta_x = 2.0 * radius;
        double delta_y = delta_x * ((double)height / (double)width);

        int pseudo_width  = width  / decimate;
        int pseudo_height = height / decimate;

        int progress_step = 0;

        for ( int y_pseudo = 0; y_pseudo < pseudo_height; y_pseudo++ ) {
            for ( int x_pseudo = 0; x_pseudo < pseudo_width; x_pseudo++ ) {

                c_re = x_ul + (double)x_pseudo/(double)pseudo_width * delta_x;
                c_im = y_ul - (double)y_pseudo/(double)pseudo_height * delta_y;

                res_re = 0.0;
                res_im = 0.0;
                z_re = 0.0;
                z_im = 0.0;


                int i;
                for ( i = 0; i < max_iterations; i++ ) {
                    res_re = z_re*z_re*z_re - 2.0*z_re*z_im*z_im - z_re*z_im*z_im + c_re;
                    res_im = z_re*z_re*z_im + 2.0*z_re*z_re*z_im - z_im*z_im*z_im + c_im;

                    double res_abs = res_re*res_re + res_im*res_im;

                    if ( res_abs > 4.0 ) {
                        break;
                    }

                    z_re = res_re;
                    z_im = res_im;
                }

                if ( i == max_iterations ) {
                    i = 0;
                }

                i *= 2;
                i = (int)( i / (max_iterations/255.0) );

                for ( int y = 0; y < decimate; y++ ) {
                    for ( int x = 0; x < decimate; x++ ) {
                        int index = (y_pseudo*decimate+y)*width + x_pseudo*decimate+x;

                        switch( color_scale ) {
                            case ColorGradient.RAINBOW:
                                Kernel.vesa.setPixel( x_pseudo*decimate+x, y_pseudo*decimate+y, ColorGradient.rainbow(i) );
                                break;

                            case ColorGradient.OTHER_COLORSCALE:
                                Kernel.vesa.setPixel( x_pseudo*decimate+x, y_pseudo*decimate+y, ColorGradient.other_colorscale(i) );
                                break;

                            case ColorGradient.GREYSCALE:
                                Kernel.vesa.setPixel( x_pseudo*decimate+x, y_pseudo*decimate+y, ColorGradient.greyscale(i) );
                                break;

                            case ColorGradient.BLUE:
                                Kernel.vesa.setPixel( x_pseudo*decimate+x, y_pseudo*decimate+y, ColorGradient.blue(i) );
                                break;

                            case ColorGradient.ICE_CRYSTAL:
                                Kernel.vesa.setPixel( x_pseudo*decimate+x, y_pseudo*decimate+y, ColorGradient.iceCrystal(i) );
                                break;
                        }
                    }
                }
            }
        }
    } /* drawMultibrot3() */


    /*
    Draw the Burning Ship fractal on the screen

    Args:
     - center_x         : x coordinate of the center of the fractal section
                          (real part of the complex number)
     - center_y         : y coordinate of the center of the fractal section
                          (imaginary part of the complex number)
     - radius           : Horizontal radius (Distance between the center point
                          and the left/right screen margin)
     - max_iterations   : Maximum number of iterations to perform
     - decimate         : Resolution reduction factor
     - color_scale      : Color scale (see CONSTANTS in ColorGradients.java)
    */
    public static void drawBurningShip(
        double center_x, double center_y, double radius,
        int max_iterations, int decimate, int color_scale
    )
    {
        double
            x_ul = center_x - radius,
            y_ul = center_y + radius * ( (double)height / (double)width );

        double z_re, z_im, c_re, c_im, res_re, res_im;

        double delta_x = 2.0 * radius;
        double delta_y = delta_x * ((double)height / (double)width);

        int pseudo_width  = width  / decimate;
        int pseudo_height = height / decimate;

        int progress_step = 0;

        for ( int y_pseudo = 0; y_pseudo < pseudo_height; y_pseudo++ ) {
            for ( int x_pseudo = 0; x_pseudo < pseudo_width; x_pseudo++ ) {

                c_re = x_ul + (double)x_pseudo/(double)pseudo_width * delta_x;
                c_im = y_ul - (double)(pseudo_height-y_pseudo)/(double)pseudo_height * delta_y;

                res_re = 0.0;
                res_im = 0.0;
                z_re = 0.0;
                z_im = 0.0;


                int i;
                for ( i = 0; i < max_iterations; i++ ) {
                    res_re = Math.fabs(z_re*z_re) - Math.fabs(z_im) + c_re;
                    res_im = 2.0*Math.fabs(z_re*z_im) + c_im;

                    double res_abs = res_re*res_re + res_im*res_im;

                    if ( res_abs > 12.0 ) {
                        break;
                    }

                    z_re = res_re;
                    z_im = res_im;
                }

                if ( i == max_iterations ) {
                    i = 0;
                }

                i *= 2;
                i = (int)( i / (max_iterations/255.0) );

                for ( int y = 0; y < decimate; y++ ) {
                    for ( int x = 0; x < decimate; x++ ) {
                        int index = (y_pseudo*decimate+y)*width + x_pseudo*decimate+x;

                        switch( color_scale ) {
                            case ColorGradient.RAINBOW:
                                Kernel.vesa.setPixel( x_pseudo*decimate+x, y_pseudo*decimate+y, ColorGradient.rainbow(i) );
                                break;

                            case ColorGradient.OTHER_COLORSCALE:
                                Kernel.vesa.setPixel( x_pseudo*decimate+x, y_pseudo*decimate+y, ColorGradient.other_colorscale(i) );
                                break;

                            case ColorGradient.GREYSCALE:
                                Kernel.vesa.setPixel( x_pseudo*decimate+x, y_pseudo*decimate+y, ColorGradient.greyscale(i) );
                                break;

                            case ColorGradient.BLUE:
                                Kernel.vesa.setPixel( x_pseudo*decimate+x, y_pseudo*decimate+y, ColorGradient.blue(i) );
                                break;

                            case ColorGradient.ICE_CRYSTAL:
                                Kernel.vesa.setPixel( x_pseudo*decimate+x, y_pseudo*decimate+y, ColorGradient.iceCrystal(i) );
                                break;
                        }
                    }
                }
            }
        }
    } /* drawBurningShip() */
}
