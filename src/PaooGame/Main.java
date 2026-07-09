package PaooGame;

import PaooGame.GameWindow.GameWindow;

public class Main
{
    public static void main(String[] args)
       {
        Game.getInstance().init("IronHalo",1280,720);
        Game.getInstance().StartGame();
    }
}
