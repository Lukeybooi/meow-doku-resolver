package utils;

import enums.CellState;

public class Rules {
    public static void executeRules(int[][][] grid) {
        ruleOthersChecked(grid);
    }

    private static void ruleOthersChecked(int[][][] grid) {
        var colors = Details.getUniqueSet(grid);
        Details[] details = new Details[colors.length];

        for (int i = 0; i < colors.length; i++) {
            details[i] = new Details(grid, colors[i]);
        }

        Details.processCollective(details, grid);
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