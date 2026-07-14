package programs;

/*
Abstract class from which program implementations can be derived
*/

public abstract class Program {
    public abstract void init();
    public abstract void update( boolean from_keyboard, byte byte1, byte byte2, byte byte3 );
}
