package PaooGame.AI.IntegrationLayer;

import PaooGame.Entities.Entity;

public class AIComponent {

    private final Entity owner;
    private final EnemyBrain brain;
    private final AIContextFactory contextFactory;

    public AIComponent(Entity owner,
                       EnemyBrain brain,
                       AIContextFactory contextFactory) {

        this.owner = owner;
        this.brain = brain;
        this.contextFactory = contextFactory;
    }

    public void update() {

        AIContext context =
                contextFactory.build(owner);

        brain.update(context);
    }

    public Entity getOwner() {
        return owner;
    }

    public EnemyBrain getBrain() {
        return brain;
    }
}