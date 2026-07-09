package PaooGame.Menu;

/**
 * @interface Menu
 * @brief Common interface for all of the game menus.
 *
 * A menu has to be able to render its components and support operations like adding, removing or enabling/disabling components.
 */

public interface Menu
{
    boolean renderComponents();
    boolean addComponent(UIComponent component);
    boolean deleteComponentAtIndex(int index);
    /**
     * @brief  Changes the active state of the component identified by a tag.
     *
     * @param tag The identifier of the target.
     * @param active The new active state
     * @return true if the operation is succesfull, false otherwise.
     */
    boolean setActiveByTag(String tag, boolean active);
}
