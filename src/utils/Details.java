package utils;

import enums.CellState;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@FunctionalInterface
interface GridLoopCallback {
    void onLineItem(int[] cell, int x, int y);
}

@FunctionalInterface
interface SimpleGridLoopCallback {
    void onLineItem(int[] cell);
}

public class Details {
    private static final int C_COLOR = 0;
    private static final int C_VALUE = 1;

    private int[][][] grid;
    private int color;

    private int cells = 0;
    private int emptyCells = 0;
    private int crossedCells = 0;

    private final Set<Integer> colPositions = new HashSet<>();
    private final Set<Integer> rowPositions = new HashSet<>();

    private boolean hasFoundTargetCell = false;
    private boolean hasMarkedAllCells = false;

    public Details(int[][][] grid, int color) {
        this.grid = grid;
        this.color = color;

        process();
        executeRules();
    }

    private void loop(GridLoopCallback callback) {
        for (int y = 0; y < this.grid.length; y++) {
            for (int x = 0; x < this.grid[y].length; x++) {
                if (this.grid[y][x][C_COLOR] == this.color) {
                    callback.onLineItem(this.grid[y][x], x, y);
                }
            }
        }
    }

    private void loop(SimpleGridLoopCallback callback) {
        loop((cell, _, _) -> callback.onLineItem(cell));
    }

    private void process() {
        loop((cell, x, y) -> {
            this.cells++;

            rowPositions.add(x);
            colPositions.add(y);

            if (cell[C_VALUE] == CellState.EMPTY.getNumber()) {
                this.emptyCells++;
            }

            if (cell[C_VALUE] == CellState.CROSSED.getNumber()) {
                this.crossedCells++;
            }

            if (cell[C_VALUE] == CellState.FOUND.getNumber()) {
                this.hasFoundTargetCell = true;
            }
        });

        this.hasMarkedAllCells = this.hasFoundTargetCell && this.emptyCells == 0;
    }

    private void executeRules() {
        /*
         * Rule 1: Found target cell. Mark other cells.
         *
         */
        if (this.hasFoundTargetCell && !this.hasMarkedAllCells) {
            loop(cell -> {
                if (cell[C_VALUE] == CellState.EMPTY.getNumber()) {
                    cell[C_VALUE] = CellState.CROSSED.getNumber();
                }
            });
        }

        /*
         * Rule 2: If a color is one cell. Mark cell as target.
         *
         */
        if (this.cells == 1) {
            loop((cell, x, y) -> {
                cell[C_VALUE] = CellState.FOUND.getNumber();
                registerCrossRowCol(x, y);
            });
        }

        /*
         * Rule 3: If one cell is left in color. Mark last cell as target.
         *
         */
        if (!this.hasMarkedAllCells && (this.cells == this.crossedCells + 1)) {
            loop((cell, x, y) -> {
                if (cell[C_VALUE] == CellState.EMPTY.getNumber()) {
                    cell[C_VALUE] = CellState.FOUND.getNumber();
                    registerCrossRowCol(x, y);
                }
            });
        }
    }

    private void registerCrossRowCol(int x, int y) {
        crossCorners(x, y);

        for (int row = 0; row < this.grid.length; row++) {
            if (row != x) {
                this.grid[y][row][C_VALUE] = CellState.CROSSED.getNumber();
            }
        }

        for (int col = 0; col < this.grid.length; col++) {
            if (col != y) {
                this.grid[col][x][C_VALUE] = CellState.CROSSED.getNumber();
            }
        }
    }

    private void crossCorners(int x, int y) {
        int[][] corners = {{x - 1, y - 1}, {x + 1, y - 1}, {x - 1, y + 1}, {x + 1, y + 1}};

        for (int[] corner : corners) {
            if ((corner[0] >= 0 && corner[0] < this.grid.length) && (corner[1] >= 0 && corner[1] < this.grid.length)) {
                if (this.grid[corner[1]][corner[0]][C_VALUE] == CellState.EMPTY.getNumber()) {
                    this.grid[corner[1]][corner[0]][C_VALUE] = CellState.CROSSED.getNumber();
                }
            }
        }
    }

    public static Set<Integer> getUniqueSet(int[][][] grid) {
        Set<Integer> set = new HashSet<>();

        for (int[][] ints : grid) {
            for (int[] anInt : ints) {
                set.add(anInt[C_COLOR]);
            }
        }

        return set;
    }
}