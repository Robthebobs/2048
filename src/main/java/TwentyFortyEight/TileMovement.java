package TwentyFortyEight;

// Class to track tile movements for animation
public class TileMovement {
    int fromX;
    int fromY;
    int toX;
    int toY;
    int value;
    int newValue;

    public TileMovement(int fromX, int fromY, int toX, int toY, int value, int newValue) {
        this.fromX = fromX;
        this.fromY = fromY;
        this.toX = toX;
        this.toY = toY;
        this.value = value;
        this.newValue = newValue;
    }
}