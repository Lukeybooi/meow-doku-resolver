package utils;

import enums.CellState;

public class Rules {
    public static void executeRules(int[][][] grid) {
        ruleOthersChecked(grid);
    }

    private static void getDetails(int[][][] grid, int color) {
        new Details(grid, color);
    }

    private static void ruleOthersChecked(int[][][] grid) {
        var colors = Details.getUniqueSet(grid);

        for (int color : colors) {
            getDetails(grid, color);
        }
    }

    public static boolean isGameOver(int[][][] grid) {
        for (int[][] cells : grid) {
            for (int[] cell : cells) {
                if (cell[1] == CellState.EMPTY.getNumber()) {
                    return false;
                }
            }
        }

        return true;
    }
}