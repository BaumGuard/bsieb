package kernel.memory;

import kernel.BIOS;
import kernel.io.Console;

public class MemoryMap {
    public static long base;
    public static long len;
    public static int  type;

    public static boolean has_next_map;


    /*
    Get the memory map of used and unused memory blocks from the BIOS

    Args:
     - continuation : Index of the next memory block

    Returns:
     - Continuation number returned by the BIOS
    */
    public static int getSystemMemoryMap( int continuation ) {
        BIOS.regs.EAX = 0x0000E820;    // BIOS function
        BIOS.regs.EBX = continuation;
        BIOS.regs.ECX = 20;            // Buffer size
        BIOS.regs.EDX = 0x534D4150;    // "SMAP"
        BIOS.regs.EDI = 0x07E00;       // Buffer start

        BIOS.rint( 0x15 );   // Trigger the interrupt 0x15

        base = MAGIC.rMem64( BIOS.BIOS_MEMORY_MAP_START );      // Section start
        len  = MAGIC.rMem64( BIOS.BIOS_MEMORY_MAP_START + 8 );  // Section length
        type = MAGIC.rMem32( BIOS.BIOS_MEMORY_MAP_START + 16 ); // Type (AVAIBLE/RESERVED)
        has_next_map = (BIOS.regs.EBX != 0) ? true : false;     // End of memory information?

        return BIOS.regs.EBX;
    }

    /*
    Print a textual description of the memory map to the screen
    */
    public static void printMemoryMap() {
        Console.print( "Base address: 0x" );
        Console.printHex( base );
        Console.print( " -- Length: " );
        Console.printHex( len );
        Console.print( " -- " );

        switch( type ) {
            case MemoryTypes.MEMORY_AVAILABLE:
                Console.print( "AVAILABLE\n" ); break;

            case MemoryTypes.MEMORY_RESERVED:
                Console.print( "RESERVED\n" ); break;

            default:
                Console.print( "RESERVED\n" ); break;
        }
    }
}
