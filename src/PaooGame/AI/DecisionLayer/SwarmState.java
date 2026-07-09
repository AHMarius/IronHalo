package PaooGame.AI.DecisionLayer;

import PaooGame.AI.IntegrationLayer.AIContext;
import PaooGame.AI.MovementLayer.AIBehavior;
import PaooGame.AI.MovementLayer.MovementModule;

public class SwarmState implements EnemyState {

    private final MovementModule movementModule;
    private final AIBehavior swarmBehavior;

    public SwarmState(MovementModule movementModule,
                      AIBehavior swarmBehavior) {

        this.movementModule = movementModule;
        this.swarmBehavior = swarmBehavior;
    }

    @Override
    public void enter() {

        movementModule.setBehavior(swarmBehavior);
    }

    @Override
    public void update(AIContext ctx) {

        movementModule.update(ctx);
    }

    @Override
    public void exit(AIContext ctx) {
    }
}