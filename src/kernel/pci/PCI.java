package kernel.pci;

public class PCI {
    public static final int
        OLD_DEVICE                  = 0x00,
        MASS_STORAGE                = 0x01,
        NETWORK_CONTROLLER          = 0x02,
        DISPLAY_CONTROLLER          = 0x03,
        MULTIMEDIA_CONTROLLER       = 0x04,
        MEMORY_CONTROLLER           = 0x05,
        BRIDGE                      = 0x06,
        COMMUNICATION_CONTROLLER    = 0X07,
        SYSTEM_PERIPHERY            = 0x08,
        INPUT_DEVICE                = 0x09,
        DOCKING_STATION             = 0x0A,
        PROCESSOR_UNIT              = 0x0B,
        SERIAL_BUS                  = 0x0C,
        WIRELESS_COM_DEVICE         = 0x0D,
        INTELLIGENT_CONTROLLER      = 0x0E,
        SATELLITE_COMMUNICATION     = 0x0F;


    public static void scanPCI() {
        int
            pci_address = 0,
            pci_word    = 0;

        PCI_Device pci_device = new PCI_Device();

        for ( int bus = 0; bus < 8; bus++ ) {
            for ( int device = 0; device < 32; device++ ) {
                for ( int function = 0; function < 8; function++ ) {
                    pci_address  = 0x80      << 24;
                    pci_address |= bus       << 16;
                    pci_address |= device    << 11;
                    pci_address |= function  <<  8;

                    MAGIC.wIOs32( 0x0CF8, pci_address );
                    pci_word = MAGIC.rIOs32( 0x0CFC );

                    if ( pci_word != 0 && pci_word != -1 ) {
                        pci_device.bus        = bus;
                        pci_device.device     = device;
                        pci_device.function   = function;

                        pci_word = MAGIC.rIOs32( 0x0CFC );
                        pci_device.device_id = pci_word & 0xFFFF;
                        pci_device.vendor_id = (pci_word & 0xFFFF0000) >> 16;

                        pci_address &= ~0xFC;
                        pci_address |= 1 << 2;
                        MAGIC.wIOs32( 0x0CF8, pci_address );

                        pci_word = MAGIC.rIOs32( 0x0CFC );
                        pci_device.status  = pci_word & 0xFFFF;
                        pci_device.command = (pci_word & 0xFFFF0000) >> 16;

                        pci_address &= ~0xFC;
                        pci_address |= 2 << 2;
                        MAGIC.wIOs32( 0x0CF8, pci_address );

                        pci_word = MAGIC.rIOs32( 0x0CFC );
                        pci_device.baseclass = pci_word  & 0x000000FF;
                        pci_device.subclass  = (pci_word & 0x0000FF00) >>  8;
                        pci_device.intf      = (pci_word & 0x00FF0000) >> 16;
                        pci_device.revision  = (pci_word & 0xFF000000) >> 24;

                        pci_address &= ~0xFC;
                        pci_address |= 3 << 2;
                        MAGIC.wIOs32( 0x0CF8, pci_address );

                        pci_word = MAGIC.rIOs32( 0x0CFC );
                        pci_device.bist     = pci_word  & 0x000000FF;
                        pci_device.header   = (pci_word & 0x0000FF00) >>  8;
                        pci_device.latency  = (pci_word & 0x00FF0000) >> 16;
                        pci_device.clg      = (pci_word & 0xFF000000) >> 24;

                        pci_device.printPciDeviceDescription();
                    }
                }
            }
        }
    }
}
