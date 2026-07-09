package PaooGame.AI.IntegrationLayer;

import PaooGame.AI.PerceptionSystem;
import PaooGame.Entities.Entity;
import PaooGame.Entities.Player;
import PaooGame.Math.Vector2;

public class AIContextFactory {

    private final PerceptionSystem perceptionSystem;
    private final Player player;

    private Vector2 lastKnownPlayerPosition = null;

    public AIContextFactory(PerceptionSystem perceptionSystem, Player player) {
        this.perceptionSystem = perceptionSystem;
        this.player = player;
    }

    public AIContext build(Entity self) {

        if (self == null || player == null
                || self.getTransform() == null
                || player.getTransform() == null) {

            return new AIContext(
                    self, player, 0f, false, 0f,
                    perceptionSystem.getNearbyAllies(self),
                    perceptionSystem.getNearbyCover(self),
                    null
            );
        }

        boolean visible = perceptionSystem.seePlayer(self, player);

        if (visible) {
            lastKnownPlayerPosition = player.getTransform().position.copy();
        }

        float dx = self.getTransform().position.x - player.getTransform().position.x;
        float dy = self.getTransform().position.y - player.getTransform().position.y;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);

        float healthPct = (self.getMaxHealth() <= 0)
                ? 0f
                : (float) self.getHealth() / self.getMaxHealth();

        return new AIContext(
                self, player,
                healthPct,
                visible,
                distance,
                perceptionSystem.getNearbyAllies(self),
                perceptionSystem.getNearbyCover(self),
                lastKnownPlayerPosition
        );
    }
}