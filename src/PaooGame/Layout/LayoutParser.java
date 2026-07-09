package PaooGame.Layout;

import org.json.JSONArray;
import org.json.JSONObject;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * @class LayoutParser
 * @brief Utility class used to parse UI layout information from JSON.
 *
 * The parser creates LayoutData objects for each component described in
 * the layout file and stores them in a map using the component id as key.
 */
public class LayoutParser
{
    /**
     * @brief Parses layout data from a JSON string.
     * @param content JSON content containing the component layout description.
     * @return A map between component ids and their layout data.
     */
    public static Map<String,LayoutData> parseLayout(String content)
    {
        Map<String,LayoutData> layoutMap=new HashMap<>();
        if(content==null||content.isEmpty())
            return layoutMap;
        JSONObject root=new JSONObject(content);
        JSONArray components=root.getJSONArray("components");
        for(int i=0;i<components.length();i++)
        {
            JSONObject item=components.getJSONObject(i);
            LayoutData data=new LayoutData(item.getString("componentId"),item.getInt("x"),item.getInt("y"),item.getInt("width"),item.getInt("height"));
            layoutMap.put(data.componentId,data);
        }
        return layoutMap;
    }

    /**
     * @brief Loads and parses layout data from a file.
     * @param path Path to the JSON layout file.
     * @return A map between component ids and their layout data.
     */
    public static Map<String,LayoutData> loadFromFile(String path)
    {
        try
        {
            return parseLayout(new String(Files.readAllBytes(Paths.get(path))));
        }
        catch(Exception e)
        {
            e.printStackTrace();
            return new HashMap<>();
        }
    }
}