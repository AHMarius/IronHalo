package PaooGame.Exceptions.Manager;

public class EntityAlreadyExistsException extends EntityManagerException
{
    public EntityAlreadyExistsException(String msg)
    {
        super(msg);
    }
}