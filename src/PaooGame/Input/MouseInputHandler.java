package PaooGame.Input;

import PaooGame.Camera.Camera;
import PaooGame.Entities.Player;
import PaooGame.Entities.Controllable;
import PaooGame.Game;
import PaooGame.Math.Vector2;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

/**
 * @class MouseInputHandler
 * @brief Handles input coming from the mouse.
 * This class tracks the cursor position and the state of the left mouse button.
 */
public class MouseInputHandler extends MouseAdapter implements MouseMotionListener, InputSource
{
    private int mouseX;
    private int mouseY;
    private boolean leftPressed;
    private final Controllable target;

    public MouseInputHandler(Controllable target)
    {
        this.target=target;
    }
    /**
     * @brief Attaches the mouse handlers to a graphical component
     * @param component The component on which the mouse events will take action
     */
    public void attachTo(Component component)
    {
        if(component==null)return;
        component.addMouseListener(this);
        component.addMouseMotionListener(this);
    }

    /**
     * @param e The event generated when the left button is pressed.
     */
    @Override
    public void mousePressed(MouseEvent e)
    {
        if(e.getButton()==MouseEvent.BUTTON1)
            leftPressed=true;
    }

    /**
     * @param e The event generated when the left button is released.
     */
    @Override
    public void mouseReleased(MouseEvent e)
    {
        if(e.getButton()==MouseEvent.BUTTON1)
            leftPressed=false;
    }

    /**
     * @brief Updates the mouse position while dragging.
     * @param e The event associated with the drag action.
     */
    @Override
    public void mouseDragged(MouseEvent e)
    {
        mouseX=e.getX();
        mouseY=e.getY();
    }

    /**
     * @brief Updates the current cursor position
     * @param e The event associated with cursor movement.
     */
    @Override
    public void mouseMoved(MouseEvent e)
    {
        mouseX=e.getX();
        mouseY=e.getY();
    }

    /**
     * @brief Calculates the aim direction from the player to the cursor.
     * @param player The player for whom the aim direction is calculated.
     * @return  The normalized aim direction vector.
     */
    public Vector2 getAimDirection(Player player)
    {
        Game game = Game.getInstance();

        float screenCenterX = game.getWidth() * 0.5f;
        float worldOffsetX = screenCenterX - Camera.getInstance().getX();

        float playerScreenX = player.getTransform().position.x + worldOffsetX;
        float playerScreenY = player.getTransform().position.y;

        float dx = mouseX - playerScreenX;
        float dy = mouseY - playerScreenY;

        Vector2 dir = new Vector2(dx, dy);

        if (dir.length() < 0.0001f)
            return new Vector2(0, -1);

        return dir.normalize();
    }

    @Override
    public List<Command> pollInputs()
    {
        List<Command> commands=new ArrayList<>();
        if(leftPressed)
            commands.add(new FireCommand(target));
        return commands;
    }
}
