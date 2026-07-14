package programs;

/*
Class for triggering a page fault for testing/debugging purposes
by accessing the page 0 or a page outside the page table
*/

public class PagefaultTrigger extends Program {
    public void init() {}
    public void update( boolean from_keyboard, byte byte1, byte byte2, byte byte3 ) {}

    /*
    Trigger a page fault

    Args:
     - start    : true -> access the page 0, false -> access the last page
     - write    : true -> Writing access, false -> reading access
    */
    public void triggerPagefault( boolean start, boolean write ) {
        int var;

        if ( start && write )
            MAGIC.wMem32( 0, 0 );
        else if ( start && !write )
            var = MAGIC.rMem32( 0 );
        else if ( !start && write )
            MAGIC.wMem32( 0xFFFFFFFC, 0 );
        else
            var = MAGIC.rMem32( 0xFFFFFFFC );
    }
}
