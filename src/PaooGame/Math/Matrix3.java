package PaooGame.Math;

public class Matrix3 {
    public float[] m;

    public Matrix3() {
        m = new float[9];
        setIdentity();
    }
    public Matrix3(float[] m) {
        this.m = m;
    }
    public Matrix3(float m00, float m01, float m02,
                  float m10, float m11, float m12,
                  float m20, float m21, float m22) {
        m = new float[9];

        m[0] = m00; m[1] = m01; m[2] = m02;
        m[3] = m10; m[4] = m11; m[5] = m12;
        m[6] = m20; m[7] = m21; m[8] = m22;
    }
    public void setIdentity() {
        m[0] = 1; m[1] = 0; m[2] = 0;
        m[3] = 0; m[4] = 1; m[5] = 0;
        m[6] = 0; m[7] = 0; m[8] = 1;
    }
    public Matrix3 multiply(Matrix3 other) {
        Matrix3 result = new Matrix3();
        result.m[0] = this.m[0]*other.m[0] + this.m[1]*other.m[3] + this.m[2]*other.m[6];
        result.m[1] = this.m[0]*other.m[1] + this.m[1]*other.m[4] + this.m[2]*other.m[7];
        result.m[2] = this.m[0]*other.m[2] + this.m[1]*other.m[5] + this.m[2]*other.m[8];

        result.m[3] = this.m[3]*other.m[0] + this.m[4]*other.m[3] + this.m[5]*other.m[6];
        result.m[4] = this.m[3]*other.m[1] + this.m[4]*other.m[4] + this.m[5]*other.m[7];
        result.m[5] = this.m[3]*other.m[2] + this.m[4]*other.m[5] + this.m[5]*other.m[8];

        result.m[6] = this.m[6]*other.m[0] + this.m[7]*other.m[3] + this.m[8]*other.m[6];
        result.m[7] = this.m[6]*other.m[1] + this.m[7]*other.m[4] + this.m[8]*other.m[7];
        result.m[8] = this.m[6]*other.m[2] + this.m[7]*other.m[5] + this.m[8]*other.m[8];
        return result;
    }
    public Vector2 transform(Vector2 v) {
        float x = m[0]*v.x + m[1]*v.y + m[2];
        float y = m[3]*v.x + m[4]*v.y + m[5];
        return new Vector2(x, y);
    }
}
