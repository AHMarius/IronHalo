package PaooGame.AI.DecisionLayer;

import PaooGame.AI.IntegrationLayer.AIContext;
import PaooGame.AI.MovementLayer.AIBehavior;
import PaooGame.AI.MovementLayer.MovementModule;

public class HideState implements EnemyState {

    private final MovementModule movementModule;
    private final AIBehavior hideBehavior;

    public HideState(MovementModule movementModule,
                     AIBehavior hideBehavior) {

        this.movementModule = movementModule;
        this.hideBehavior = hideBehavior;
    }

    @Override
    public void enter() {

        movementModule.setBehavior(hideBehavior);
    }

    @Override
    public void update(AIContext ctx) {

        movementModule.update(ctx);
    }

    @Override
    public void exit(AIContext ctx) {
    }
}