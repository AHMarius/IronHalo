package PaooGame.Exceptions.Manager;

public class InvalidEntityTagException extends EntityManagerException
{
    public InvalidEntityTagException(String msg)
    {
        super(msg);
    }
}