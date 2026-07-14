package rte;

public class SMthdBlock { //Instance variables have been added to this class
    public String namePar; //basic name, fully qualified parameter types
    public SMthdBlock nextMthd; //Next method of the current class
    public int modifier; //Modfier for this method
    public int[] lineInCodeOffset; //Optional mapping of source line numbers to machine code**
    public SIntfDesc owner;
}
