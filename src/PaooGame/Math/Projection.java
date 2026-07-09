package PaooGame.Math;

public class Projection {
    public float min;
    public float max;

    public Projection(float min, float max) {
        this.min = min;
        this.max = max;
    }

    public float getOverlap(Projection other) {
        return Math.min(this.max, other.max) - Math.max(this.min, other.min);
    }

    public boolean overlaps(Projection other) {
        return getOverlap(other) > 0;
    }
}
