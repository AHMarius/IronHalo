package PaooGame.SaveSystem;

import java.util.LinkedHashMap;
import java.util.Map;

public class SaveData {
    private int lastFinishedLevel;
    private Map<String, Map<String, Object>> data = new LinkedHashMap<>();

    public int getLastFinishedLevel() {
        return lastFinishedLevel;
    }

    public void setLastFinishedLevel(int lastFinishedLevel) {
        this.lastFinishedLevel = lastFinishedLevel;
    }

    public Map<String, Map<String, Object>> getData() {
        return data;
    }

    public void setData(Map<String, Map<String, Object>> data) {
        this.data = data;
    }

    public void store(String type, String info, Object amount) {
        data.computeIfAbsent(type, k -> new LinkedHashMap<>()).put(info, amount);
    }

    public Object load(String type, String info) {
        Map<String, Object> section = data.get(type);
        if (section == null) return null;
        return section.get(info);
    }
}