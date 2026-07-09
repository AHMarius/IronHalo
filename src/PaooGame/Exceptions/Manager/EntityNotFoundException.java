package PaooGame.Exceptions.Manager;

public class EntityNotFoundException extends EntityManagerException
{
    public EntityNotFoundException(String msg)
    {
        super(msg);
    }
}