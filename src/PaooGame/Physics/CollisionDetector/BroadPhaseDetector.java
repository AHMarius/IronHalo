package PaooGame.Physics.CollisionDetector;

import PaooGame.Entities.Asteroid;
import PaooGame.Entities.Player;
import PaooGame.Entities.SlowZoneBody;
import PaooGame.Entities.StaticBody;
import PaooGame.Math.Vector2;
import PaooGame.Physics.colliders.Collider;
import PaooGame.Physics.contacts.ContactPair;
import PaooGame.Physics.shapes.CircleShape;
import PaooGame.Physics.shapes.Shape;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BroadPhaseDetector
{
    private static final float CELL_SIZE=128.0f;
    List<ContactPair> findPairs(List<Collider> colliders)
    {
        Map<Long,List<Collider>> grid=new HashMap<>();
        Map<Collider,Bounds> boundsByCollider=new HashMap<>();
        for(Collider collider: colliders)
        {
            if(collider==null||!collider.isEnabled())
                continue;
            Bounds bounds=computeBounds(collider);
            if(bounds==null)
                continue;
            boundsByCollider.put(collider,bounds);
            int minCellX=worldToCell(bounds.minX);
            int maxCellX=worldToCell(bounds.maxX);
            int minCellY=worldToCell(bounds.minY);
            int maxCellY=worldToCell(bounds.maxY);
            for(int cy=minCellY;cy<=maxCellY;cy++)
                for(int cx=minCellX;cx<=maxCellX;cx++)
                {
                    long key=cellKey(cx,cy);
                    grid.computeIfAbsent(key,ignored->new ArrayList<>()).add(collider);
                }
        }
        Set<ContactPair> uniquePairs=new HashSet<>();
        for (List<Collider> bucket: grid.values())
        {
            int n=bucket.size();
            for(int i=0;i<n;i++)
            {
                Collider a=bucket.get(i);
                for (int j=i+1;j<n;j++)
                {
                    Collider b=bucket.get(j);
                    if(a==b)
                        continue;
                    if(!shouldConsiderPair(a,b))
                        continue;
                    Bounds aBounds=boundsByCollider.get(a);
                    Bounds bBounds=boundsByCollider.get(b);
                    if(aBounds==null||bBounds==null||!aBounds.overlaps(bBounds))
                        continue;
                    uniquePairs.add(new ContactPair(a,b));
                }
            }
        }
        return new ArrayList<>(uniquePairs);
    }

    private boolean shouldConsiderPair(Collider a,Collider b)
    {
        boolean aStatic   =a.getEntity() instanceof StaticBody;
        boolean bStatic   =b.getEntity() instanceof StaticBody;
        boolean aAsteroid =a.getEntity() instanceof Asteroid;
        boolean bAsteroid =b.getEntity() instanceof Asteroid;
        boolean aSlowZone =a.getEntity() instanceof SlowZoneBody;
        boolean bSlowZone =b.getEntity() instanceof SlowZoneBody;
        boolean aPlayer   =a.getEntity() instanceof Player;
        boolean bPlayer   =b.getEntity() instanceof Player;

        if(aStatic&&bStatic)return false;
        if(aStatic&&bAsteroid)return false;
        if(bStatic&&aAsteroid)return false;
        if(aSlowZone&&bSlowZone)return false;
        if(aSlowZone&&bStatic)return false;
        if(bSlowZone&&aStatic)return false;
        if(aSlowZone&&!bPlayer)return false;
        if(bSlowZone&&!aPlayer)return false;
        return true;
    }

    private Bounds computeBounds(Collider collider)
    {
        Shape shape=collider.getShape();
        if(shape instanceof CircleShape)
        {
            CircleShape circle=(CircleShape)shape;
            Vector2 pos=collider.getTransform().position;
            float radius=circle.getRadius();
            return new Bounds(pos.x-radius,pos.y-radius,pos.x+radius,pos.y+radius);
        }
        Vector2[] vertices=shape.getWorldVertices(collider.getTransform());
        if(vertices==null||vertices.length==0)
        {
            Vector2 pos=collider.getTransform().position;
            return new Bounds(pos.x,pos.y,pos.x,pos.y);
        }
        float minX=vertices[0].x;
        float maxX=vertices[0].x;
        float minY=vertices[0].y;
        float maxY=vertices[0].y;
        for(int i=1;i<vertices.length;i++)
        {
            Vector2 v=vertices[i];
            if(v.x<minX)minX=v.x;
            if(v.x>maxX)maxX=v.x;
            if(v.y<minY)minY=v.y;
            if(v.y>maxY)maxY=v.y;
        }
        return new Bounds(minX,minY,maxX,maxY);
    }

    private int worldToCell(float value)
    {
        return (int)Math.floor(value/CELL_SIZE);
    }

    private long cellKey(int x,int y)
    {
        return (((long)x)<<32)^(y&0xffffffffL);
    }

    private static class Bounds
    {
        final float minX;
        final float minY;
        final float maxX;
        final float maxY;

        Bounds(float minX,float minY,float maxX,float maxY)
        {
            this.minX=minX;
            this.minY=minY;
            this.maxX=maxX;
            this.maxY=maxY;
        }

        boolean overlaps(Bounds other)
        {
            return minX<=other.maxX&&maxX>=other.minX&&minY<=other.maxY&&maxY>=other.minY;
        }
    }
}