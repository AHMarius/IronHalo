package PaooGame.Exceptions.Animation;

import PaooGame.Exceptions.GameException;

public class AnimationException extends GameException
{
    public AnimationException(String msg)
    {
        super(msg);
    }

    public AnimationException(String msg,Throwable cause)
    {
        super(msg,cause);
    }
}
