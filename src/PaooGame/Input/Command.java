package PaooGame.Input;

import PaooGame.Entities.Controllable;

/**
 * @interface Command
 * @brief Common interface for commands generated from input.
 *
 * This interface is part of the Command pattern and allows encapsulating
 * actions that will be executed on a controllable object.
 */
public interface Command
{
    /**
     * @brief Executes the action associated with the command on the entity.
     * @param controllable The entity on which the command will be applied
     */
    void execute(Controllable controllable);
}
