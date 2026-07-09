package PaooGame.Menu;

import PaooGame.Exceptions.Menu.MenuComponentException;
import PaooGame.Exceptions.Menu.MenuInitializationException;
import java.awt.*;

public class StatusBar
{
    private int    x;
    private int    y;
    private int    width;
    private int    height;
    private String label;
    private Color  backgroundColor=new Color(18,18,24,210);
    private Color  borderColor=Color.WHITE;
    private Color  textColor=Color.WHITE;

    public StatusBar(String label,int x,int y,int width,int height)
    {
        if(label==null||label.trim().isEmpty())
            throw new MenuInitializationException("StatusBar label cannot be empty.");
        this.label=label;
        setBounds(x,y,width,height);
    }

    public void setBounds(int x,int y,int width,int height)
    {
        if(width<=0||height<=0)
            throw new MenuInitializationException("StatusBar dimensions must be positive.");
        this.x=x;
        this.y=y;
        this.width=width;
        this.height=height;
    }

    public void setLabel(String label)
    {
        if (label==null||label.trim().isEmpty())
            throw new MenuInitializationException("StatusBar label cannot be empty.");
        this.label=label;
    }

    public void setBackgroundColor(Color backgroundColor)
    {
        if(backgroundColor!=null)
            this.backgroundColor=backgroundColor;
    }

    public void render(Graphics graphics,int currentValue,int maxValue,Color fillColor)
    {
        if(graphics==null)
            throw new MenuComponentException("StatusBar cannot render without Graphics.");
        if(maxValue<=0)
            throw new MenuComponentException("StatusBar max value must be positive for " + label + ".");
        if(fillColor==null)
            throw new MenuComponentException("StatusBar fill color cannot be null for " + label + ".");
        int safeCurrent=Math.min(currentValue,maxValue);
        float percent=(float)safeCurrent/(float)maxValue;
        int fillWidth=Math.round(width*percent);
        int arc=Math.max(8,height/2);
        Graphics2D g2d=(Graphics2D)graphics.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(backgroundColor);
        g2d.fillRoundRect(x,y,width,height,arc,arc);
        if(fillWidth>0)
        {
            g2d.setColor(fillColor);
            g2d.fillRoundRect(x,y,fillWidth,height,arc,arc);
        }
        g2d.setColor(borderColor);
        g2d.drawRoundRect(x,y,width,height,arc,arc);
        g2d.setColor(textColor);
        g2d.setFont(new Font("Arial",Font.BOLD,13));
        String text=label+" "+safeCurrent+" / "+maxValue;
        FontMetrics metrics=g2d.getFontMetrics();
        int textY=y+((height-metrics.getHeight())/2)+metrics.getAscent();
        g2d.drawString(text,x+10,textY);
        g2d.dispose();
    }
}
