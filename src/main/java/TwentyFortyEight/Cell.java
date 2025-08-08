package TwentyFortyEight;

public class Cell {
    private int x;
    private int y;
    private int value;
    private boolean isNewTile;

    public Cell(int x, int y) {
        this.x = x;
        this.y = y;
        this.value = 0;
        this.isNewTile = false;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public boolean isNewTile() {
        return isNewTile;
    }

    public void setNewTile(boolean isNew) {
        this.isNewTile = isNew;
    }
}