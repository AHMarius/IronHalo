package PaooGame.Exceptions.Factory;

public class MissingFactoryRegistrationException extends FactoryException
{
    public MissingFactoryRegistrationException(String msg)
    {
        super(msg);
    }
}