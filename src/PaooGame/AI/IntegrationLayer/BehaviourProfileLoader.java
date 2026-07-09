package PaooGame.AI.IntegrationLayer;

import org.json.JSONObject;

import java.nio.file.Files;
import java.nio.file.Paths;

public class BehaviourProfileLoader {

    public BehaviorProfile load(String path) {

        try {
            String content = new String(Files.readAllBytes(Paths.get(path)));

            JSONObject obj = new JSONObject(content);

            BehaviorProfile profile = new BehaviorProfile();

            profile.type = Enum.valueOf(PaooGame.Factory.EntityType.class, obj.getString("type"));

            profile.detectionRadius = (float) obj.getDouble("detectionRadius");
            profile.attackRange = (float) obj.getDouble("attackRange");
            profile.fleeHealthPct = (float) obj.getDouble("fleeHealthPct");
            profile.speed = (float) obj.getDouble("speed");
            profile.aggression = (float) obj.getDouble("aggression");
            profile.supportRadius = (float) obj.getDouble("supportRadius");
            profile.kamikazeChance = (float) obj.getDouble("kamikazeChance");

            return profile;

        } catch (Exception e) {
            throw new RuntimeException("Failed to load BehaviourProfile: " + path, e);
        }
    }
}