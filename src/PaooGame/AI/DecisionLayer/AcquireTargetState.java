package PaooGame.AI.DecisionLayer;

import PaooGame.AI.IntegrationLayer.AIContext;
import PaooGame.AI.MovementLayer.AIBehavior;
import PaooGame.AI.MovementLayer.MovementModule;

public class AcquireTargetState implements EnemyState {

    private final MovementModule movementModule;
    private final AIBehavior seekBehavior;

    public AcquireTargetState(MovementModule movementModule,
                              AIBehavior seekBehavior) {
        this.movementModule = movementModule;
        this.seekBehavior = seekBehavior;
    }

    @Override
    public void enter() {
        movementModule.setBehavior(seekBehavior);
    }

    @Override
    public void update(AIContext ctx) {
        movementModule.update(ctx);
    }

    @Override
    public void exit(AIContext ctx) {
    }
}