package PaooGame.Menu;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * @class EnhancedButton
 * @brief Custom button component with image-based visual states.
 * This class extends JButton and provides support for normal, hover,
 * pressed and disabled textures.
 */
public class EnhancedButton extends JButton implements UIComponent, InteractableComponent
{
    private final String normalPath;
    private final String hoverPath;
    private final String pressedPath;
    private final String disabledPath;
    private boolean active;

    public EnhancedButton(String normalPath,String hoverPath,String pressedPath,String disabledPath)
    {
        this.normalPath=normalPath;
        this.hoverPath=hoverPath;
        this.pressedPath=pressedPath;
        this.disabledPath=disabledPath;
        this.active=true;
    }

    @Override
    public void renderComponent()
    {
        setVisible(active);
        setEnabled(active);
        revalidate();
        repaint();
    }

    /**
     * @brief Initializes the visual configuration and mouse behavior of the button.
     */
    @Override
    public void initComponent()
    {
        setBorderPainted(false);
        setContentAreaFilled(false);
        setFocusPainted(false);
        setOpaque(false);
        setVisible(active);
        setEnabled(active);
        addMouseListener(new MouseAdapter()
        {
            @Override
            public void mouseEntered(MouseEvent e)
            {
                if(isEnabled()&&hoverPath!=null)
                    setScaledIcon(hoverPath);
            }

            @Override
            public void mouseExited(MouseEvent e)
            {
                if(isEnabled())
                    setScaledIcon(normalPath);
            }

            @Override
            public void mousePressed(MouseEvent e)
            {
                if(isEnabled()&&pressedPath!=null)
                    setScaledIcon(pressedPath);
            }

            @Override
            public void mouseReleased(MouseEvent e)
            {
                if(isEnabled()&&hoverPath!=null)
                    setScaledIcon(hoverPath);
            }
        });
    }

    @Override
    public boolean setPosition(Point p)
    {
        if(p==null)
            return false;
        setLocation(p);
        return true;
    }

    @Override
    public void setSize(Dimension d)
    {
        if(d==null)
            return;
        super.setSize(d);
        setPreferredSize(d);
        if(isEnabled())setScaledIcon(normalPath);
        else setScaledIcon(disabledPath);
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
        return active;
    }

    /**
     * @brief Assigns an action listener to the button.
     * @param listener The action listener that defines the button functionality.
     */
    @Override
    public void setFunctionality(java.awt.event.ActionListener listener)
    {
        addActionListener(listener);
    }

    /**
     * @brief Simulates a click on the button.
     */
    @Override
    public void interactFunctionality()
    {
        doClick();
    }

    @Override
    public void setEnabled(boolean enabled)
    {
        super.setEnabled(enabled);
        if(getWidth()>0&&getHeight()>0)
        {
            if(enabled||disabledPath==null)setScaledIcon(normalPath);
            else setScaledIcon(disabledPath);
        }
    }

    private void setScaledIcon(String path)
    {
        if(path==null)return;
        ImageIcon originalIcon=new ImageIcon(path);
        Image scaledImage=originalIcon.getImage().getScaledInstance(getWidth(),getHeight(),Image.SCALE_SMOOTH);
        setIcon(new ImageIcon(scaledImage));
    }
}
