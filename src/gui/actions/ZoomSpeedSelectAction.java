package gui.actions;

import programs.FractalZoomer.FractalZoomer;
import kernel.Kernel;

public class ZoomSpeedSelectAction extends Action {
    public void execute() {
        int zoom_speed = FractalZoomer.zoom_slider.getValue();
        FractalZoomer.setZoomSpeed( zoom_speed );
        //Kernel.cursor.disableRestoreBackground();
    }
}
