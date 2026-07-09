package PaooGame.Graphics;

import PaooGame.Animations.AnimationClip;

import java.awt.image.BufferedImage;

public class SpriteDefinition {

    public BufferedImage staticFrame;

    public AnimationClip moveAnimation;
    public AnimationClip shootAnimation;
    public AnimationClip deathAnimation;
    public boolean shootReplace = true;

    public int moveOffsetX = 0;
    public int moveOffsetY = 0;

    public int shootOffsetX = 0;
    public int shootOffsetY = 0;

    public boolean visible = true;
    public int layer = 0;
    public boolean flipX = false;
    public boolean flipY = false;

    public int offsetX = 0;
    public int offsetY = 0;
}
