package gui.actions;

import programs.FractalZoomer.FractalZoomer;
import lib.Math;

public class DecimatePlusButtonAction extends Action {
    public void execute() {
        FractalZoomer.doubleDecimation();

        Math.intToString( FractalZoomer.getDecimation(), FractalZoomer.decimate_label_text );
        FractalZoomer.decimate_label.setText( FractalZoomer.decimate_label_text );
        FractalZoomer.decimate_label.display();
    }
}
