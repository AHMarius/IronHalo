package PaooGame.Exceptions.Resource;

import PaooGame.Exceptions.GameException;

public class ResourceException extends GameException
{
    public ResourceException(String msg)
    {
        super(msg);
    }

    public ResourceException(String msg,Throwable cause)
    {
        super(msg,cause);
    }
}
