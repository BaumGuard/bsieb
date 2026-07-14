package rte;

public class SPackage { //Extra class
    public static SPackage root; //static field for root package
    public String name; //Basic name of the package
    public SPackage outer; //Parent package, noPackOuter deactivated*
    public SPackage subPacks; //first child package
    public SPackage nextPack; //next package at the same level of the package hierarchy
    public SClassDesc units; //first unit of the current package
}
