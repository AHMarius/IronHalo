package PaooGame.Input;

import PaooGame.Entities.Controllable;

/**
 * @class PreviousWeaponCommand
 * @brief Represents the command for selecting the previous weapon.
 */
public class PreviousWeaponCommand implements Command
{
    private final Controllable target;

    /**
     * @brief Creates the command.
     * @param target The entity on which the command will be applied.
     */
    public PreviousWeaponCommand(Controllable target)
    {
        this.target=target;
    }

    /**
     * @brief Executes the switch to the previous weapon.
     * @param controllable The entity on which the command will be applied.
     */
    @Override
    public void execute(Controllable controllable)
    {
        if(controllable!=null)
            controllable.previousWeapon();
        else if(target!=null)
            target.previousWeapon();
    }
}
