package PaooGame.AI.IntegrationLayer;

import PaooGame.Factory.EntityType;

public class BehaviorProfile {

    public EntityType type;

    public float detectionRadius;
    public float attackRange;
    public float fleeHealthPct;
    public float speed;
    public float aggression;
    public float supportRadius;
    public float kamikazeChance;

    public BehaviorProfile() {
    }

    public EntityType getType() { return type; }
    public float getDetectionRadius() { return detectionRadius; }
    public float getAttackRange() { return attackRange; }
    public float getFleeHealthPct() { return fleeHealthPct; }
    public float getSpeed() { return speed; }
    public float getAggression() { return aggression; }
    public float getSupportRadius() { return supportRadius; }
    public float getKamikazeChance() { return kamikazeChance; }
}