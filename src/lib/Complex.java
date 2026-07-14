package lib;

import kernel.io.Console;

/*
Class for representing complex numbers and complex arithmetics

Currently deprecated since the calculations are usually faster
by handling the real and imaginary part separately.
*/

public class Complex {
    private double re, im;

    public Complex() {
        re = 0.0;
        im = 0.0;
    }

    public Complex( double re, double im ) {
        this.re = re;
        this.im = im;
    }

    public void setReal( double re ) {
        this.re = re;
    }
    public void setImag( double im ) {
        this.im = im;
    }

    public double getReal() {
        return re;
    }
    public double getImag() {
        return im;
    }

    public void conjugate() {
        im = -im;
    }
    public void add( Complex n ) {
        re += n.getReal();
        im += n.getImag();
    }
    public void subtract( Complex n ) {
        re -= n.getReal();
        im -= n.getImag();
    }
    public void multiply( Complex n ) {
        double new_re = re * n.getReal() - im * n.getImag();
        double new_im = re * n.getImag() + im * n.getReal();

        re = new_re;
        im = new_im;
    }
    public void divide( Complex n ) {
        double divider = n.getReal() * n.getReal() + n.getImag() * n.getImag();

        double new_re = ( re * n.getReal() + im * n.getImag() ) / divider;
        double new_im = -( re * n.getImag() - im * n.getReal() ) / divider;

        re = new_re;
        im = new_im;
    }
    public void pow( int exp ) {
        double base_re = re;
        double base_im = im;

        re = 1.0;
        im = 0.0;

        for ( int i = 0; i < exp; i++ ) {
            double new_re = re * base_re - im * base_im;
            double new_im = re * base_im + im * base_re;

            re = new_re;
            im = new_im;
        }
    }
/*
    public Complex conjugate() {
        return new Complex( re, -im );
    }

    public Complex add( Complex n ) {
        return new Complex( re+n.getReal(), im+n.getImag() );
    }
    public Complex subtract( Complex n ) {
        return new Complex( re-n.getReal(), im-n.getImag() );
    }
    public Complex multiply( Complex n ) {
        return new Complex(
            re * n.getReal() - im * n.getImag(),
            re * n.getImag() + im * n.getReal()
        );
    }
    public Complex divide( Complex n ) {
        double divider = n.getReal() * n.getReal() + n.getImag() * n.getImag();
        return new Complex(
            ( re * n.getReal() + im * n.getImag() ) / divider,
            -( re * n.getImag() - im * n.getReal() ) / divider
        );
    }
*/
    public double abs() {
        return Math.sqrt( re*re + im*im );
        //return ( re + im ) / 2.0;
    }


    public void print() {
        Console.print( '(' );
        Console.print( re );
        Console.print( ", " );
        Console.print( im );
        Console.print( ')' );
    }
}
