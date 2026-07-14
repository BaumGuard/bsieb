package gui.actions;

import programs.FractalZoomer.FractalZoomer;
import kernel.Kernel;

public class ColorScaleSelectAction extends Action {
    public void execute() {
        int color_scale = FractalZoomer.color_scale_picker.getSelectedEntry();
        FractalZoomer.setColorScale( color_scale );
        Kernel.cursor.disableRestoreBackground();
    }
}
