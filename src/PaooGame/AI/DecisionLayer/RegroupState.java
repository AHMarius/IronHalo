package PaooGame.AI.DecisionLayer;

import PaooGame.AI.IntegrationLayer.AIContext;
import PaooGame.AI.MovementLayer.AIBehavior;
import PaooGame.AI.MovementLayer.MovementModule;

public class RegroupState implements EnemyState {

    private final MovementModule movementModule;
    private final AIBehavior supportBehavior;

    public RegroupState(MovementModule movementModule,
                        AIBehavior supportBehavior) {

        this.movementModule = movementModule;
        this.supportBehavior = supportBehavior;
    }

    @Override
    public void enter() {

        movementModule.setBehavior(supportBehavior);
    }

    @Override
    public void update(AIContext ctx) {

        movementModule.update(ctx);
    }

    @Override
    public void exit(AIContext ctx) {
    }
}