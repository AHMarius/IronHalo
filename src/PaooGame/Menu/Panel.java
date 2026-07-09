package PaooGame.Menu;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;

/**
 * @class Panel
 * @brief Container used to store and manage menu UI components.
 *
 * This class extends JPanel and implements UIComponent and Menu. It keeps an internal list of UIComponent objects.
 * It is responsible for rendering, initializing and managing the components that belong to a menu
 */
public class Panel extends JPanel implements UIComponent, Menu
{
    private List<UIComponent> components;
    private LayoutManager layout;

    /**
     * @brief Constructs an empty panel for UI components.
     */
    public Panel()
    {
        this.components=new ArrayList<>();
        this.layout=null;
    }

    @Override
    public void renderComponent()
    {
        renderComponents();
        revalidate();
        repaint();
    }

    @Override
    public void initComponent()
    {
        setLayout(this.layout);
    }

    /**
     * @brief Sets the position of the panel inside the parent container.
     * @param p The new position of the panel.
     * @return true if the position was set succesfully, false otherwise.
     */
    @Override
    public boolean setPosition(Point p)
    {
        if(p==null)return false;
        setLocation(p);
        return true;
    }

    /**
     * @brief Sets the size of the panel.
     *
     * This method updates both the actual size and the preferred size of the panel,
     * so that layout managers and manual positioning have a consistent behavior.
     *
     * @param d the dimension specifying the new size of this component
     */
    @Override
    public void setSize(Dimension d)
    {
        if(d==null)return;
        super.setSize(d);
        setPreferredSize(d);
    }

    /**
     * @brief Changes the visibility and the enabled state of the panel.
     *
     * When the panel is hidden, it is also disabled. When is visible,
     * it is also enabled.
     * @param b true to make the panel visible and enabled, false otherwise.
     */
    @Override
    public void setVisibility(boolean b)
    {
        setVisible(b);
        setEnabled(b);
    }

    @Override
    public boolean isActive()
    {
        return isVisible()&&isEnabled();
    }

    @Override
    public boolean renderComponents()
    {
        for(UIComponent component: this.components)
            component.renderComponent();
        revalidate();
        repaint();
        return true;
    }

    /**
     * @brief Adds a new UI component to the panel.
     *
     * The component is stored in the components list, and if it is a Swing component,
     * added visually to the panel. The panel is then refreshed so that the change can be visible.
     * @param component The UI component to be added
     * @return true if the component was added successfully, false otherwise
     */
    @Override
    public boolean addComponent(UIComponent component)
    {
        if(component==null)return false;
        components.add(component);
        if(component instanceof Component)
            add((Component)component);
        revalidate();
        repaint();
        return true;
    }

    /**
     * @brief Removes a UI component from the panel by index.
     *
     * The component is removed from the internal list and, if it is
     * a Swing component, it is removed from the visual container as well.
     * The panel is then refreshed.
     * @param index The index of the component that has to be removed.
     * @return true is the component was removed successfully, false otherwise
     */
    @Override
    public boolean deleteComponentAtIndex(int index)
    {
        if(index<0||index>=this.components.size())return false;
        UIComponent component=this.components.remove(index);
        if(component instanceof Component)
            remove((Component)component);
        revalidate();
        repaint();
        return true;
    }

    @Override
    public boolean setActiveByTag(String tag, boolean active)
    {
        if(tag==null)return false;
        boolean found=false;
        for(UIComponent component: components)
            if(component instanceof TextComponent)
            {
                TextComponent textComponent=(TextComponent)component;
                if(tag.equals(textComponent.getText()))
                {
                    textComponent.setVisibility(active);
                    found=true;
                }
            }
            else
            if(component instanceof ImageComponent)
            {
                ImageComponent imageComponent=(ImageComponent)component;
                if(tag.equals(imageComponent.getImagePath()))
                {
                    imageComponent.setVisibility(active);
                    found=true;
                }
            }
            else
            if(component instanceof Button)
            {
                Button button=(Button)component;
                if(tag.equals(button.getLabel()))
                {
                    button.setVisibility(active);
                    found=true;
                }
            }
            else
            if(component instanceof Panel)
            {
                if(((Panel)component).setActiveByTag(tag,active))
                    found=true;
            }
        return found;
    }

    /**
     * @brief Sets the layout manager used by the panel
     *
     * The given layout is stored internally and immediately applied
     * to the panel.
     * @param layout The layout manager to assign to the panel.
     */
    public void setPanelLayout(LayoutManager layout)
    {
        this.layout=layout;
        setLayout(this.layout);
    }
}
