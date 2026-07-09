package PaooGame.Shop;

import PaooGame.Entities.Player;
import PaooGame.Menu.UpgradeMenu;

/**
 * @class ShopManager
 * @brief Manages the player's interaction flow with the shop system.
 * This class controls shop-related state transitions, opening and closing
 * of the upgrade menu, and rules related to docking and leaving the shop.
 */
public class ShopManager
{
    private final Player        player;
    private final UpgradeMenu   upgradeMenu;
    private ShopState           state;
    private boolean             playerInsideShopMap;
    private Docking             docking;

    public ShopManager(Player player,UpgradeMenu upgradeMenu)
    {
        this.player=player;
        this.upgradeMenu=upgradeMenu;
        this.state=ShopState.NONE;
        this.playerInsideShopMap=false;
        this.docking=null;
    }

    /**
     * @brief Updates whether the player is currently inside the shop map or not.
     * This method also updates the shop state and hides the upgrade menu
     * when the player leaves the shop area.
     * @param insideShopMap true if the player is inside the shop map
     */
    public void setPlayerInsideShopMap(boolean insideShopMap)
    {
        this.playerInsideShopMap=insideShopMap;
        if(!insideShopMap)
        {
            state=ShopState.NONE;
            if(upgradeMenu.isVisible())
                upgradeMenu.hide();
        }
        else if(state==ShopState.NONE)
        {
            state=ShopState.IN_SHOP_MAP;
        }
    }

    public void update()
    {
        if(!playerInsideShopMap||player==null||docking==null)
            return;
        docking.updateExitLock(player);
        if(state==ShopState.SHOP_OPEN||state==ShopState.DOCKED)
        {
            docking.snapPlayerToCenter(player);
            return;
        }
        if(state==ShopState.IN_SHOP_MAP&&docking.canStartDocking(player))
            state=ShopState.MAGNET_PULL;
        if(state==ShopState.MAGNET_PULL)
        {
            if(!docking.isInsideActivationRadius(player))
            {
                state=ShopState.IN_SHOP_MAP;
                return;
            }
            docking.pullPlayer(player);
            if(docking.isInsideDockRadius(player))
            {
                docking.snapPlayerToCenter(player);
                state=ShopState.DOCKED;
            }
        }
    }

    public void onInteractPressed()
    {
        if(state==ShopState.DOCKED)
        {
            upgradeMenu.show();
            state=ShopState.SHOP_OPEN;
        }
    }

    public void onEscapePressed()
    {
        if(state==ShopState.SHOP_OPEN)
        {
            upgradeMenu.hide();
            state=ShopState.DOCKED;
        }
        else if(state==ShopState.DOCKED||state==ShopState.MAGNET_PULL)
        {
            undockPlayer();
        }
    }

    /**
    * @brief Closes the shop menu from the user interface.
    */
    public void closeShopFromUI()
    {
        if(state==ShopState.SHOP_OPEN)
        {
            upgradeMenu.hide();
            state=ShopState.DOCKED;
        }
    }

    /**
     * @brief Undocks the player from the shop.
     * The menu is hidden and the shop state returns to the shop map state.
     */
    private void undockPlayer()
    {
        upgradeMenu.hide();
        if(docking!=null)
            docking.undockPlayer(player);
        state=ShopState.IN_SHOP_MAP;
    }

    public ShopState getState()
    {
        return state;
    }

    public boolean isShopOpen()
    {
        return state==ShopState.SHOP_OPEN;
    }

    public boolean isMovementLocked()
    {
        return state==ShopState.SHOP_OPEN||state==ShopState.MAGNET_PULL||state==ShopState.DOCKED;
    }

    public void setDockingStation(Docking docking)
    {
        this.docking=docking;
    }

    /*
    *public void debugForceDocked()
    *{
    *    state=ShopState.DOCKED;
    *}
    */
}
