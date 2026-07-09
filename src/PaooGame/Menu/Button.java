package PaooGame.Menu;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

/**
 * @class Button
 * @brief Graphical button component used in the game.
 *
 * This class extends JButton and implements both UIComponent and InteractableCoponent.
 */
public class Button extends JButton implements UIComponent, InteractableComponent
{
    public String label;
    private ActionListener listener;
    private boolean active;

    /**
     * @brief Construcs a button using an image path as visual resource.
     * @param label The path to the image used as visual resource for the button.
     */
    public Button(String label)
    {
        this.label=label;
        this.listener=null;
        this.active=true;
    }

    @Override
    public void renderComponent()
    {
        setVisible(this.active);
        setEnabled(this.active);
        revalidate();
        repaint();
    }

    @Override
    public void initComponent()
    {
        setVisible(this.active);
        setEnabled(this.active);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setOpaque(false);
    }

    @Override
    public boolean setPosition(Point p)
    {
        if(p==null)return false;
        setLocation(p);
        return true;
    }

    @Override
    public void setSize(Dimension d)
    {
        if(d==null)return;
        super.setSize(d);
        setPreferredSize(d);

        ImageIcon originalIcon=new ImageIcon(this.label);
        Image scaledImage=originalIcon.getImage().getScaledInstance(d.width,d.height,Image.SCALE_SMOOTH);
        setIcon(new ImageIcon(scaledImage));
    }

    @Override
    public void setVisibility(boolean b)
    {
        this.active=b;
        setEnabled(b);
        setVisible(b);
    }

    @Override
    public boolean isActive()
    {
        return this.active;
    }

    /**
     * @brief Assigns an action listener to the button.
     * @param listener The action to be executed when the button is pressed.
     */
    @Override
    public void setFunctionality(ActionListener listener)
    {
        this.listener=listener;
        addActionListener(listener);
    }

    /**
     * @brief Triggers the interaction behavior associated with the button.
     */
    @Override
    public void interactFunctionality()
    {
        if(listener!=null)
            listener.actionPerformed(new ActionEvent(this,ActionEvent.ACTION_PERFORMED,"button_click"));
    }

    public String getLabel()
    {
        return label;
    }
}
