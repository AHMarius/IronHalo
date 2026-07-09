package PaooGame.Entities;

import PaooGame.Graphics.SpriteRenderer;
import PaooGame.Physics.Time;
import PaooGame.Physics.Transform;
import java.awt.*;

public class FractureDreadnoughtBoss extends Boss
{
    private float                   shieldTimer=5.0f;
    private float                   shieldActiveTimer=0.0f;
    private final SpriteRenderer    shieldRenderer=new SpriteRenderer();


    public FractureDreadnoughtBoss(Transform transform)
    {
        super("Fracture Dreadnought",BossId.FRACTURE_DREADNOUGHT,BossType.HYBRID,transform,900,35,900,5,"fracture_dreadnought");
        shieldRenderer.setSprite("fracture_dreadnought_shield");
    }

    @Override
    public void update()
    {
        super.update();
        if(dead||!active)
            return;
        float dt=Time.getDeltaTime();
        if(shieldActiveTimer>0.0f)shieldActiveTimer-=dt;
        else
        {
            shieldTimer-=dt;
            if(shieldTimer<=0.0f)
            {
                shieldActiveTimer=2.0f;
                shieldTimer=7.0f;
            }
        }
    }

    @Override
    public void applyDamage(int damage)
    {
        if(isShieldActive())
            damage=Math.max(1,Math.round(damage*0.4f));
        super.applyDamage(damage);
    }

    @Override
    public void render(Graphics g)
    {
        super.render(g);
        if(g==null||transform==null||dead||!active)
            return;
        if(isShieldActive()&&shieldRenderer!=null&&shieldRenderer.getDefinition()!=null)
        {
            shieldRenderer.setState(true,false,false);
            shieldRenderer.render(g,transform);
        }
    }

    public boolean isShieldActive()
    {
        return shieldActiveTimer>0.0f&&!dead;
    }
}
