package gui.actions;

import programs.FractalZoomer.FractalZoomer;
import lib.Math;

public class IterationsPlusButtonAction extends Action {
    public void execute() {
        FractalZoomer.doubleIterations();

        Math.intToString( FractalZoomer.getIterations(), FractalZoomer.iterations_label_text );
        FractalZoomer.iterations_label.setText( FractalZoomer.iterations_label_text );
        FractalZoomer.iterations_label.display();
    }
}
