package PaooGame.Weapons;

import PaooGame.Entities.Entity;

/**
 * @class WeaponHolder
 * @brief Holds and manages a weapon for an entity.
 * This class acts as a container for a Weapon instance,
 * allowing entities to use and update their equipped weapon
 */
public class WeaponHolder
{
    private Weapon weapon;

    public WeaponHolder()
    {
    }

    public Weapon getWeapon()
    {
        return weapon;
    }

    public void setWeapon(Weapon weapon)
    {
        this.weapon = weapon;
    }

    /**
     * @param user Entity using the weapon.
     * @brief Uses the equipped weapon.
     * Calls the weapon's use method if a weapon is present.
     */
    public void use(Entity user)
    {
        if (weapon != null) {
            weapon.use(user);
        }
    }

    public void update()
    {
        if(weapon!=null)
            weapon.update();
    }
}
