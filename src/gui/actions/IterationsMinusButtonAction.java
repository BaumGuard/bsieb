package gui.actions;

import programs.FractalZoomer.FractalZoomer;
import lib.Math;

public class IterationsMinusButtonAction extends Action {
    public void execute() {
        FractalZoomer.halfIterations();

        Math.intToString( FractalZoomer.getIterations(), FractalZoomer.iterations_label_text );
        FractalZoomer.iterations_label.setText( FractalZoomer.iterations_label_text );
        FractalZoomer.iterations_label.display();
    }
}
