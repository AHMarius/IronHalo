package PaooGame.AI.DecisionLayer;

import PaooGame.AI.IntegrationLayer.AIContext;

public class EnemyStateMachine {

    private EnemyState current;
    private EnemyState previous;

    public void update(AIContext context) {

        if (current != null) {
            current.update(context);
        }
    }

    public void changeState(EnemyState next, AIContext context) {

        if (next == null || next == current) return;

        if (current != null) {
            current.exit(context);
        }

        previous = current;
        current = next;

        current.enter();
    }

    public EnemyState getCurrentState() {
        return current;
    }

    public EnemyState getPreviousState() {
        return previous;
    }
}