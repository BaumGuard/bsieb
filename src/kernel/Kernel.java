package kernel;

import kernel.memory.GarbageCollector;
import kernel.interrupt.Interrupt;
import rte.DynamicRuntime;
import kernel.memory.VirtualMemory;
import gui.vesa.VESAGraphics;
import programs.Cursor;
import programs.FractalZoomer.FractalZoomer;
import kernel.io.mouse.MouseProcessor;
import kernel.io.Console;
import programs.TextEditor.TextEditor;
import programs.PagefaultTrigger;
import programs.InfiniteLoop;
import kernel.io.VGATextColors;
import kernel.memory.*;
import kernel.pci.*;


public class Kernel {

    public static VESAGraphics vesa;
    public static Cursor cursor;
    public static FractalZoomer fractal_zoomer;


    public static void main () {

        // SYSTEM INITIALISATION (LEAVE AS IS!)
        DynamicRuntime.createEmptyObjects();
        VirtualMemory.init();
        MouseProcessor.init( 0.5 );
        Interrupt.initIDT();
        GarbageCollector.markAndSweep();
        Console.initConsole( 80, 25, VGATextColors.GREY, VGATextColors.BLACK );
        Console.clearConsole();

        /*--------------------------------------------------------------------*/


        // FRACTAL ZOOMER
        vesa = VESAGraphics.detectDevice();
        vesa.setMode( 640, 480, 24, true );

        fractal_zoomer = new FractalZoomer();
        fractal_zoomer.configure( 640, 480, 410 );

        cursor = new Cursor();
        cursor.configure( 640, 480, 410 );

        Scheduler.init();

        Scheduler.addProgram( fractal_zoomer );
        Scheduler.addProgram( cursor );


        /*--------------------------------------------------------------------*/

        /*
        // TEXT EDITOR
        TextEditor text_editor = new TextEditor();
        Scheduler.init();
        Scheduler.addProgram( text_editor );
        */


        /*--------------------------------------------------------------------*/

        /*
        // OUTPUT OF ALL AVAILABLE MEMORY SECTIONS
        int continuation = 0;

        do {
            continuation = MemoryMap.getSystemMemoryMap( continuation++ );
            if ( MemoryMap.type == MemoryTypes.MEMORY_AVAILABLE && MemoryMap.base >= 0x100000 ) {
                MemoryMap.printMemoryMap();
            }
        }
        while( MemoryMap.has_next_map );
        */

        /*--------------------------------------------------------------------*/

        /*
        // PCI SCAN
        PCI.scanPCI();
        */

        while( true );
    }
}
