// declaring the package
package TwentyFortyEight;

// importing the required modulus
import processing.core.PApplet;
import processing.core.PConstants;
import processing.event.KeyEvent;
import processing.event.MouseEvent;

import java.util.Random;
import java.util.ArrayList;

/*
The main class which is extended from PApplet, which is one of the main classes from processing
 */
public class App extends PApplet {
    // initialising set variables for grid size, dimensions, etc.
    private static int GRID_SIZE;
    private static final int CELL_SIZE = 100; // cell size in pixels
    private static int WIDTH;
    private static int HEIGHT;
    private static final int FPS = 120;
    private static final Random random = new Random();

    // animation properties
    private static final int ANIMATION_DURATION = 240; // animation duration in milliseconds
    private boolean isAnimating = false;
    private long animationStartTime;
    private long newTileAnimationStart = 0;

    // tile movement tracking using ArrayLists
    private ArrayList<TileMovement> tileMovements = new ArrayList<>();
    private Cell[][] boardBeforeMovement;

    // set up initial board and timer
    private Cell[][] board;
    private int startTime;

    // sets up the appropriate size for the board utilising arguments (i.e. gridSize)
    public App(int gridSize) {
        GRID_SIZE = gridSize;
        WIDTH = GRID_SIZE * CELL_SIZE;
        HEIGHT = GRID_SIZE * CELL_SIZE + CELL_SIZE; // extra row for the timer
        this.board = new Cell[GRID_SIZE][GRID_SIZE];
    }

    // Overriding the size of screen
    @Override
    public void settings() {
        size(WIDTH, HEIGHT);
    }

    // overriding the setup with FPS, timer, and setting 2 random tiles
    @Override
    public void setup() {
        frameRate(FPS);
        startTime = millis(); // start the timer
        initializeBoard();
        spawnRandomTile();
        spawnRandomTile();
    }

    // creating an object cell for each location on board
    private void initializeBoard() {
        for (int y = 0; y < GRID_SIZE; y++) {
            for (int x = 0; x < GRID_SIZE; x++) {
                board[y][x] = new Cell(x, y); // swapped to take account of user input
            }
        }
    }

    // constantly checks for any key inputs
    @Override
    public void keyPressed(KeyEvent event) {
        // Ignore keypresses during animation
        if (isAnimating) {
            return;
        }

        // Store the board state before movement
        boardBeforeMovement = copyBoard();
        boolean moved = false;

        switch (event.getKeyCode()) {
            case PConstants.UP:
                moved = moveUp();
                break;
            case PConstants.DOWN:
                moved = moveDown();
                break;
            case PConstants.LEFT:
                moved = moveLeft();
                break;
            case PConstants.RIGHT:
                moved = moveRight();
                break;

            case 'R':
                // only allows reset if game over
                if (isGameOver()) {
                    resetGame();
                }
                break;
        }

        // starts animation if movement
        if (moved) {
            startAnimation();
        } else if (isGameOver()) { // in case of game over
            showGameOver();
        }
    }

    // initialise the required values
    private void startAnimation() {
        isAnimating = true;
        animationStartTime = millis();
    }

    /*
    The functions starts off with checking for empty cells (by checking for 0 value or
    if they can be merged horizontally/vertically (by comparing values of cells), in case
    neither is possible, the game is decided to be complete, and returns True
     */
    private boolean isGameOver() {
        // Check for empty cells
        for (int y = 0; y < GRID_SIZE; y++) {
            for (int x = 0; x < GRID_SIZE; x++) {
                if (board[y][x].getValue() == 0) {
                    return false;
                }
            }
        }

        // Check for possible merges horizontally
        for (int y = 0; y < GRID_SIZE; y++) {
            for (int x = 0; x < GRID_SIZE - 1; x++) {
                if (board[y][x].getValue() == board[y][x + 1].getValue()) {
                    return false;
                }
            }
        }

        // Check for possible merges vertically
        for (int y = 0; y < GRID_SIZE - 1; y++) {
            for (int x = 0; x < GRID_SIZE; x++) {
                if (board[y][x].getValue() == board[y + 1][x].getValue()) {
                    return false;
                }
            }
        }

        return true; // No empty cells and no possible merges
    }

    /*
    Visual representation of game over page, with text and transparent background
    to show clock
     */
    private void showGameOver() {
        fill(0, 0, 0, 150);
        rect(0, 0, WIDTH, HEIGHT);
        fill(255, 255, 255);
        textSize(30);
        textAlign(CENTER, CENTER);
        text("Game Over!", WIDTH / 2, HEIGHT / 2);
        noLoop();
    }

    // restarts the board and time
    private void resetGame() {
        initializeBoard();
        tileMovements.clear();
        startTime = millis(); // Reset timer

        // Spawn initial tiles
        spawnRandomTile();
        spawnRandomTile();
        loop(); // Restart game loop
    }

    // function designed to determine if a new tile should spawn (looking at rows)
    private boolean moveLeft() {
        // Clears previous tile movements
        tileMovements.clear();
        boolean moved = false;

        // Process each row
        for (int y = 0; y < GRID_SIZE; y++) {
            // Create a temporary array to hold the row values
            int[] rowValues = new int[GRID_SIZE];
            for (int x = 0; x < GRID_SIZE; x++) {
                rowValues[x] = board[y][x].getValue();
            }

            // Process the row
            boolean rowMoved = processRowLeft(y, rowValues);
            if (rowMoved) {
                moved = true;
            }
        }

        return moved;
    }

    /*
        - Iterates through from left to right (from index 1 as index 0 does not move),
        and checks if the tile has value of 0 or not.
        - If it is zero, ignore, else follows to cases:
        1) If the tile can merge with another tile, then while avoiding double merges,
        set current one to 0 and change previous one to * 2 original value
        2) If the tile can't merge but can move to an empty space, updates the target
        position's value and set current to 0
        - Also record movement in tileMovements to animate later
     */
    private boolean processRowLeft(int y, int[] row) {
        // Keep track of which positions have changed
        boolean[] merged = new boolean[GRID_SIZE];
        boolean moved = false;

        // Process the row from left to right
        for (int x = 1; x < GRID_SIZE; x++) {
            if (row[x] == 0) continue; // Skip empty cells

            int originalValue = row[x];
            int targetX = x;

            // Move the tile as far left as possible
            while (targetX > 0 && row[targetX - 1] == 0) {
                targetX--;
            }

            // Check if we can merge with the left neighbor
            if (targetX > 0 && row[targetX - 1] == originalValue && !merged[targetX - 1]) {
                // Merge with the left neighbor
                targetX--;
                row[targetX] = originalValue * 2;
                row[x] = 0;
                merged[targetX] = true;

                // Record the movement
                tileMovements.add(new TileMovement(x, y, targetX, y, originalValue, originalValue * 2));
                moved = true;
            }
            // If we can't merge but we can move
            else if (targetX != x) {
                // Move to the empty space
                row[targetX] = originalValue;
                row[x] = 0;

                // Record the movement
                tileMovements.add(new TileMovement(x, y, targetX, y, originalValue, originalValue));
                moved = true;
            }
        }

        // Update the board with the new row values
        for (int x = 0; x < GRID_SIZE; x++) {
            board[y][x].setValue(row[x]);
        }

        return moved;
    }

    // function designed to determine if a new tile should spawn (looking at rows)
    private boolean moveRight() {
        // Clears previous tile movements
        tileMovements.clear();
        boolean moved = false;

        // Process each row
        for (int y = 0; y < GRID_SIZE; y++) {
            // Create a temporary array to hold the row values
            int[] rowValues = new int[GRID_SIZE];
            for (int x = 0; x < GRID_SIZE; x++) {
                rowValues[x] = board[y][x].getValue();
            }

            // Process the row
            boolean rowMoved = processRowRight(y, rowValues);
            if (rowMoved) {
                moved = true;
            }
        }

        return moved;
    }

    /*
        - Iterates through from right to left (from index - 2 as index -1 does not move),
        and checks if the tile has value of 0 or not.
        - If it is zero, ignore, else follows to cases:
        1) If the tile can merge with another tile, then while avoiding double merges,
        set current one to 0 and change previous one to * 2 original value
        2) If the tile can't merge but can move to an empty space, updates the target
        position's value and set current to 0
        - Also record movement in tileMovements to animate later
     */
    private boolean processRowRight(int y, int[] row) {
        // Keep track of which positions have changed
        boolean[] merged = new boolean[GRID_SIZE];
        boolean moved = false;

        // Process the row from right to left
        for (int x = GRID_SIZE - 2; x >= 0; x--) {
            if (row[x] == 0) continue; // Skip empty cells

            int originalValue = row[x];
            int targetX = x;

            // Move the tile as far right as possible
            while (targetX < GRID_SIZE - 1 && row[targetX + 1] == 0) {
                targetX++;
            }

            // Check if we can merge with the right neighbor
            if (targetX < GRID_SIZE - 1 && row[targetX + 1] == originalValue && !merged[targetX + 1]) {
                // Merge with the right neighbor
                targetX++;
                row[targetX] = originalValue * 2;
                row[x] = 0;
                merged[targetX] = true;

                // Record the movement
                tileMovements.add(new TileMovement(x, y, targetX, y, originalValue, originalValue * 2));
                moved = true;
            }
            // If we can't merge but we can move
            else if (targetX != x) {
                // Move to the empty space
                row[targetX] = originalValue;
                row[x] = 0;

                // Record the movement
                tileMovements.add(new TileMovement(x, y, targetX, y, originalValue, originalValue));
                moved = true;
            }
        }

        // Update the board with the new row values
        for (int x = 0; x < GRID_SIZE; x++) {
            board[y][x].setValue(row[x]);
        }

        return moved;
    }

    // function designed to determine if a new tile should spawn (looking at columns)
    private boolean moveUp() {
        tileMovements.clear();
        boolean moved = false;

        // Process each column
        for (int x = 0; x < GRID_SIZE; x++) {
            // Create a temporary array to hold the column values
            int[] columnValues = new int[GRID_SIZE];
            for (int y = 0; y < GRID_SIZE; y++) {
                columnValues[y] = board[y][x].getValue();
            }

            // Process the column
            boolean columnMoved = processColumnUp(x, columnValues);
            if (columnMoved) {
                moved = true;
            }
        }

        return moved;
    }

    /*
        - Iterates through from top to down (Processes from the second row (index 1) downward
        as first row is already on the closest edge),
        and checks if the tile has value of 0 or not.
        - If it is zero, ignore, else follows to cases:
        1) If the tile can merge with another tile, then while avoiding double merges,
        set current one to 0 and change previous one to * 2 original value
        2) If the tile can't merge but can move to an empty space, updates the target
        position's value and set current to 0
        - Also record movement in tileMovements to animate later
     */
    private boolean processColumnUp(int x, int[] column) {
        // keep track of which positions have changed
        boolean[] merged = new boolean[GRID_SIZE];
        boolean moved = false;

        // process the column from top to bottom
        for (int y = 1; y < GRID_SIZE; y++) {
            if (column[y] == 0) continue; // Skip empty cells

            int originalValue = column[y];
            int targetY = y;

            // move the tile as far up as possible
            while (targetY > 0 && column[targetY - 1] == 0) {
                targetY--;
            }

            // check if we can merge with the upper neighbor
            if (targetY > 0 && column[targetY - 1] == originalValue && !merged[targetY - 1]) {
                // Merge with the upper neighbor
                targetY--;
                column[targetY] = originalValue * 2;
                column[y] = 0;
                merged[targetY] = true;

                // record the movement
                tileMovements.add(new TileMovement(x, y, x, targetY, originalValue, originalValue * 2));
                moved = true;
            }
            // if we can't merge but we can move
            else if (targetY != y) {
                // Move to the empty space
                column[targetY] = originalValue;
                column[y] = 0;

                // record the movement
                tileMovements.add(new TileMovement(x, y, x, targetY, originalValue, originalValue));
                moved = true;
            }
        }

        // update the board with the new column values
        for (int y = 0; y < GRID_SIZE; y++) {
            board[y][x].setValue(column[y]);
        }

        return moved;
    }

    // function designed to determine if a new tile should spawn (looking at columns)
    private boolean moveDown() {
        tileMovements.clear();
        boolean moved = false;

        // process each column
        for (int x = 0; x < GRID_SIZE; x++) {
            // create a temporary array to hold the column values
            int[] columnValues = new int[GRID_SIZE];
            for (int y = 0; y < GRID_SIZE; y++) {
                columnValues[y] = board[y][x].getValue();
            }

            // process the column
            boolean columnMoved = processColumnDown(x, columnValues);
            if (columnMoved) {
                moved = true;
            }
        }

        return moved;
    }

    /*
        - Iterates through from top to down (Processes from second-to-last row (index - 2) upward
        as (index - 1) row is already on the closest edge),
        and checks if the tile has value of 0 or not.
        - If it is zero, ignore, else follows to cases:
        1) If the tile can merge with another tile, then while avoiding double merges,
        set current one to 0 and change previous one to * 2 original value
        2) If the tile can't merge but can move to an empty space, updates the target
        position's value and set current to 0
        - Also record movement in tileMovements to animate later
     */
    private boolean processColumnDown(int x, int[] column) {
        // keep track of which positions have changed
        boolean[] merged = new boolean[GRID_SIZE];
        boolean moved = false;

        // process the column from bottom to top
        for (int y = GRID_SIZE - 2; y >= 0; y--) {
            if (column[y] == 0) continue; // Skip empty cells

            int originalValue = column[y];
            int targetY = y;

            // move the tile as far down as possible
            while (targetY < GRID_SIZE - 1 && column[targetY + 1] == 0) {
                targetY++;
            }

            // check if we can merge with the lower neighbor
            if (targetY < GRID_SIZE - 1 && column[targetY + 1] == originalValue && !merged[targetY + 1]) {
                // Merge with the lower neighbor
                targetY++;
                column[targetY] = originalValue * 2;
                column[y] = 0;
                merged[targetY] = true;

                // Record the movement
                tileMovements.add(new TileMovement(x, y, x, targetY, originalValue, originalValue * 2));
                moved = true;
            }
            // if we can't merge but we can move
            else if (targetY != y) {
                // Move to the empty space
                column[targetY] = originalValue;
                column[y] = 0;

                // record the movement
                tileMovements.add(new TileMovement(x, y, x, targetY, originalValue, originalValue));
                moved = true;
            }
        }

        // update the board with the new column values
        for (int y = 0; y < GRID_SIZE; y++) {
            board[y][x].setValue(column[y]);
        }

        return moved;
    }

    /*
    Function is designed to iterate through the board and check for empty cells,
    after which, using random to select a random cell as well its value
     */
    private void spawnRandomTile() {
        // count empty cells
        ArrayList<int[]> emptyCells = new ArrayList<>();
        for (int y = 0; y < GRID_SIZE; y++) {
            for (int x = 0; x < GRID_SIZE; x++) {
                if (board[y][x].getValue() == 0) {
                    emptyCells.add(new int[]{x, y});
                }
            }
        }

        if (emptyCells.isEmpty()) return;

        // choose a random empty cell
        int[] cell = emptyCells.get(random.nextInt(emptyCells.size()));
        int x = cell[0];
        int y = cell[1];

        // set a new tile with value 2 (50%) or 4 (50%)
        int value = random.nextInt(10) < 5 ? 2 : 4;
        board[y][x].setValue(value);
        board[y][x].setNewTile(true);

        // set the animation start time for this new tile
        newTileAnimationStart = millis();
    }

    /*
    Override mousePressed to set the given cell to a random value, if empty
    or null, does not run
     */
    @Override
    public void mousePressed(MouseEvent e) {
        if (isAnimating) return;

        if (e.getButton() == PConstants.LEFT) {
            Cell pressedCell = getCellFromMousePosition(e.getX(), e.getY());
            if (pressedCell != null && pressedCell.getValue() == 0) { // to avoid NullPointerException
                int value = (random.nextInt(2) + 1) * 2;
                pressedCell.setValue(value);
                pressedCell.setNewTile(true);
                newTileAnimationStart = millis(); // set animation start time
            }
        }
    }

    // gets mouse position and calculates which cell its on
    public Cell getCellFromMousePosition(int x, int y) {
        if (y < CELL_SIZE) return null; // ignore clicks in the timer area
        int boardY = (y - CELL_SIZE) / CELL_SIZE; // to account for extra level of clock
        int boardX = x / CELL_SIZE;

        if (boardX >= 0 && boardX < GRID_SIZE && boardY >= 0 && boardY < GRID_SIZE) {
            return board[boardY][boardX];
        }
        return null;
    }

    // finds which cell the mouse is hover over
    public boolean isHoveringCell(int x, int y) {
        int adjustedMouseY = mouseY - CELL_SIZE;
        return adjustedMouseY > y * CELL_SIZE && adjustedMouseY < (y + 1) * CELL_SIZE
                && mouseX > x * CELL_SIZE && mouseX < (x + 1) * CELL_SIZE;
    }

    // copy the current board
    private Cell[][] copyBoard() {
        Cell[][] copy = new Cell[GRID_SIZE][GRID_SIZE];
        for (int y = 0; y < GRID_SIZE; y++) {
            for (int x = 0; x < GRID_SIZE; x++) {
                copy[y][x] = new Cell(x, y);
                copy[y][x].setValue(board[y][x].getValue());
                copy[y][x].setNewTile(board[y][x].isNewTile());
            }
        }
        return copy;
    }

    /*
    Overrides the standard draw function to perform continuous loop to draw
    background, heading clock, calls drawGrid and draws the cells and board,
    while ensuring animation and game over
     */
    @Override
    public void draw() {
        background(189, 172, 151);

        // Draw header area
        fill(189, 172, 151);
        rect(0, 0, WIDTH, CELL_SIZE);

        // Draw clock
        int elapsedTime = (millis() - startTime) / 1000;
        fill(255, 255, 255);
        textSize(30);
        textAlign(RIGHT, CENTER);
        text(nf(elapsedTime, 3) + " secs", WIDTH - 20, CELL_SIZE / 2);

        // Draw the grid
        drawGrid();

        for (int y = 0; y < GRID_SIZE; y++) {
            for (int x = 0; x < GRID_SIZE; x++) {
                rect(x * CELL_SIZE, (y + 1) * CELL_SIZE, CELL_SIZE, CELL_SIZE);
            }
        }

        for (int y = 0; y < GRID_SIZE; y++) {
            for (int x = 0; x < GRID_SIZE; x++) {
                if (isHoveringCell(x, y)) {
                    fill(239, 233, 227); // Lighter color for hovered cell
                } else {
                    fill(205, 193, 180); // Default empty cell color
                }
                rect(x * CELL_SIZE, (y + 1) * CELL_SIZE, CELL_SIZE, CELL_SIZE);
            }
        }

        // Update animation state and draw tiles
        if (isAnimating) {
            float progress = (float) (millis() - animationStartTime) / ANIMATION_DURATION;

            if (progress >= 1.0f) {
                // Animation complete
                isAnimating = false;
                // Spawn a new tile after the animation
                spawnRandomTile();
                // No need to redraw here - we'll draw in the next frame to prevent blinking
            } else {
                // Draw tiles with animation
                drawAnimatedTiles(progress);
            }
        } else {
            // Draw tiles without animation
            drawStaticTiles();
        }

        // Check for game over
        if (!isAnimating && isGameOver()) {
            showGameOver();
        }
    }

    // Calculates draw for a grid
    private void drawGrid() {
        // Draw the empty grid cells
        strokeWeight(10);
        stroke(156, 139, 124);

        for (int y = 0; y < GRID_SIZE; y++) {
            for (int x = 0; x < GRID_SIZE; x++) {
                fill(205, 193, 180); // Empty cell color
                rect(x * CELL_SIZE, (y + 1) * CELL_SIZE, CELL_SIZE, CELL_SIZE);
            }
        }
    }

    /*
    Responsible for rendering tiles during animation. Takes a progress float between 0-1
    to check how far along the animation has come
     */
    private void drawAnimatedTiles(float progress) {
        // Ease function for smooth animation
        float easeProgress = progress < 0.5f ?
                2 * progress * progress :
                1 - pow(-2 * progress + 2, 2) / 2;

        // First draw static tiles from the original board that aren't moving
        for (int y = 0; y < GRID_SIZE; y++) {
            for (int x = 0; x < GRID_SIZE; x++) {
                boolean isMoving = false;

                // Check if this tile is part of a movement
                for (TileMovement movement : tileMovements) {
                    if (movement.fromX == x && movement.fromY == y) {
                        isMoving = true;
                        break;
                    }
                }

                // Draw static tiles that aren't moving
                if (!isMoving && boardBeforeMovement[y][x].getValue() > 0) {
                    drawTile(
                            x * CELL_SIZE + CELL_SIZE / 2,
                            (y + 1) * CELL_SIZE + CELL_SIZE / 2,
                            boardBeforeMovement[y][x].getValue(),
                            1.0f
                    );
                }
            }
        }

        // Then draw moving tiles with interpolation
        for (TileMovement movement : tileMovements) {
            // Calculate interpolated position
            float displayX = lerp(movement.fromX, movement.toX, easeProgress);
            float displayY = lerp(movement.fromY, movement.toY, easeProgress);

            // For merged tiles, scale up slightly at the end of the animation
            float scale = 1.0f;
            if (movement.newValue > movement.value) {
                // This is a merged tile
                if (easeProgress > 0.8f) {
                    // Scale up in the last 20% of the animation
                    scale = 1.0f + 0.2f * ((easeProgress - 0.8f) / 0.2f);
                    if (easeProgress > 0.9f) {
                        // Scale back down in the last 10%
                        scale = 1.0f + 0.2f - 0.2f * ((easeProgress - 0.9f) / 0.1f);
                    }
                }
            }

            // Draw the tile
            drawTile(
                    displayX * CELL_SIZE + CELL_SIZE / 2,
                    (displayY + 1) * CELL_SIZE + CELL_SIZE / 2,
                    progress > 0.8f && movement.newValue > movement.value ? movement.newValue : movement.value,
                    scale
            );
        }
    }

    /*
    Responsible for rendering tiles when there is no animation/animation is over.
    First animates a new cell spwaning and calls drawTile() which does the final rendering
     */
    private void drawStaticTiles() {
        for (int y = 0; y < GRID_SIZE; y++) {
            for (int x = 0; x < GRID_SIZE; x++) {
                Cell cell = board[y][x];

                if (cell.getValue() > 0) {
                    // Calculate scale for new tiles appearing
                    float scale = 1.0f;
                    if (cell.isNewTile()) {
                        // Animate new tiles popping in
                        long elapsedTime = millis() - newTileAnimationStart;
                        if (elapsedTime < 200) { // 200ms animation for new tiles
                            scale = min(1.0f, elapsedTime / 200.0f);
                        } else {
                            cell.setNewTile(false);
                        }
                    }

                    // Draw the tile
                    drawTile(
                            x * CELL_SIZE + CELL_SIZE / 2,
                            (y + 1) * CELL_SIZE + CELL_SIZE / 2,
                            cell.getValue(),
                            scale
                    );
                }
            }
        }
    }

    /*
    Responsible for each tile including color, font size and text
     */
    private void drawTile(float x, float y, int value, float scale) {
        pushMatrix(); // saves current state
        translate(x, y); //  moves the origin to the center position of the tile
        scale(scale); // applies scaling effect for animation

        fill(getTileColor(value));
        rectMode(CENTER);
        rect(0, 0, CELL_SIZE, CELL_SIZE, 10);

        // Make sure text is properly centered
        textAlign(CENTER, CENTER);
        fill(value <= 4 ? color(119, 110, 101) : color(249, 246, 242));
        // Adjust text size based on number of digits for better appearance
        if (value < 100) {
            textSize(40);
        } else if (value < 1000) {
            textSize(36);
        } else {
            textSize(32);
        }
        text(String.valueOf(value), 0, 0);

        rectMode(CORNER); // Reset to default
        popMatrix();
    }

    // based on value, gets set color
    private int getTileColor(int value) {
        switch (value) {
            case 2:
                return color(238, 228, 218);
            case 4:
                return color(237, 224, 200);
            case 8:
                return color(242, 177, 121);
            case 16:
                return color(245, 149, 99);
            case 32:
                return color(246, 124, 95);
            case 64:
                return color(246, 94, 59);
            case 128:
                return color(237, 207, 114);
            case 256:
                return color(237, 204, 97);
            case 512:
                return color(237, 200, 80);
            case 1024:
                return color(237, 197, 63);
            case 2048:
                return color(237, 194, 46);
            default:
                return color(60, 58, 50); // For values > 2048
        }
    }

    // gets arg for board size
    public static void main(String[] args) {
        int gridSize = 4; // Default value

        try {
            if (args.length > 0) {
                int parsedSize = Integer.parseInt(args[0]);
                if (parsedSize > 1) {
                    gridSize = parsedSize;
                }
            }
        } catch (NumberFormatException e) {
            // Keep default value if parsing fails
        }

        PApplet.runSketch(new String[]{"TwentyFortyEight.App"}, new App(gridSize));
    }
}
