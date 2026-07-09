package PaooGame.Physics;

import PaooGame.Math.Matrix3;
import PaooGame.Math.Vector2;

/**
 * @class Transform
 * @brief Represents the spatial transformation of an enntity in 2D space
*  Stores position, scale, and rotation, along with axis/rotation constraints.
 * Provides functionality to generate a transformation matrix used for rendering
 * or physics calculations.
 */
public class Transform {
    public Vector2 position;
    public Vector2 scale;
    public float rotation;

    public boolean freezeX;
    public boolean freezeY;
    public boolean freezeRotation;

    public Transform(Vector2 position, Vector2 scale, float rotation) {
        this.position = position;
        this.scale = scale;
        this.rotation = rotation;
    }

    public Transform() {
        this.position = new Vector2(0, 0);
        this.scale = new Vector2(1, 1);
        this.rotation = 0;
    }

    /**
     * @brief Computes the transformation matrix
     * @return  3x3 transformation matrix combining scale, rotation and translation
     */
    public Matrix3 getMatrix() {
        float cos = (float) Math.cos(rotation);
        float sin = (float) Math.sin(rotation);

        Matrix3 scaleMat = new Matrix3(
                scale.x, 0, 0,
                0, scale.y, 0,
                0, 0, 1
        );
        Matrix3 rotationMat = new Matrix3(
                cos, -cos, 0,
                sin, cos, 0,
                0, 0, 1
        );
        Matrix3 translationMat = new Matrix3(
                1, 0, position.x,
                0, 1, position.y,
                0, 0, 1
        );
        return translationMat.multiply(rotationMat).multiply(scaleMat);
    }

    public boolean isFreezeX() {
        return freezeX;
    }

    public boolean isFreezeY() {
        return freezeY;
    }

    public boolean isFreezeRotation() {
        return freezeRotation;
    }

    public void setFreezeX(boolean freezeX) {
        this.freezeX = freezeX;
    }

    public void setFreezeY(boolean freezeY) {
        this.freezeY = freezeY;
    }

    public void setFreezeRotation(boolean freezeRotation) {
        this.freezeRotation = freezeRotation;
    }
}
