package PaooGame.Shop;

import PaooGame.Entities.Player;
import PaooGame.Math.Vector2;
import PaooGame.Physics.Time;

public class Docking
{
    private static final float  MIN_DISTANCE=0.001f;
    private Vector2             center;
    private final float         activationRadius;
    private final float         dockRadius;
    private final float         pullSpeed;
    private final float         undockDistance;
    private final float         exitResetMargin;
    private boolean             lockedUntilExit;

    public Docking(Vector2 center, float activationRadius, float dockRadius, float pullSpeed, float undockDistance)
    {
        this.center=center;
        this.activationRadius=activationRadius;
        this.dockRadius=dockRadius;
        this.pullSpeed=pullSpeed;
        this.undockDistance=undockDistance;
        this.exitResetMargin=8.0f;
        this.lockedUntilExit=false;
    }

    public void setCenter(Vector2 center)
    {
        if(center!=null)
            this.center=center;
    }

    public Vector2 getCenter()
    {
        return center;
    }

    public boolean canStartDocking(Player player)
    {
        return !lockedUntilExit&&isInsideActivationRadius(player);
    }

    public boolean isInsideActivationRadius(Player player)
    {
        return distanceToCenter(player)<=activationRadius;
    }

    public boolean isInsideDockRadius(Player player)
    {
        return distanceToCenter(player)<=dockRadius;
    }

    public void updateExitLock(Player player)
    {
        if(!lockedUntilExit)
            return;
        if(distanceToCenter(player)>activationRadius+exitResetMargin)
            lockedUntilExit=false;
    }

    public void pullPlayer(Player player)
    {
        if(!isPlayerValid(player)||center==null)
            return;
        Vector2 position=player.getTransform().position;
        Vector2 toCenter=center.copy().sub(position);
        float distance=toCenter.length();
        if(distance<=dockRadius)
        {
            snapPlayerToCenter(player);
            return;
        }
        float step=Math.max(1.0f,pullSpeed*Time.getDeltaTime());
        if(step>=distance-dockRadius)
        {
            snapPlayerToCenter(player);
            return;
        }
        position.add(toCenter.normalize().scale(step));
        stopPlayer(player);
    }

    public void snapPlayerToCenter(Player player)
    {
        if(!isPlayerValid(player)||center==null)
            return;
        player.getTransform().position=new Vector2(center.x,center.y);
        stopPlayer(player);
    }

    public void undockPlayer(Player player)
    {
        if(!isPlayerValid(player)||center==null)
            return;
        Vector2 position=player.getTransform().position;
        Vector2 direction=position.copy().sub(center);
        if(direction.length()<MIN_DISTANCE)
            direction=new Vector2(-1.0f,0.0f);
        Vector2 exitPosition=center.copy().add(direction.normalize().scale(activationRadius+undockDistance));
        player.getTransform().position=exitPosition;
        stopPlayer(player);
        lockedUntilExit=true;
    }

    private float distanceToCenter(Player player)
    {
        if(!isPlayerValid(player)||center==null)
            return Float.MAX_VALUE;
        return player.getTransform().position.copy().sub(center).length();
    }

    private boolean isPlayerValid(Player player)
    {
        return player!=null&&player.getTransform()!=null&&player.getTransform().position!=null;
    }

    private void stopPlayer(Player player)
    {
        if(player!=null&&player.getRigidBody()!=null)
            player.getRigidBody().setVelocity(new Vector2(0.0f,0.0f));
    }
}
