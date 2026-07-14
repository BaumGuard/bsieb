package kernel.memory;

import rte.DynamicRuntime;

public class GarbageCollector {

    /*
    Find all objects reachable from the root set and mark them as non-visited.
    Then mark all objects as visited that can be reached from the reloc entries
    of the objects.
    Afterwards sweep all objects that are still marked as non-visited.
    */
    public static void markAndSweep() {
        // Get the first allocated object on the heap
        Object first_allocated_object = DynamicRuntime.first_allocated_object;
        Object current_object = first_allocated_object;

        // Mark all objects as non-visited
        while( current_object != null ) {
            MAGIC.assign( current_object._r_gcMarked, 0 );
            current_object = current_object._r_next;
        }


        // Visit all reloc entries from the root object and their relocs
        // recursively and mark them as visited
        Object root = MAGIC.cast2Obj( MAGIC.rMem32(MAGIC.imageBase+16) );
        current_object = root;
        while ( current_object != null ) {
            int reloc_addr = MAGIC.cast2Ref( current_object ) - 3 * MAGIC.ptrSize;
            for ( int i = 0; i < current_object._r_relocEntries-2; i++ ) {
                visitObject( MAGIC.cast2Obj(MAGIC.rMem32(reloc_addr)) );
                reloc_addr -= MAGIC.ptrSize;
            }

            current_object = current_object._r_next;
        }


        // Remove all objects that could not be visited
        int next_ref;
        current_object = first_allocated_object;
        while( current_object != null ) {
            next_ref = MAGIC.cast2Ref( current_object._r_next );
            if ( current_object._r_gcMarked == 0 ) {
                DynamicRuntime.freeMemoryBlock( current_object );
            }
            current_object = MAGIC.cast2Obj( next_ref );
        }
    }


    /*
    Visit all objects recursively that are reachable from the reloc entries

    Args:
     - obj  : Object to visit
    */
    private static void visitObject( Object obj ) {
        if ( obj == null || obj._r_gcMarked == 1 ) {
            return;
        }

        // Mark object as visited
        MAGIC.assign( obj._r_gcMarked, 1 );

        int n_relocs = obj._r_relocEntries - 2;

        // Go to the first reloc entry of the object
        int reloc_addr = MAGIC.cast2Ref( obj ) - 3*MAGIC.ptrSize;

        // Visit all referenced objects recursively
        for ( int i = 0; i < n_relocs; i++ ) {
            visitObject( MAGIC.cast2Obj( MAGIC.rMem32(reloc_addr) ) );
            reloc_addr -= MAGIC.ptrSize;
        }
    }
}
