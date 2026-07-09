package PaooGame.Input;

import PaooGame.Entities.Controllable;
import PaooGame.Math.Vector2;

import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.ArrayList;

/**
 * @class KeyboardInputSource
 * @brief Handles keyboard input and transforms it into commands.
 * This class gets the keyboard events, stores the state of relevant keys,
 * and then generates Command objects than can later be executed on an entity.
 */
public class KeyboardInputSource extends KeyAdapter implements InputSource
{
    private boolean drivePressed;
    private boolean nextWeaponPressed;
    private boolean previousWeaponPressed;
    private boolean interactPressed;
    private boolean escapePressed;
    private final Controllable target;
    private Vector2 currentAimDirection;
    private boolean transitionPressed;

    /**
     * @brief Creates a keyboard-based input source.
     * @param target The entity associated with this input source.
     */
    public KeyboardInputSource(Controllable target)
    {
        this.target=target;
        this.currentAimDirection=new Vector2(0.0f,-1.0f);
    }

    /**
     * @brief Attaches the keyboard listener to the graphical component.
     * The component is made focusable so that it can receive keyboard events.
     * @param component The component to which the listener is attached.
     */
    public void attachTo(Component component)
    {
        if(component==null)
            return;
        component.addKeyListener(this);
        component.setFocusable(true);
        component.requestFocus();
    }

    /**
     * @brief Updates the current aim direction.
     * @param currentAimDirection The new direction
     */
    public void setCurrentAimDirection(Vector2 currentAimDirection)
    {
        if(currentAimDirection!=null)
            this.currentAimDirection=currentAimDirection;
    }

    /**
     * @brief Handles a key pressed event.
     * Depending on the key that was pressed, it updates the state
     * of the commands associated with player control.
     * @param e The event generated when a key is pressed
     */
    @Override
    public void keyPressed(KeyEvent e)
    {
        switch(e.getKeyCode())
        {
            case KeyEvent.VK_W : drivePressed=true;
                break;
            case KeyEvent.VK_X : nextWeaponPressed=true;
                break;
            case KeyEvent.VK_Z : previousWeaponPressed=true;
                break;
            case KeyEvent.VK_E : interactPressed=true;
                break;
            case KeyEvent.VK_ESCAPE : escapePressed=true;
                break;
            case KeyEvent.VK_Q : transitionPressed=true;
                break;
        }
    }

    /**
     * @param e The event generated when a key is released.
     */
    @Override
    public void keyReleased(KeyEvent e)
    {
        if(e.getKeyCode()==KeyEvent.VK_W)
            drivePressed=false;
    }

    /**
     * @brief Generates the list of commands corresponding to the current input state.
     * This method transforms the key states into Command objects.
     * @return The list of commands generated at the moment.
     */
    @Override
    public List<Command> pollInputs()
    {
        List<Command> commands=new ArrayList<>();
        if(drivePressed)
            commands.add(new MoveCommand(currentAimDirection,target));
        if(previousWeaponPressed)
        {
            commands.add(new PreviousWeaponCommand(target));
            previousWeaponPressed=false;
        }
        if(nextWeaponPressed)
        {
            commands.add(new NextWeaponCommand(target));
            nextWeaponPressed=false;
        }
        return commands;
    }

    /**
     * @brief Consumes the interact key state and
     * returns the current value and resets the internal flag
     * @return true if the interact key was pressed
     */
    public boolean consumeInteractPressed()
    {
        boolean value=interactPressed;
        interactPressed=false;
        return value;
    }

    /**
     * @brief Consumes the escape key state and
     * returns the current value and resets the internal flag
     * @return true is the Escape key was pressed
     */
    public boolean consumeEscapePressed()
    {
        boolean value=escapePressed;
        escapePressed=false;
        return value;
    }

    /**
     * @brief Consumes the transition key state and
     * returns the current value and resets the internal flag.
     * @return true if the transition key was pressed
     */
    public boolean consumeTransitionPressed()
    {
        boolean value=transitionPressed;
        transitionPressed=false;
        return value;
    }
}
