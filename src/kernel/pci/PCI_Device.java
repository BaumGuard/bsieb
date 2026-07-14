package kernel.pci;

import kernel.io.Console;

public class PCI_Device {
    public static int
        bus,
    	device,
    	function,

    	device_id,
    	vendor_id,
    	status,
    	command,
    	baseclass,
    	subclass,
    	intf,
    	revision,
    	bist,
    	header,
    	latency,
    	clg;


    public void printPciDeviceDescription() {
        Console.printHex( (long)bus );
        Console.print( ':' );
        Console.printHex( (long)device );
        Console.print( ':' );
        Console.printHex( (long)function );
        Console.print( ' ' );

        switch( (int)baseclass ) {
            case PCI.OLD_DEVICE:
                Console.print( "Old Device (0x00) - " ); break;
            case PCI.MASS_STORAGE:
                Console.print( "Mass Storage (0x01) - " ); break;
            case PCI.NETWORK_CONTROLLER:
                Console.print( "Network Controller (0x02) - " ); break;
            case PCI.DISPLAY_CONTROLLER:
                Console.print( "Display Controller (0x03) - " ); break;
            case PCI.MULTIMEDIA_CONTROLLER:
                Console.print( "Multimedia Controller (0x04) - " ); break;
            case PCI.MEMORY_CONTROLLER:
                Console.print( "Memory Controller (0x05) - " ); break;
            case PCI.BRIDGE:
                Console.print( "Bridge (0x06) - " ); break;
            case PCI.COMMUNICATION_CONTROLLER:
                Console.print( "Communication Controller (0x07) - " ); break;
            case PCI.SYSTEM_PERIPHERY:
                Console.print( "System Periphery (0x08) - " ); break;
            case PCI.INPUT_DEVICE:
                Console.print( "Input Device (0x09) - " ); break;
            case PCI.DOCKING_STATION:
                Console.print( "Docking Station (0x0A) - " ); break;
            case PCI.PROCESSOR_UNIT:
                Console.print( "Processor Unit (0x0B) - " ); break;
            case PCI.SERIAL_BUS:
                Console.print( "Serial Bus (0x0C) - " ); break;
            case PCI.WIRELESS_COM_DEVICE:
                Console.print( "Wireless Communication Device (0x0D) - " ); break;
            case PCI.INTELLIGENT_CONTROLLER:
                Console.print( "Intelligent Controller (0x0E) - " ); break;
            case PCI.SATELLITE_COMMUNICATION:
                Console.print( "Satellite Communication (0x0F) - " ); break;
        }

        Console.print( (long)subclass );
        Console.print( " - " );

        Console.print( (long)vendor_id );
        Console.print( ':' );
        Console.print( (long)device_id );
        Console.print( '\n' );
    }
}
