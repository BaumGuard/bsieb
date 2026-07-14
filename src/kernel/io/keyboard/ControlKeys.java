package kernel.io.keyboard;

public class ControlKeys {
    // Scancodes of special keys
    public static final byte
        LEFT_ARROW  = 0x4B,
        RIGHT_ARROW = 0x4D,
        UP_ARROW    = 0x48,
        DOWN_ARROW  = 0x50,

        CAPS_LOCK   = 0x3A,
        SHIFT_LEFT  = 0x2A,
        SHIFT_RIGHT = 0x36,
        ENTER       = 0x1C,
        DELETE      = 0x0E,
        CTRL        = 0x1D,
        ESC         = 0x01,
        F10         = 0x44;


    // Char representation of the special keys used
    // by the scheduler and the programs
    public static final byte
        CHAR_ENTER =            1,
        CHAR_DELETE =           2,
        CHAR_ARROW_UP =         3,
        CHAR_ARROW_DOWN =       4,
        CHAR_ARROW_LEFT =       5,
        CHAR_ARROW_RIGHT =      6,
        CHAR_CTRL_SHIFT_ESC =   7,
        CHAR_CTRL_I =           8,
        CHAR_CTRL_O =           9,
        CHAR_CTRL_ARROW_LEFT = 10,
        CHAR_CTRL_ARROW_RIGHT= 11;
}
