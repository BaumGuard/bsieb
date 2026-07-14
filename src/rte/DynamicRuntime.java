package rte;

import kernel.memory.EmptyObject;
import kernel.memory.MemoryMap;
import kernel.memory.MemoryTypes;

public class DynamicRuntime {
    public static Object first_allocated_object = null;

    private static Object prev_object = null;
    private static Object first_empty_object = null;


    public static void createEmptyObjects() {
        int continuation = 0;

        SClassDesc class_desc = MAGIC.clssDesc( "EmptyObject" );

        Object prev_empty_object = null;

        do {
            MemoryMap.getSystemMemoryMap( continuation++ );
            if ( MemoryMap.type == MemoryTypes.MEMORY_AVAILABLE && MemoryMap.base >= 0x100000 ) {
                Object empty_object = MAGIC.cast2Obj( (int)(MemoryMap.base + MAGIC.getInstRelocEntries("EmptyObject")*MAGIC.ptrSize) );
                MAGIC.assign( empty_object._r_type, (SClassDesc) MAGIC.clssDesc("EmptyObject") );
                MAGIC.assign( empty_object._r_relocEntries, MAGIC.getInstRelocEntries("EmptyObject") );
                MAGIC.assign( empty_object._r_scalarSize, (int)((MemoryMap.len&~3) - MAGIC.getInstRelocEntries("EmptyObject")*MAGIC.ptrSize) );
                //MAGIC.assign( empty_object._r_next, 0 );

                if ( first_empty_object == null ) {
                    first_empty_object = empty_object;
                }

                if ( prev_empty_object != null ) {
                    MAGIC.assign( prev_empty_object._r_next, empty_object );
                }

                prev_empty_object = empty_object;
            }
        }
        while( MemoryMap.has_next_map );
    }

    public static int allocateMemoryBlock( int relocEntries, int scalarSize, SClassDesc class_desc ) {
        int mem_size = relocEntries*MAGIC.ptrSize + scalarSize;

        // Look for an empty object with a size sufficient for the memory
        // that should be allocated
        boolean sufficient_block_found = false;

        Object current_obj = first_empty_object;
        while( current_obj != null ) {
            if ( mem_size <= current_obj._r_scalarSize - MAGIC.getInstScalarSize("EmptyObject") ) {
                sufficient_block_found = true;
                break;
            }
            current_obj = current_obj._r_next;
        }

        // If no sufficient block could be found
        if ( !sufficient_block_found ) {
            return -1;
        }


        int obj_address = MAGIC.cast2Ref(current_obj) + current_obj._r_scalarSize - scalarSize;

        MAGIC.assign( current_obj._r_scalarSize, current_obj._r_scalarSize - mem_size );

        return obj_address;
    }


    public static int allignedAllocate( int mem_size, int allign ) {
        // Look for an empty object with a size sufficient for the memory
        // that should be allocated
        boolean sufficient_block_found = false;

        Object current_obj = first_empty_object;
        while( current_obj._r_next != null ) {
            if ( mem_size <= current_obj._r_scalarSize - MAGIC.getInstScalarSize("EmptyObject") ) {
                sufficient_block_found = true;
                break;
            }
            current_obj = current_obj._r_next;
        }

        // If no sufficient block could be found
        if ( !sufficient_block_found ) {
            return -1;
        }


        int addr = MAGIC.cast2Ref(current_obj) + current_obj._r_scalarSize - mem_size;
        addr &= ~(allign - 1);

        int size = MAGIC.cast2Ref(current_obj) + current_obj._r_scalarSize - addr;

        MAGIC.assign( current_obj._r_scalarSize, size );

        return addr;
    }


    public static void freeMemoryBlock( Object obj ) {
        Object empty_object = first_empty_object;
        int obj_base_address = MAGIC.cast2Ref( obj );
        int empty_object_base_address = MAGIC.cast2Ref( empty_object );
        int next_empty_object_address = MAGIC.cast2Ref( empty_object._r_next );

        while( empty_object._r_type != null ) {
            if (
                obj_base_address < empty_object_base_address ||
                obj_base_address > next_empty_object_address
            )
            {
                break;
            }

            empty_object = empty_object._r_next;
            empty_object_base_address = MAGIC.cast2Ref( empty_object );
            next_empty_object_address = MAGIC.cast2Ref( empty_object._r_next );
        }


        int obj_lower_address = MAGIC.cast2Ref( obj ) - obj._r_relocEntries*MAGIC.ptrSize;
        int obj_upper_address = MAGIC.cast2Ref( obj ) + obj._r_scalarSize;

        // If the object is adjacent to the empty object, merge the empty object
        // with the object to delete
        if ( objectsAreAdjacent(empty_object, obj) ) {
            MAGIC.assign( empty_object._r_scalarSize, empty_object._r_scalarSize + obj_upper_address - obj_lower_address );
        }

        // If the object is not adjacent to the empty object, create an empty object
        // in place of the object to delete and concatenate the empty objects
        else {
            Object new_empty_object = MAGIC.cast2Obj( obj_base_address );
            MAGIC.assign( new_empty_object._r_type, MAGIC.clssDesc( "EmptyObject" ) );
            MAGIC.assign( new_empty_object._r_scalarSize, obj._r_scalarSize );
            MAGIC.assign( new_empty_object._r_next, empty_object._r_next );

            MAGIC.assign( empty_object._r_next, new_empty_object );
        }
    }

    private static boolean objectsAreAdjacent( Object o1, Object o2 ) {
        int o1_upper_address = MAGIC.cast2Ref( o1 ) + o1._r_scalarSize;
        int o2_lower_address = MAGIC.cast2Ref( o2 ) - o2._r_relocEntries;

        return o1_upper_address == o2_lower_address;
    }

    public static Object newInstance( int scalarSize, int relocEntries, SClassDesc type ) {

        // Memory alignment: Round up to next multiple of 4 in case scalarSize
        // is not divisible by 4
        scalarSize = (scalarSize + 3) & ~3;
        int relocSize = relocEntries * MAGIC.ptrSize;
        int object_size = scalarSize + relocSize;

        int obj_address = allocateMemoryBlock( relocEntries, scalarSize, type );

        if ( obj_address == -1 ) {
            MAGIC.inline( 0xCC );
        }


        int start_address = obj_address - relocSize;

        // Initialize the object to 0
        for ( int i = 0; i < object_size; i += 4 ) {
            MAGIC.wMem32( i + start_address, 0 );
        }


        // Create a new object and initialize it
        Object obj = MAGIC.cast2Obj( obj_address );
        MAGIC.assign( obj._r_scalarSize,     scalarSize );
        MAGIC.assign( obj._r_relocEntries,   relocEntries );
        MAGIC.assign( obj._r_type,           type );

        // Set the _r_next pointer of the previous object to the
        // address of the newly created object
        if ( prev_object != null ) {
            MAGIC.assign( prev_object._r_next, obj );
        }
        prev_object = obj;


        if ( first_allocated_object == null ) {
            first_allocated_object = obj;
        }

        return obj;
    }

    public static SArray newArray(int length, int arrDim, int entrySize, int stdType, Object unitType) {
        int scS, rlE; //temporary variables
        SArray me; //Array to be created
        scS=MAGIC.getInstScalarSize("SArray"); //Scalar size for an empty array
        rlE=MAGIC.getInstRelocEntries("SArray"); //Number of relocs in an empty array
        if (arrDim>1 || entrySize<0) rlE+=length; //Array has reloc elements
        else scS+=length*entrySize; //Array has scalar elements
        me=(SArray)newInstance(scS, rlE, MAGIC.clssDesc("SArray")); //allocate
        me.length=length; //Record array length in the array
        me._r_dim=arrDim; //Record the dimension of the array in the array
        me._r_stdType=stdType; //Record the array's type
        me._r_unitType=unitType; //Record the reloc type
        return me; //Return the array to the caller
    }


    public static void newMultArray(SArray[] parent, int curLevel, int destLevel, int length, int arrDim, int entrySize, int stdType, Object unitType) {
        int i; //temporary variable
        if (curLevel+1<destLevel) { //If there is more than one more dimension still needed
            curLevel++; //increment the current dimension
            for (i=0; i<parent.length; i++) //Fill every element with an array
                newMultArray((SArray[])((Object)parent[i]), curLevel, destLevel, length, arrDim, entrySize, stdType, unitType);
        }
        else { //If only one more dimension is needed
            destLevel=arrDim-curLevel; //Target dimension of an element
            for (i=0; i<parent.length; i++) //Fill every element with the target type
                parent[i]=newArray(length, destLevel, entrySize, stdType, unitType);
        }
    }

    public static boolean isInstance(Object o, SClassDesc dest, boolean asCast) {
        SClassDesc check; //temporary variable
        if (o==null) { //Check for null
        if (asCast) return true; //null can always be converted
            return false; //null is not an instance
        }
        check=o._r_type; //Identify object type for further comparisons
        while (check!=null) { //Find the appropriate class
            if (check==dest) return true; //Matching class found
            check=check.parent; //Try parent class
        }
        if (asCast) while(true); //Conversion error
        return false; //Object does not match class
    }

    public static SIntfMap isImplementation(Object o, SIntfDesc dest, boolean asCast) {
        SIntfMap check; //temporary variable
        if (o==null) return null; //null implements nothing
        check=o._r_type.implementations; //Establish a list of interface maps
        while (check!=null) { //Find matching interface
            if (check.owner==dest) return check; //Interface found, return map
            check=check.next; //try next interface map
        }
        if (asCast) while(true); //Conversion error
        return null; //Object does not match interface
    }

    public static boolean isArray(SArray o, int stdType, Object unitType, int dim, boolean asCast) { //o is actually an object, check made below!
        SClassDesc clss; //temporary variable
        if (o==null) { //Check for null
            if (asCast) return true; //null can always be converted
            return false; //null is not an instance
        }
        if (o._r_type!=MAGIC.clssDesc("SArray")) { //Check if object is an array
            if (asCast) while(true); //Conversion error
            return false; //not an array
        }
        if (unitType==MAGIC.clssDesc("SArray")) { //Special handling for SArray
            if (o._r_unitType==MAGIC.clssDesc("SArray")) dim--; //Array of SArrays
            if (o._r_dim>dim) return true; //Sufficient remaining depth
            if (asCast) while(true); //Conversion error
            return false; //Not an SArray
        }
        if (o._r_stdType!=stdType || o._r_dim<dim) { //necessary constraints
            if (asCast) while(true); //Conversion error
            return false; //Array with non-matching element type
        }
        if (stdType!=0) { //Array of primitives
            if (o._r_dim==dim) return true; //matching depth
            if (asCast) while(true); //Conversion error
            return false; //Array with non-matching element type
        }
        //Type check necessary
        if (o._r_unitType._r_type==MAGIC.clssDesc("SClassDesc")) { //Instances
            clss=(SClassDesc)o._r_unitType;
            while (clss!=null) {
                if (clss==unitType) return true;
                clss=clss.parent;
            }
        }
        else { //Interfaces not supported
            while(true); //not supported
        }
        if (asCast) while(true); //Conversion error
        return false; //Array with non-matching element type
    }

    public static void checkArrayStore(SArray dest, SArray newEntry) {
        //newEntry ist actually an object, must be checked with isArray!
        if (dest._r_dim>1) isArray(newEntry, dest._r_stdType, dest._r_unitType, dest._r_dim-1, true); //Check the array with isArray
        // If the dimension of the array is > 1
        else if (dest._r_unitType==null) while (true); //Allocation error
        // if the destination array doesn't have reloc elements
        else {
            // Instance check in all other cases
            if (dest._r_unitType._r_type==MAGIC.clssDesc("SClassDesc"))
                isInstance(newEntry, (SClassDesc)dest._r_unitType, true);
            else
                isImplementation(newEntry, (SIntfDesc)dest._r_unitType, true);
        }
    }
}

