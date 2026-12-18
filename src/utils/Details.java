package utils;

import enums.CellState;
import enums.Coords;

import java.util.*;
import java.util.function.IntFunction;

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

            if (cell[C_VALUE] == CellState.EMPTY.getNumber() && !this.hasFoundTargetCell) {
                this.emptyCells++;
                rowPositions.add(x);
                colPositions.add(y);
            }

            if (cell[C_VALUE] == CellState.CROSSED.getNumber()) {
                this.crossedCells++;
            }

            if (cell[C_VALUE] == CellState.FOUND.getNumber()) {
                this.hasFoundTargetCell = true;

                rowPositions.clear();
                colPositions.clear();
            }
        });

        this.hasMarkedAllCells = this.emptyCells == 0;
    }

    private void executeRules() {
        /*
         * Rule 1: Found target cell. Mark other cells.
         *
         */
        if (this.hasFoundTargetCell && !this.hasMarkedAllCells) {
            markedAllCells();
        }

        /*
         * Rule 2: If a color is one cell. Mark cell as target.
         *
         */
        if (this.cells == 1) {
            loop((cell, x, y) -> {
                cell[C_VALUE] = CellState.FOUND.getNumber();
                registerCrossSurroundings(x, y);
            });
        }

        /*
         * Rule 3: If one cell is left in color. Mark last cell as target.
         *
         */
        if (!this.hasMarkedAllCells && (this.cells - this.crossedCells == 1)) {
            loop((cell, x, y) -> {
                if (cell[C_VALUE] == CellState.EMPTY.getNumber()) {
                    cell[C_VALUE] = CellState.FOUND.getNumber();
                    registerCrossSurroundings(x, y);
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

    private void registerCrossSurroundings(int x, int y) {
        crossCorners(x, y, this.grid);

        registerCrossRowCol(x, y, this.grid, Coords.ROW);
        registerCrossRowCol(x, y, this.grid, Coords.COL);
    }


    private void registerBlindSpotCross(Coords type) {
        HashSet<Integer> orientation = type.getNumber() == ROW_CODE ? this.rowPositions : this.colPositions;

        int o = orientation.iterator().next();

        for (int i = 0; i < this.grid.length; i++) {
            int xCord = type.getNumber() == ROW_CODE ? o : i;
            int yCord = type.getNumber() == ROW_CODE ? i : o;

            if ((this.grid[yCord][xCord][C_COLOR] != this.color) && (this.grid[yCord][xCord][C_VALUE] == CellState.EMPTY.getNumber())) {
                this.grid[yCord][xCord][C_VALUE] = CellState.CROSSED.getNumber();
            }
        }
    }

    public void markedAllCells() {
        loop((cell, x, y) -> {
            if (cell[C_VALUE] == CellState.EMPTY.getNumber()) {
                cell[C_VALUE] = CellState.CROSSED.getNumber();
                return;
            }

            if (cell[C_VALUE] == CellState.FOUND.getNumber()) {
                registerCrossSurroundings(x, y);
            }
        });

        this.emptyCells = 0;
        this.hasMarkedAllCells = true;
    }

    public int getColor() {
        return this.color;
    }

    public int[] getColPositions() {
        return this.colPositions.stream().mapToInt(Integer::intValue).toArray();
    }

    public int[] getRowPositions() {
        return this.rowPositions.stream().mapToInt(Integer::intValue).toArray();
    }

    public boolean getHasFoundTargetCell() {
        return this.hasFoundTargetCell;
    }

    public boolean getHasMarkedAllCells() {
        return this.hasMarkedAllCells;
    }

    public static Details[] getDetailedList(int[][][] table) {
        int[] colors = Details.getUniqueSet(table);
        Details[] details = new Details[colors.length];

        for (int i = 0; i < colors.length; i++) {
            details[i] = new Details(table, colors[i]);
        }

        return details;
    }

    public static int[] getUniqueSet(int[][][] table) {
        HashSet<Integer> set = new HashSet<>();

        for (int[][] ints : table) {
            for (int[] anInt : ints) {
                set.add(anInt[C_COLOR]);
            }
        }

        return set.stream().mapToInt(Integer::intValue).toArray();
    }

    private static int[] getUniqueSetEmpty(int[][][] table) {
        HashSet<Integer> set = new HashSet<>();

        for (int[][] ints : table) {
            for (int[] anInt : ints) {
                if (anInt[C_VALUE] == CellState.EMPTY.getNumber()) {
                    set.add(anInt[C_COLOR]);
                }
            }
        }

        return set.stream().mapToInt(Integer::intValue).toArray();
    }

    private static int[] getUniqueSetEmpty(int[][][] table, int filter) {
        HashSet<Integer> set = new HashSet<>();

        for (int[][] ints : table) {
            for (int[] anInt : ints) {
                if ((anInt[C_COLOR] != filter) && (anInt[C_VALUE] == CellState.EMPTY.getNumber())) {
                    set.add(anInt[C_COLOR]);
                }
            }
        }

        return set.stream().mapToInt(Integer::intValue).toArray();
    }

    private static boolean isCornerValid(int[] positions, int[][][] table) {
        return ((positions[0] >= 0 && positions[0] < table.length) && (positions[1] >= 0 && positions[1] < table.length));
    }

    private static int[][][] clone(int[][][] table) {
        return Arrays.stream(table).map(matrix -> Arrays.stream(matrix).map(int[]::clone).toArray(int[][]::new)).toArray(int[][][]::new);
    }

    private static void crossCorners(int x, int y, int[][][] table) {
        int[][] corners = {{x - 1, y - 1}, {x + 1, y - 1}, {x - 1, y + 1}, {x + 1, y + 1}};

        for (int[] corner : corners) {
            if (isCornerValid(corner, table)) {
                if (table[corner[1]][corner[0]][C_VALUE] == CellState.EMPTY.getNumber()) {
                    table[corner[1]][corner[0]][C_VALUE] = CellState.CROSSED.getNumber();
                }
            }
        }
    }

    private static void registerCrossRowCol(int r, int c, int[][][] table, Coords type) {
        for (int i = 0; i < table.length; i++) {
            if (i != (type == Coords.ROW ? r : c)) {
                int x = type == Coords.ROW ? i : r;
                int y = type == Coords.ROW ? c : i;

                if (table[y][x][C_VALUE] == CellState.EMPTY.getNumber()) {
                    table[y][x][C_VALUE] = CellState.CROSSED.getNumber();
                }
            }
        }
    }

    private static void crossCommonCellsByN(Details[] details, int[][][] table, int targetSize, Coords type) {
        Map<Coords, IntFunction<int[]>> fn = Map.of(Coords.ROW, (index) -> details[index].getRowPositions(), Coords.COL, (index) -> details[index].getColPositions());

        for (int p = 0; p <= table.length - targetSize; p++) {
            HashSet<Integer> targetList = new HashSet<>();

            for (int q = 0; q < details.length; q++) {
                int[] posG = fn.get(type).apply(q);

                if ((posG.length > 0) && (posG[0] >= p) && (posG[posG.length - 1] < targetSize + p)) {
                    targetList.add(details[q].getColor());
                }
            }

            if ((targetList.size() == targetSize)) {
                for (int k = p; k < p + targetSize; k++) {

                    for (int l = 0; l < table.length; l++) {
                        int x = type.getNumber() == ROW_CODE ? k : l;
                        int y = type.getNumber() == ROW_CODE ? l : k;

                        if (targetList.stream().noneMatch(n -> n == table[y][x][C_COLOR])) {
                            if (table[y][x][C_VALUE] == CellState.EMPTY.getNumber()) {
                                table[y][x][C_VALUE] = CellState.CROSSED.getNumber();
                            }
                        }
                    }
                }
            }
        }
    }

    private static void crossOutDeadCells(Details[] details, int[][][] table) {
        for (Details d : details) {
            if (!d.getHasFoundTargetCell() && !d.getHasMarkedAllCells()) {
                var emptyFields = getUniqueSetEmpty(table, d.getColor()).length;

                for (int y = d.getColPositions()[0]; y <= d.getColPositions()[d.getColPositions().length - 1]; y++) {
                    for (int x = d.getRowPositions()[0]; x <= d.getRowPositions()[d.getRowPositions().length - 1]; x++) {
                        if ((d.getColor() == table[y][x][C_COLOR]) && (table[y][x][C_VALUE] == CellState.EMPTY.getNumber())) {
                            var cloned = clone(table);
                            crossCorners(x, y, cloned);

                            registerCrossRowCol(x, y, cloned, Coords.ROW);
                            registerCrossRowCol(x, y, cloned, Coords.COL);

                            if (emptyFields != getUniqueSetEmpty(cloned, d.getColor()).length) {
                                table[y][x][C_VALUE] = CellState.CROSSED.getNumber();
                            }
                        }
                    }
                }
            }
        }
    }

    private static boolean crossOutNegativeCells(Details[] details, int[][][] table, int duration, int emptyGroup) {
        for (Details d : details) {
            if (!d.getHasFoundTargetCell() && !d.getHasMarkedAllCells()) {
                for (int y = d.getColPositions()[0]; y <= d.getColPositions()[d.getColPositions().length - 1]; y++) {
                    for (int x = d.getRowPositions()[0]; x <= d.getRowPositions()[d.getRowPositions().length - 1]; x++) {
                        if ((d.getColor() == table[y][x][C_COLOR]) && (table[y][x][C_VALUE] == CellState.EMPTY.getNumber())) {
                            int[][][] cloned = duration == details.length ? clone(table) : table;

                            if (duration == details.length) {
                                cloned[y][x][C_VALUE] = CellState.FOUND.getNumber();

                                crossCorners(x, y, cloned);
                                registerCrossRowCol(x, y, cloned, Coords.ROW);
                                registerCrossRowCol(x, y, cloned, Coords.COL);
                            }

                            for (Details m : getDetailedList(cloned)) {
                                int[] emptyFields = getUniqueSetEmpty(table);
                                boolean condition = !m.hasFoundTargetCell && (m.getColor() != d.getColor());

                                if (emptyFields.length == emptyGroup) {
                                    return false;
                                }

                                if (condition) {
                                    if (m.getRowPositions().length == 0 || m.getColPositions().length == 0) {
                                        table[y][x][C_VALUE] = CellState.CROSSED.getNumber();
                                        return true;
                                    } else {
                                        if (crossOutNegativeCells(details, cloned, duration - 1, emptyFields.length)) {
                                            table[y][x][C_VALUE] = CellState.CROSSED.getNumber();
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    public static void processCollective(Details[] details, int[][][] table) {
        for (int i = 2; i < table.length; i++) {
            crossCommonCellsByN(details, table, i, Coords.ROW);
            crossCommonCellsByN(details, table, i, Coords.COL);
        }

        crossOutDeadCells(details, table);
        crossOutNegativeCells(details, table, details.length, 0);
    }
}