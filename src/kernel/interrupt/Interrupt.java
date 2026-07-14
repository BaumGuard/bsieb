package kernel.interrupt;

public class Interrupt {
    private final static int
        MASTER = 0x20,
        SLAVE  = 0xA0;

    private final static int IDT_START = 0x8000;

    /*
    Return the start address of an interrupt handler in the
    class InterruptHandler
    */
    private static int getIsrAddress( int isr_offset ) {
        return
            MAGIC.rMem32(
                MAGIC.cast2Ref( MAGIC.clssDesc("InterruptHandler") ) +
                isr_offset
            ) +
            MAGIC.getCodeOff();
    }

    /*
    Set an interrupt handler for a specified interrupt in the IDT

    Args:
     - interrupt_id : Index of the interrupt
     - isr_offset   : Offset of the ISR start relative to the class
                      InterruptHandler
    */
    private static void createIdtEntry( int interrupt_id, int isr_offset ) {
        int isr_start = getIsrAddress( isr_offset );

        short offset_left  = (short)( (isr_start & 0xFFFF0000) >>> 16 );
        short offset_right = (short)(isr_start & 0xFFFF);
        short selector = 8;
        short config = (short)0x8E00;

        int entry_start = IDT_START + interrupt_id * 8;

        MAGIC.wMem16( entry_start, offset_right );
        MAGIC.wMem16( entry_start + 2, selector );
        MAGIC.wMem16( entry_start + 4, config );
        MAGIC.wMem16( entry_start + 6, offset_left );
    }

    /*
    Enable the Interrupt Descriptor Table
    */
    public static void setIDTR() {
        long tmp = (((long) IDT_START) << 16) | (long)((48 * 8) - 1);
        MAGIC.inline(0x0F, 0x01, 0x5D);
        MAGIC.inlineOffset(1, tmp);
    }

    /*
    Initialize the Interrupt Descriptor Table
    */
    public static void initIDT() {
        createIdtEntry( 0x03, MAGIC.mthdOff( "InterruptHandler", "InterruptHandler_03" ) );
        createIdtEntry( 0x0E, MAGIC.mthdOff( "InterruptHandler", "InterruptHandler_0E" ) );
        createIdtEntry( 0x20, MAGIC.mthdOff( "InterruptHandler", "InterruptHandler_20" ) );
        createIdtEntry( 0x21, MAGIC.mthdOff( "InterruptHandler", "InterruptHandler_21" ) );
        createIdtEntry( 0x2C, MAGIC.mthdOff( "InterruptHandler", "InterruptHandler_2C" ) );

        setIDTR();
        enableInterrupts();
    }

    /*
    Initialize the Programmable Interrupt Controller (PIC)
    */
    public static void initPIC() {
        programmChip( MASTER, 0x20, 0x04 ); //init offset and slave config of master
        programmChip( SLAVE,  0x28, 0x02 ); //init offset and slave config of slave
    }

    private static void programmChip( int port, int offset, int icw3 ) {
        MAGIC.wIOs8( port++, (byte)0x11 );   // ICW1
        MAGIC.wIOs8( port,   (byte)offset ); // ICW2
        MAGIC.wIOs8( port,   (byte)icw3 );   // ICW3
        MAGIC.wIOs8( port,   (byte)0x01 );   // ICW4
    }

    /*
    Confirm to the Master or Slave that an interrupt has been handeled

    Args:
     - confirmMaster : True  -> Confirm on both Master and Slave
                       False -> Only confirm on Master
    */
    @SJC.Inline
    public static void confirmInterrupt( boolean confirmMaster ) {
        MAGIC.wIOs8( MASTER, (byte)0x20 );
        if( confirmMaster )
            MAGIC.wIOs8( SLAVE, (byte) 0x20 );
    }


    /*
    Enable all interrupts globally
    */
    public static void enableInterrupts() {
        initPIC();
        MAGIC.inline( 0xFB );
    }

    /*
    Disable all interrupts globally
    */
    public static void disableInterrupts() {
        MAGIC.inline( 0xFA );
    }
}
