package PaooGame.AI.DecisionLayer;

import PaooGame.AI.IntegrationLayer.AIContext;

public interface EnemyState {
    void enter();
    void update(AIContext ctx);
    void exit(AIContext ctx);
}