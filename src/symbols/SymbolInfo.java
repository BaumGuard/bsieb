package symbols;

/*
Class for storing the class and method name for debug symbol resolving
*/
public class SymbolInfo {
    public boolean syminfo_found;
    public String class_name;
    public String method_name;

    public SymbolInfo( boolean syminfo_found, String class_name, String method_name ) {
        this.syminfo_found = syminfo_found;
        this.class_name    = class_name;
        this.method_name   = method_name;
    }
}
