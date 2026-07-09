package PaooGame.Input;

import PaooGame.Entities.Controllable;

/**
 * @class NextWeaponCommand
 * @brief Represents the command for selecting the next weapon.
 */
public class NextWeaponCommand implements Command
{
    private final Controllable target;

    /**
     * @brief Creates the command.
     * @param target The entity on which the command will be applied.
     */
    public NextWeaponCommand(Controllable target)
    {
        this.target=target;
    }

    /**
     * @brief Executes the switch to the next weapon.
     * @param controllable The entity on which the command will be applied.
     */
    @Override
    public void execute(Controllable controllable)
    {
        if(controllable!=null)
            controllable.nextWeapon();
        else if(target!=null)
            target.nextWeapon();
    }
}
