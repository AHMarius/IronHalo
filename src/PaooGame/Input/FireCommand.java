package PaooGame.Input;

import PaooGame.Entities.Controllable;

/**
 * @class FireCommand
 * @brief Represents the firing command for a entity.
 *
 * This class encapsulates the shooting action and executes in on
 * a Controllable object.
 */
public class FireCommand implements Command
{
    private final Controllable target;

    /**
     * @brief Creates a firing command for a target
     * @param target The controllable entity on which the command will be
     * executed
     */
    public FireCommand(Controllable target)
    {
        this.target=target;
    }

    /**
     * @brief Executes the firing action.
     *
     * If the parameter is not null, the command is executed on it.
     * Otherwise, the target stored inside the command is used
     * @param controllable The entity on which the command will be applied
     */
    @Override
    public void execute(Controllable controllable)
    {
        if(controllable!=null)
            controllable.fire();
        else if(target!=null)
            target.fire();
    }
}
