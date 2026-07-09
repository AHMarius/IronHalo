package PaooGame.Menu;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public abstract class InGameUI
{
    protected final List<Button>        buttonList;
    protected final List<TextComponent> textList;

    public InGameUI()
    {
        buttonList=new ArrayList<>();
        textList=new ArrayList<>();
    }

    public abstract void update();

    public void render(Graphics graphics)
    {
        if(graphics==null)
            return;
        for(TextComponent text: textList)
            if(text.isActive())
            {
                graphics.setColor(text.getForeground());
                graphics.setFont(text.getFont());
                graphics.drawString(text.getText(),text.getX(),text.getY());
            }
    }

    public void render(Graphics graphics, int screenWidth, int screenHeight)
    {
        render(graphics);
    }
}