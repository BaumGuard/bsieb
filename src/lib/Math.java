package lib;

/*
Mathemtical functions and constants
*/

public class Math {
    public static final double
        HALF_PI         = 1.570796327,
        PI              = 3.141592654,
        THREE_HALF_PI   = 4.712388980,
        TWO_PI          = 6.283185307;


    public static int integerLength( int n ) {
        if ( n == 0 )
            return 1;

        int count = 0;
        while( n > 0 ) {
            n /= 10;
            count++;
        }

        return count;
    }

    public static void intToString( int n, char[] str ) {
        for( int i = 0; i < 3; i++ ) {
            str[i] = ' ';
        }

        int divider = 1;
        for ( int i = 2; i >= 3-integerLength(n); i-- ) {
            str[i] = (char)( n/divider%10 + 48 );
            divider *= 10;
        }
    }


    public static long abs( long n ) {
        return (n >= 0) ? n : -n;
    }

    public static long log( long n, long base ) {
        long count = 0;
        while( n > 0 ) {
            n /= base;
            count++;
        }

        return count-1;
    }

    public static double pow( double base, long exp ) {
        double result = 1.0;
        for ( long i = 0; i < exp; i++ ) {
            result *= base;
        }

        return result;
    }


    public static double fabs( double x ) {
        return (x < 0.0) ? -x : x;
    }

    public static double fmod( double x, double div ) {
        while ( x > 0.0 ) {
            x -= div;
        }
        return x + div;
    }

    public static double sin( double x ) {
        boolean is_negative = (x < 0.0) ? true : false;
        x = fabs( x );
        x = fmod( x, TWO_PI );
        double new_x = x;

        if ( new_x >= HALF_PI && new_x < PI ) {
            new_x = PI - new_x;
        }
        else if ( new_x >= PI && new_x < THREE_HALF_PI ) {
            new_x -= PI;
        }
        else if ( new_x >= THREE_HALF_PI ) {
            new_x = TWO_PI - new_x;
        }

        double result;
        if ( x < PI ) {
            result = ((((0.0083333333*new_x)*new_x-0.1666666667)*new_x)*new_x+1.0)*new_x;
        } else {
            result = -((((0.0083333333*new_x)*new_x-0.1666666667)*new_x)*new_x+1.0)*new_x;
        }

        if ( is_negative ) {
            return -result;
        }
        return result;
    }

    public static double cos( double x ) {
        return sin( x + HALF_PI );
    }

    public static double tan( double x ) {
        return sin(x) / cos(x);
    }


    public static double sqrt( double x ) {
        if ( x < 0.0 ) {
            return -1.0;
        }

        double start = 0.0;
        double end = x;
        double center = (start+end) / 2.0;
        double result = 0.0;

        double threshold = 0.0000000001;

        while ( fabs(result-x) > threshold ) {
            center = (start+end) / 2.0;
            result = center * center;

            if ( result > x ) {
                end = center;
            }
            else {
                start = center;
            }
        }

        return center;
    }


}
