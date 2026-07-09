package PaooGame.Exceptions.Resource;

public class TextureLoadException extends ResourceException
{
    private final String path;

    public TextureLoadException(String path)
    {
        super("Could not load texture: " +path);
        this.path=path;
    }

    public  String getPath()
    {
        return path;
    }
}
