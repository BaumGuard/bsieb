package programs.FractalZoomer;

/*
A selection of different color scales/gradients used to render fractals
*/

public class ColorGradient {

    // CONSTANTS
    public static final int
        RAINBOW          = 0,
        OTHER_COLORSCALE = 1,
        GREYSCALE        = 2,
        BLUE             = 3,
        ICE_CRYSTAL      = 4;


    private static int n_scales = 5;

    public static int getNumberOfScales() {
        return n_scales;
    }

    /*-----------------------------------------------------------------------*/

    public static int rainbow( int value ) {
        if ( value == 0 || value >= 256 )
            return 0;

        value *= 5;

        int r, g, b;

        if ( value < 256 ) {
            r = 255;
            g = value;
            b = 0;
        }
        else if ( value >= 256 && value < 512 ) {
            r = -(value-256) + 255;
            g = 255;
            b = 0;
        }
        else if ( value >= 512 && value < 768 ) {
            r = 0;
            g = 255;
            b = value - 512;
        }
        else if ( value >= 768 && value < 1024 ) {
            r = 0;
            g = -(value-768) + 255;
            b = 255;
        }
        else {
            r = value - 1024;
            g = 0;
            b = 255;
        }

        return (r << 16) | (g << 8) | b;
    } /* rainbow() */


    public static int other_colorscale( int value ) {
        int r=0, g=0, b=0;
        if( value == 0 ) return 0;

        if( value > 0 && value <= 51 ) {
            r = (int)(0 + 0.000000 * (value - 0));
            g = (int)(19 + 4.609375 * (value - 0));
            b = (int)(186 + 1.015625 * (value - 0));
        }
        else if( value > 51 && value <= 102 ) {
            r = (int)(0 + 4.628906 * (value - 51));
            g = (int)(255 + -4.433594 * (value - 51));
            b = (int)(238 + -4.101562 * (value - 51));
        }
        else if( value > 102 && value <= 153 ) {
            r = (int)(237 + -0.136719 * (value - 102));
            g = (int)(28 + -0.117188 * (value - 102));
            b = (int)(28 + 3.808594 * (value - 102));
        }
        else if( value > 153 && value <= 204 ) {
            r = (int)(230 + -4.277344 * (value - 153));
            g = (int)(22 + 4.257812 * (value - 153));
            b = (int)(223 + -1.972656 * (value - 153));
        }
        else if( value > 204 && value <= 255 ) {
            r = (int)(11 + 4.765625 * (value - 204));
            g = (int)(240 + -1.699219 * (value - 204));
            b = (int)(122 + -2.382812 * (value - 204));
        }

        return (r<<16) | (g<<8) | b;
    }


    public static int greyscale( int value ) {
        return (value << 16) | (value << 8) | value;
    }


    public static int blue( int value ) {
        return (value << 8) | value;
    }


    private static int[] colors = {
        0x000000, 0x001040, 0x0030A0,
        0x0080FF, 0xA0E0FF, 0xFFFFFF
    };

    public static int iceCrystal(int value) {
        if (value == 0)
            return 0;

        int maxIndex = colors.length - 1;
        int segment = 255 / maxIndex;

        int index = value / segment;
        if (index >= maxIndex)
            index = maxIndex - 1;

        int t = value % segment;

        int c1 = colors[index];
        int c2 = colors[index + 1];

        int r1 = (c1 >> 16) & 255, g1 = (c1 >> 8) & 255, b1 = c1 & 255;
        int r2 = (c2 >> 16) & 255, g2 = (c2 >> 8) & 255, b2 = c2 & 255;

        int r = r1 + (r2 - r1) * t / segment;
        int g = g1 + (g2 - g1) * t / segment;
        int b = b1 + (b2 - b1) * t / segment;

        return (r << 16) | (g << 8) | b;
    } /* iceCrystal() */

}
