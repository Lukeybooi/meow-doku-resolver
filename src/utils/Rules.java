package utils;

import enums.CellState;

public class Rules {
    public static void executeRules(int[][][] grid) {
        Details.processCollective(Details.getDetailedList(grid), grid);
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