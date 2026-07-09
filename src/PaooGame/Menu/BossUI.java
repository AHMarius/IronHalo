package PaooGame.Menu;

import PaooGame.Entities.Boss;
import PaooGame.Exceptions.Menu.MenuComponentException;
import java.awt.*;

public class BossUI extends InGameUI
{
    private Boss            bossRef;
    private final StatusBar bossHealthBar;

    public BossUI(Boss bossRef)
    {
        this.bossRef=bossRef;
        bossHealthBar=new StatusBar("BOSS",0,0,600,24);
        bossHealthBar.setBackgroundColor(new Color(18,18,24,225));
    }

    @Override
    public void update()
    {
    }

    public void setBossRef(Boss bossRef)
    {
        this.bossRef=bossRef;
    }

    @Override
    public void render(Graphics graphics,int screenWidth,int screenHeight)
    {
        if(graphics==null)
            throw new MenuComponentException("BossUI cannot render without Graphics.");
        if(bossRef==null||bossRef.getKilled())
            return;
        if(screenWidth<=0||screenHeight<=0)
            throw new MenuComponentException("BossUI received invalid screen dimensions.");
        int barWidth=600;
        int barHeight=24;
        int barX=screenWidth/2-barWidth/2;
        int barY=26;
        String bossName=bossRef.getName()==null ? "BOSS" : bossRef.getName().toUpperCase();
        bossHealthBar.setLabel(bossName);
        bossHealthBar.setBounds(barX,barY+22,barWidth,barHeight);
        Graphics2D g2d=(Graphics2D)graphics.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setFont(new Font("Arial",Font.BOLD,18));
        g2d.setColor(Color.WHITE);
        FontMetrics metrics=g2d.getFontMetrics();
        int titleX=screenWidth/2-metrics.stringWidth(bossName)/2;
        g2d.drawString(bossName,titleX,barY+15);
        g2d.dispose();
        bossHealthBar.render(graphics,bossRef.getHealth(),bossRef.getMaxHealth(),new Color(180,45,210));
    }
}