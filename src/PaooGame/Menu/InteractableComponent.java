package PaooGame.Menu;

import java.awt.event.ActionListener;

/**
 * @interface InteractableComponent
 * @brief Common interface for all the UI components that support user interaction.
 *
 * This interface is used by components that receive and execute actions, such as buttons.
 */

public interface InteractableComponent
{
    void setFunctionality(ActionListener listener);
    void interactFunctionality();
}
