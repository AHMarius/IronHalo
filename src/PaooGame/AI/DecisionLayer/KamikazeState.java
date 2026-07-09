package PaooGame.AI.DecisionLayer;
import PaooGame.Entities.TorpedoEnemy;

import PaooGame.AI.IntegrationLayer.AIContext;
import PaooGame.AI.MovementLayer.AIBehavior;
import PaooGame.AI.MovementLayer.MovementModule;

public class KamikazeState implements EnemyState {

    private final MovementModule movementModule;
    private final AIBehavior kamikazeBehavior;

    public KamikazeState(MovementModule movementModule,
                         AIBehavior kamikazeBehavior) {

        this.movementModule = movementModule;
        this.kamikazeBehavior = kamikazeBehavior;
    }

    @Override
    public void enter() {

        movementModule.setBehavior(kamikazeBehavior);
    }

    @Override
    public void update(AIContext ctx)
    {
        movementModule.update(ctx);
        var self = ctx.getSelf();
        if (self instanceof TorpedoEnemy)
        {
            TorpedoEnemy torpedo = (TorpedoEnemy) self;
            if (ctx.getDistanceToPlayer() <= torpedo.getExplosionTriggerDistance())
                torpedo.triggerKamikazeExplosion(ctx.getPlayer());
            return;
        }
    }

    @Override
    public void exit(AIContext ctx) {
    }
}