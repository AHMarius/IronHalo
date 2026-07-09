package PaooGame.Input;

import PaooGame.Entities.Controllable;
import PaooGame.Math.Vector2;

/**
 * @class MoveCommand
 * @brief Represents the movement command for a entity.
 *
 * This class encapsulates the movement direction and the target entity.
 */
public class MoveCommand implements Command
{
    private final Vector2 direction;
    private final Controllable target;

    /**
     * @brief Creates a movement command
     * @param direction The direction in which the entity should move.
     * @param target The controllable entity on which the movement is applied
     */
    public MoveCommand(Vector2 direction,Controllable target)
    {
        this.direction=direction;
        this.target=target;
    }

    /**
     * @brief Executes the movement.
     *
     * If the parameter is not null, the command is executed on it.
     * Otherwise, the target stored inside the command is used
     * @param controllable The entity on which the movement will be applied
     */
    @Override
    public void execute(Controllable controllable)
    {
        if(controllable!=null)
            controllable.move(direction,1f);
        else if(target!=null)
            target.move(direction,1f);
    }
}
