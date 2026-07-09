package PaooGame.Menu;

import java.awt.*;

/**
 * @interface UIComponent
 * @brief Common interface for all the UI components in the game's menus
 *
 * Any UI components used in the menus has to implement this interface, having to
 * support rendering, initialization, positioning, sizing and visibility control.
 */

public interface UIComponent
{
    void renderComponent();
    void initComponent();
    boolean setPosition(Point p);
    void setSize(Dimension d);
    void setVisibility(boolean b);
    boolean isActive();
}
