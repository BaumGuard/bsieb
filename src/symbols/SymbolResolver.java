package symbols;

import rte.SPackage;
import rte.SClassDesc;
import rte.SMthdBlock;

/*
Class for resolving in which class and method an EIP value is
*/
public class SymbolResolver {
    static String class_name;
    static String method_name;
    static boolean syminfo_found = false;


    private static void _resolve_internal( SPackage pkg, int eip ) {
        if ( syminfo_found || pkg == null ) {
            return;
        }

        // Recurse into the package tree
        while( pkg != null ) {

            // Iterate over all classes within the current package
            SClassDesc clss = pkg.units;
            while( clss != null ) {

                // Iterate over all methods within the current class
                SMthdBlock mthd = clss.mthds;
                while( mthd != null ) {
                    int start_addr = MAGIC.cast2Ref(mthd) + MAGIC.getCodeOff();
                    int end_addr   = MAGIC.cast2Ref(mthd) + mthd._r_scalarSize;

                    // The method containing the EIP is found by checking
                    // whether the EIP is located between the start and the end address
                    // of the currently examined method
                    if ( eip >= start_addr && eip < end_addr ) {
                        class_name    = clss.name;
                        method_name   = mthd.namePar;
                        syminfo_found = true;
                        return;
                    }

                    mthd = mthd.nextMthd;
                }

                clss = clss.nextUnit;
            }

            // Call the function recursively for all subpackages
            _resolve_internal( pkg.subPacks, eip );

            pkg = pkg.nextPack;
        }
    }

    public static SymbolInfo resolve( int eip ) {
        class_name    = "";
        method_name   = "";
        syminfo_found = false;

        _resolve_internal( SPackage.root.subPacks, eip );

        return new SymbolInfo( syminfo_found, class_name, method_name );
    }

}
