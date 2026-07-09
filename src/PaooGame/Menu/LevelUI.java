package PaooGame.Menu;

import PaooGame.Exceptions.Menu.MenuComponentException;
import PaooGame.Exceptions.Menu.MenuInitializationException;
import PaooGame.Progress.GameProgress;
import PaooGame.Entities.Player;
import PaooGame.Shop.CreditHolder;
import PaooGame.Shop.ResourceHolder;
import java.awt.*;

public class LevelUI extends InGameUI
{
    private final Player         playerRef;
    private final ResourceHolder resourceHolder;
    private final CreditHolder   creditHolder;
    private final GameProgress   gameProgress;
    private final StatusBar      healthBar;
    private final StatusBar      fuelBar;
    private String               objectiveText;

    public LevelUI(Player playerRef,ResourceHolder resourceHolder,CreditHolder creditHolder,GameProgress gameProgress)
    {
        if(playerRef==null)
            throw new MenuInitializationException("LevelUI needs a player reference.");
        if(resourceHolder==null)
            throw new MenuInitializationException("LevelUI needs a resource holder.");
        if(creditHolder==null)
            throw new MenuInitializationException("LevelUI needs a credit holder.");
        this.playerRef=playerRef;
        this.resourceHolder=resourceHolder;
        this.creditHolder=creditHolder;
        this.gameProgress=gameProgress;
        this.objectiveText="Objective: Explore the sector";
        healthBar=new StatusBar("HP",25,25,260,22);
        fuelBar = new StatusBar("FUEL",25,55,260,22);
    }

    public LevelUI(Player playerRef,ResourceHolder resourceHolder,CreditHolder creditHolder)
    {
        this(playerRef,resourceHolder,creditHolder,null);
    }

    private TextComponent createText(int x,int y)
    {
        TextComponent text=new TextComponent("");
        text.initComponent();
        text.setFont(new Font("Arial",Font.BOLD,16));
        text.setPosition(new Point(x,y));
        text.setSize(new Dimension(260,25));
        return text;
    }

    @Override
    public void update()
    {
    }

    public void setObjectiveText(String objectiveText)
    {
        this.objectiveText=(objectiveText==null||objectiveText.trim().isEmpty()) ? "Objective: Explore the sector" : objectiveText;
    }

    @Override
    public void render(Graphics graphics,int screenWidth,int screenHeight)
    {
        if(graphics==null)
            throw new MenuComponentException("LevelUI cannot render without Graphics.");
        if(screenWidth<=0||screenHeight<=0)
            throw new MenuComponentException("LevelUI received invalid screen dimensions.");
        drawPlayerBars(graphics);
        drawEconomyPanel(graphics,screenWidth);
        drawObjectivePanel(graphics, screenWidth, screenHeight);
    }

    private void drawPlayerBars(Graphics graphics)
    {
        healthBar.render(graphics,playerRef.getHealth(),playerRef.getMaxHealth(),new Color(210,45,60));
        fuelBar.render(graphics,playerRef.getFuel(),playerRef.getMaxFuel(),new Color(45,190,230));
    }

    private void drawEconomyPanel(Graphics graphics, int screenWidth)
    {
        int panelWidth=150;
        int panelHeight=gameProgress==null ? 76: 100;
        int panelX=screenWidth-panelWidth-25;
        int panelY=25;
        Graphics2D g2d=(Graphics2D)graphics.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(new Color(18,18,24,210));
        g2d.fillRoundRect(panelX,panelY,panelWidth,panelHeight,14,14);
        g2d.setColor(Color.WHITE);
        g2d.drawRoundRect(panelX,panelY,panelWidth,panelHeight,14,14);
        g2d.setFont(new Font("Arial",Font.BOLD,16));
        g2d.drawString("Credits: "+creditHolder.getCredits(),panelX+18,panelY+30);
        g2d.drawString("Resources: "+resourceHolder.getResources(),panelX+18,panelY+56);
        if (gameProgress != null)
        {
            g2d.setFont(new Font("Arial",Font.BOLD,13));
            g2d.drawString("Level earned: "+gameProgress.getCreditsEarnedInCurrentLevel(),panelX+18,panelY+82);
        }
        g2d.dispose();
    }

    private void drawObjectivePanel(Graphics graphics, int screenWidth, int screenHeight)
    {
        Graphics2D g2d=(Graphics2D)graphics.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        Font font=new Font("Arial",Font.BOLD,15);
        g2d.setFont(font);
        FontMetrics metrics=g2d.getFontMetrics();
        int marginLeft=25;
        int marginBottom=24;
        int paddingX=14;
        int paddingY=8;
        int maxPanelWidth=screenWidth-marginLeft*2;
        int maxTextWidth=maxPanelWidth-paddingX*2;
        String textToDraw=fitTextToWidth(g2d,objectiveText,maxTextWidth);
        int textWidth=metrics.stringWidth(textToDraw);
        int panelWidth=textWidth+paddingX*2;
        int panelHeight=metrics.getHeight()+paddingY*2;
        int panelX=marginLeft;
        int panelY=screenHeight-panelHeight-marginBottom;
        if(panelY<25)
            panelY=25;
        g2d.setColor(new Color(18,18,24,205));
        g2d.fillRoundRect(panelX,panelY,panelWidth,panelHeight,14,14);
        g2d.setColor(new Color(255,255,255,220));
        g2d.drawRoundRect(panelX,panelY,panelWidth,panelHeight,14,14);
        g2d.setColor(Color.WHITE);
        int textX=panelX+paddingX;
        int textY=panelY+paddingY+metrics.getAscent();
        g2d.drawString(textToDraw,textX,textY);
        g2d.dispose();
    }

    private String fitTextToWidth(Graphics2D g2d,String text,int maxWidth)
    {
        if(text==null)
            return "";
        FontMetrics fm=g2d.getFontMetrics();
        if(fm.stringWidth(text)<=maxWidth)
            return text;
        String ellipsis="...";
        int allowedWidth=maxWidth-fm.stringWidth(ellipsis);
        StringBuilder builder=new StringBuilder();
        for(int i=0;i<text.length();i++)
        {
            String candidate=builder.toString()+text.charAt(i);
            if(fm.stringWidth(candidate)>allowedWidth)
                break;
            builder.append(text.charAt(i));
        }
        return builder+ellipsis;
    }
}