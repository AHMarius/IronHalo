package PaooGame.Exceptions.Resource;

public class ResourceNotFoundException extends ResourceException
{
    private final String path;

    public  ResourceNotFoundException(String path)
    {
        super("Resource: "+path+" not found!");
        this.path=path;
    }

    public String getPath()
    {
        return path;
    }
}
