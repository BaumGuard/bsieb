package rte;

public class SClassDesc { //Instance variables have been added to this class
    public SClassDesc parent; //Already part of the class descriptor: class extended by this one
    public SIntfMap implementations; //Already part of the class descriptor: implemented interfaces
    public SClassDesc nextUnit; //next unit of the current package
    public String name; //basic name of the unit
    public SPackage pack; //Package this unit belongs to, noClassPack deactivated
    public SMthdBlock mthds; //first method of this unit
    public int modifier; //Modifier of this unit, noClassMod deactivated*
}
