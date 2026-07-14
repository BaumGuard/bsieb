package gui.actions;

/*
Abstract class for action handlers (click, hover, drag, untouched)

The function execute() is a callback function which the
event handler (GUIEventHandler) runs when it detects the
event.
The concrete implementation of the Action is given to the GUIElement
instance.
*/

public abstract class Action {
    public void execute() {}
}
