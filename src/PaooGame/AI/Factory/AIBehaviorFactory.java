package PaooGame.AI.Factory;

import PaooGame.AI.IntegrationLayer.BehaviorProfile;
import PaooGame.AI.MovementLayer.AIBehavior;
import PaooGame.AI.Util.SimpleProximity;
import com.badlogic.gdx.ai.steer.Proximity;
import com.badlogic.gdx.ai.steer.Steerable;
import com.badlogic.gdx.ai.steer.behaviors.*;
import com.badlogic.gdx.math.Vector2;

import java.util.List;

public class AIBehaviorFactory {

    public static AIBehavior seek(Steerable<Vector2> owner,
                                  Steerable<Vector2> target,
                                  BehaviorProfile profile) {
        return new AIBehavior(new Seek<>(owner, target));
    }

    public static AIBehavior flee(Steerable<Vector2> owner,
                                  Steerable<Vector2> target,
                                  BehaviorProfile profile) {
        return new AIBehavior(new Flee<>(owner, target));
    }

    public static AIBehavior swarm(Steerable<Vector2> owner,
                                   List<Steerable<Vector2>> neighbors,
                                   BehaviorProfile profile) {

        float radius = profile != null ? profile.detectionRadius : 150f;
        float aggression = profile != null ? profile.aggression : 0.5f;

        Proximity<Vector2> proximity = new SimpleProximity(owner, neighbors, radius);

        BlendedSteering<Vector2> blended = new BlendedSteering<>(owner);

        blended.add(new Separation<>(owner, proximity), 0.5f + aggression * 0.2f);
        blended.add(new Cohesion<>(owner, proximity), 0.3f);
        blended.add(new Alignment<>(owner, proximity), 0.2f);

        return new AIBehavior(blended);
    }

    public static AIBehavior support(Steerable<Vector2> owner,
                                     Steerable<Vector2> ally,
                                     List<Steerable<Vector2>> group,
                                     BehaviorProfile profile) {

        float radius = profile != null ? profile.supportRadius : 150f;
        float aggression = profile != null ? profile.aggression : 0.5f;

        Proximity<Vector2> proximity = new SimpleProximity(owner, group, radius);

        BlendedSteering<Vector2> blended = new BlendedSteering<>(owner);

        blended.add(new Arrive<>(owner, ally), 0.5f);
        blended.add(new Pursue<>(owner, ally), 0.3f + aggression * 0.2f);
        blended.add(new Cohesion<>(owner, proximity), 0.2f);

        return new AIBehavior(blended);
    }

    public static AIBehavior kamikaze(Steerable<Vector2> owner,
                                      Steerable<Vector2> target,
                                      BehaviorProfile profile) {

        float aggression = profile != null ? profile.aggression : 0.5f;

        BlendedSteering<Vector2> blended = new BlendedSteering<>(owner);

        blended.add(new Seek<>(owner, target), 0.8f + aggression * 0.1f);
        blended.add(new Arrive<>(owner, target), 0.2f);

        return new AIBehavior(blended);
    }
}