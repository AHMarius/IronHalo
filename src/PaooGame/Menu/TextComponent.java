package PaooGame.Menu;

import java.awt.*;
import javax.swing.*;

/**
 * @class TextComponent
 * @brief UI component used to display text inside menus.
 *
 *This class extends JLabel and implements UIComponent, providing a way
 * to display and update text elements in the interface.
 */
public class TextComponent extends JLabel implements UIComponent
{
    private String text;
    private boolean active;

    public TextComponent(String text)
    {
        this.text = text;
        this.active = true;
    }

    @Override
    public void renderComponent()
    {
        super.setText(this.text);
        setVisible(this.active);
        setEnabled(this.active);
        revalidate();
        repaint();
    }

    @Override
    public void initComponent()
    {
        super.setText(this.text);
        setForeground(Color.white);//culoarea textului o sa fie alba
        setVisible(this.active);
        setEnabled(this.active);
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
    }

    @Override
    public void setVisibility(boolean b)
    {
        this.active=b;
        setVisible(b);
        setEnabled(b);
    }

    @Override
    public boolean isActive()
    {
        return this.active;
    }

    public String getText()
    {
        return this.text;
    }

    public void  setText(String text)
    {
        this.text=text;
        super.setText(text);
    }
}
