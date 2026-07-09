package PaooGame.Math;

public class Vector2 {
    public float x, y;

    public Vector2(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public Vector2 add(Vector2 v) {
        this.x += v.x;
        this.y += v.y;
        return this;
    }

    public Vector2 sub(Vector2 v) {
        this.x -= v.x;
        this.y -= v.y;
        return this;
    }

    public Vector2 scale(float s) {
        this.x *= s;
        this.y *= s;
        return this;
    }

    public float length() {
        return (float) Math.sqrt(x * x + y * y);
    }

    public Vector2 copy() {
        return new Vector2(x, y);
    }

    public Vector2 normalize() {
        float len = length();
        if (len == 0.0f) return new Vector2(0.0f, 0.0f);
        this.x /= len;
        this.y /= len;
        return this;
    }

    public float dot(Vector2 o) {
        return x * o.x + y * o.y;
    }
}
