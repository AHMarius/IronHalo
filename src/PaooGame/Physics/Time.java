package PaooGame.Physics;

public final class Time {
    private static long lastTime;
    private static float deltaTime;

    private static int targetFPS = 60;
    private static double frameTime;

    private Time() {}

    public static void init(int fps) {
        targetFPS = fps;
        frameTime = 1_000_000_000.0 / targetFPS;
        lastTime = System.nanoTime();
    }

    public static boolean shouldUpdate() {
        long currentTime = System.nanoTime();
        long elapsed = currentTime - lastTime;

        if (elapsed < frameTime) {
            return false;
        }

        deltaTime = (float)(elapsed / 1_000_000_000.0);
        lastTime = currentTime;
        return true;
    }

    public static float getDeltaTime() {
        return deltaTime;
    }
}