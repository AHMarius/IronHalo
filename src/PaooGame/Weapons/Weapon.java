package PaooGame.Weapons;

import PaooGame.Entities.Entity;

public interface Weapon
{
    void use(Entity user);
    void update();
    String getPlayerSpriteId();
}