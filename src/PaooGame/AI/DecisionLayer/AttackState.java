package PaooGame.AI.DecisionLayer;

import PaooGame.AI.IntegrationLayer.AIContext;
import PaooGame.AI.MovementLayer.MovementModule;
public class AttackState implements EnemyState {

    private final MovementModule movementModule;
    private final Runnable shootAction;

    public AttackState(MovementModule movementModule, Runnable shootAction) {
        this.movementModule = movementModule;
        this.shootAction = shootAction;
    }

    @Override
    public void enter() {}

    @Override
    public void update(AIContext ctx) {

        movementModule.update(ctx);

        var self = ctx.getSelf();

        boolean canAttack =
                ctx.isPlayerVisible() &&
                        ctx.getDistanceToPlayer() <= self.getBehaviorProfile().getAttackRange();

        self.setShooting(canAttack);

        if (canAttack) {
            shootAction.run();
        }
    }

    @Override
    public void exit(AIContext ctx) {
        ctx.getSelf().setShooting(false);
    }
}