package PaooGame.AI.IntegrationLayer;

import PaooGame.AI.DecisionLayer.*;
import PaooGame.AI.MovementLayer.MovementModule;
import PaooGame.AI.MovementLayer.AIBehavior;
import PaooGame.Factory.EntityType;

public class EnemyBrain {

    private final EnemyStateMachine stateMachine;
    private final MovementModule movementModule;
    private final Runnable shootAction;

    private final AcquireTargetState acquireTargetState;
    private final ChaseState chaseState;
    private final AttackState attackState;
    private final HideState hideState;
    private final RegroupState regroupState;
    private final SwarmState swarmState;
    private final SupportState supportState;
    private final KamikazeState kamikazeState;

    public EnemyBrain(EnemyStateMachine stateMachine,
                      MovementModule movementModule,
                      AIBehavior seek,
                      AIBehavior hide,
                      AIBehavior swarm,
                      AIBehavior support,
                      AIBehavior kamikaze,
                      Runnable shootAction) {

        this.stateMachine = stateMachine;
        this.movementModule = movementModule;
        this.shootAction = shootAction;

        this.acquireTargetState = new AcquireTargetState(movementModule, seek);
        this.chaseState = new ChaseState(movementModule, seek);
        this.attackState = new AttackState(movementModule, shootAction);

        this.hideState = new HideState(movementModule, hide);
        this.regroupState = new RegroupState(movementModule, support);
        this.swarmState = new SwarmState(movementModule, swarm);
        this.supportState = new SupportState(movementModule, support);
        this.kamikazeState = new KamikazeState(movementModule, kamikaze);
    }

    public void update(AIContext ctx) {
        decide(ctx);
        stateMachine.update(ctx);
    }

    private void decide(AIContext ctx) {
        if (!ctx.isPlayerVisible()) {
            stateMachine.changeState(acquireTargetState, ctx);
            return;
        }

        if (ctx.getHealthPct() <= ctx.getSelf().getBehaviorProfile().getFleeHealthPct()) {
            if (!ctx.getNearbyAllies().isEmpty()) {
                stateMachine.changeState(regroupState, ctx);
            } else {
                stateMachine.changeState(hideState, ctx);
            }
            return;
        }

        if (ctx.getSelf().getBehaviorProfile().getType() == EntityType.SCOUT) {
            stateMachine.changeState(kamikazeState, ctx);
            return;
        }

        if (ctx.getDistanceToPlayer() <= ctx.getSelf().getBehaviorProfile().getAttackRange()) {
            if (ctx.getNearbyAllies().size() >= 3) {
                stateMachine.changeState(swarmState, ctx);
            } else {
                stateMachine.changeState(attackState, ctx);
            }
            return;
        }

        if (!ctx.getNearbyAllies().isEmpty()) {
            stateMachine.changeState(supportState, ctx);
        } else {
            stateMachine.changeState(chaseState, ctx);
        }
    }

    public EnemyStateMachine getStateMachine() {
        return stateMachine;
    }

    public MovementModule getMovementModule() {
        return movementModule;
    }
}