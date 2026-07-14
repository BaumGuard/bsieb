package gui.actions;

import programs.FractalZoomer.FractalZoomer;
import kernel.Kernel;

public class FractalSelectAction extends Action {
    public void execute() {
        int fractal_type = FractalZoomer.fractal_type_picker.getSelectedEntry();
        FractalZoomer.zoom_container.enableRerendering();
        FractalZoomer.setFractalType( fractal_type );
        FractalZoomer.draw();
        Kernel.cursor.setCursorToCenter();
    }
}
