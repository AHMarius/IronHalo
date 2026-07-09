package PaooGame.Menu;

import javax.swing.*;
import java.awt.*;

/**
 * @class ImageComponent
 * @brief UI Component used for displaying images.
 *
 * This class extends JLabel and provides support for rendering, loading
 * and positioning image-based elements in the user interface.
 */
public class ImageComponent extends JLabel implements UIComponent
{
    private String imagePath;
    private ImageIcon icon;
    private boolean active;

    public ImageComponent(String imagePath)
    {
        this.imagePath=imagePath;
        this.icon=null;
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
        if(loadImage(this.imagePath))setIcon(this.icon);
        else System.out.println("Image couldn't be loaded: "+this.imagePath);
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
        if(this.icon!=null)
        {
            Image scaledImage=this.icon.getImage().getScaledInstance(d.width,d.height,Image.SCALE_SMOOTH);
            setIcon(new ImageIcon(scaledImage));
        }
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

    /**
     * @brief Loads the image used by the component.
     * @param imagePath The path to the image resource
     * @return true if the image was loaded successfully, false otherwise.
     */
    public boolean loadImage(String imagePath)
    {
        if(imagePath==null||imagePath.isEmpty())
            return false;
        ImageIcon loadedIcon=new ImageIcon(imagePath);
        if(loadedIcon.getIconWidth()<=0||loadedIcon.getIconHeight()<=0)
            return false;
        this.imagePath=imagePath;
        this.icon=loadedIcon;
        return true;
    }

    public String getImagePath()
    {
        return this.imagePath;
    }
}
