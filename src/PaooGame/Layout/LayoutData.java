package PaooGame.Layout;

/**
 * @class LayoutData
 * @brief Stores position and size information for a UI component.
 *
 * Objects of this class are usually created by LayoutParser after reading
 * a layout description from JSON.
 */
public class LayoutData
{
    public String componentId;
    public int    x;
    public int    y;
    public int    width;
    public int    height;

    /**
     * @brief Constructs a layout data object.
     * @param componentId Identifier of the component.
     * @param x X coordinate.
     * @param y Y coordinate.
     * @param width Component width.
     * @param height Component height.
     */
    public LayoutData(String componentId,int x,int y,int width,int height)
    {
        this.componentId=componentId;
        this.x=x;
        this.y=y;
        this.width=width;
        this.height=    height;
    }
}
