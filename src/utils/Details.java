package utils;

import enums.CellState;
import enums.Coords;

import java.util.HashSet;

import static enums.Coords.COL_CODE;
import static enums.Coords.ROW_CODE;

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

    private final int[][][] grid;
    private final int color;

    private int cells = 0;
    private int emptyCells = 0;
    private int crossedCells = 0;

    private final HashSet<Integer> colPositions = new HashSet<>();
    private final HashSet<Integer> rowPositions = new HashSet<>();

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

            if (cell[C_VALUE] == CellState.EMPTY.getNumber()) {
                this.emptyCells++;
                rowPositions.add(x);
                colPositions.add(y);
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

            return;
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

            return;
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

            return;
        }

        /*
         * Rule 4: If cells are in one row/col. Mark outstanding cells as cross.
         *
         */
        if (this.rowPositions.size() == 1) {
            registerBlindSpotCross(Coords.ROW);
        }

        if (this.colPositions.size() == 1) {
            registerBlindSpotCross(Coords.COL);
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

    private void registerBlindSpotCross(Coords type) {
        HashSet<Integer> horizontal = type.getNumber() == ROW_CODE ? this.rowPositions : this.colPositions;
        HashSet<Integer> vertical = type.getNumber() == ROW_CODE ? this.colPositions : this.rowPositions;
        int x = type.getNumber() == COL_CODE ? 0 : 1;
        int y = type.getNumber() == COL_CODE ? 1 : 0;

        if (horizontal.size() == 1) {
            int h = horizontal.iterator().next();

            if (vertical.size() == 2) {
                int v1 = vertical.iterator().next();
                int v2 = vertical.iterator().next();

                int[][] sides = {{h - 1, v1}, {h + 1, v1}, {h - 1, v2}, {h + 1, v2}};

                for (int[] side : sides) {
                    if (isCornerValid(side)) {
                        if (this.grid[side[x]][side[y]][C_VALUE] == CellState.EMPTY.getNumber()) {
                            this.grid[side[x]][side[y]][C_VALUE] = CellState.CROSSED.getNumber();
                        }
                    }
                }
            }

            if (vertical.size() == 3) {
                int v1 = vertical.iterator().next();
                int v2 = vertical.iterator().next();
                int v3 = vertical.iterator().next();


                int[][] sides = {{h - 1, v1}, {h + 1, v1}, {h - 1, v2}, {h + 1, v2}, {h - 1, v3}, {h + 1, v3}};

                for (int[] side : sides) {
                    if (isCornerValid(side)) {
                        if (this.grid[side[x]][side[y]][C_VALUE] == CellState.EMPTY.getNumber()) {
                            this.grid[side[x]][side[y]][C_VALUE] = CellState.CROSSED.getNumber();
                        }
                    }
                }
            }

            for (int i = 0; i < this.grid.length; i++) {
                int xCord = type.getNumber() == ROW_CODE ? i : h;
                int yCord = type.getNumber() == ROW_CODE ? h : i;

                if ((this.grid[xCord][yCord][C_COLOR] != this.color) && (this.grid[xCord][yCord][C_VALUE] == CellState.EMPTY.getNumber())) {
                    this.grid[xCord][yCord][C_VALUE] = CellState.CROSSED.getNumber();
                }
            }
        }
    }

    private void crossCorners(int x, int y) {
        int[][] corners = {{x - 1, y - 1}, {x + 1, y - 1}, {x - 1, y + 1}, {x + 1, y + 1}};

        for (int[] corner : corners) {
            if (isCornerValid(corner)) {
                if (this.grid[corner[1]][corner[0]][C_VALUE] == CellState.EMPTY.getNumber()) {
                    this.grid[corner[1]][corner[0]][C_VALUE] = CellState.CROSSED.getNumber();
                }
            }
        }
    }

    private boolean isCornerValid(int[] positions) {
        return ((positions[0] >= 0 && positions[0] < this.grid.length) && (positions[1] >= 0 && positions[1] < this.grid.length));
    }

    public static HashSet<Integer> getUniqueSet(int[][][] grid) {
        HashSet<Integer> set = new HashSet<>();

        for (int[][] ints : grid) {
            for (int[] anInt : ints) {
                set.add(anInt[C_COLOR]);
            }
        }

        return set;
    }
}