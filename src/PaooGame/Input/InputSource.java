package PaooGame.Input;

import java.util.List;

/**
 * @interface InputSource
 * @brief Defines an input source that will generate commands.
 *
 * The input source transforms device events,like from a mouse or keyboard, into a list of Command objects.
 */
public interface InputSource
{
    /**
     * @brief Collects the inputs and transforms them into commands.
     * @return The list of commands
     */
    List<Command> pollInputs();
}
