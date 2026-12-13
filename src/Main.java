import utils.Rules;

import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or

// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.

void main() {
    Scanner input = new Scanner(System.in);

    System.out.print("Dimensions: ");
    int xy = input.nextInt();

    int[][][] grid = new int[xy][xy][2];

    for (int i = 0; i < grid.length; i++) {
        for (int j = 0; j < grid[i].length; j++) {
            for (int k = 0; k < grid[i][j].length; k++) {
                System.out.printf("Enter Cell %s [%d, %d]: ", k % 2 == 0 ? "Colour" : "Value", i, j);
                grid[i][j][k] = input.nextInt();
            }
        }
    }

    boolean isGameOver;
    int i = 0;
    int MAX = 50;

    do {
        Rules.executeRules(grid);
        isGameOver = Rules.isGameOver(grid);
        i++;

        // Copy to clipboard once on the 50th iteration
        if (i == MAX) {
            paste(grid);
            break;
        }
    } while (!isGameOver);

    System.out.println("RESULT: " + Arrays.deepToString(grid));
}

void paste(int[][][] grid) {
    // 1. Wrap the string in a StringSelection object
    StringSelection selection = new StringSelection(Arrays.deepToString(grid));

    // 2. Get the system clipboard and set its contents
    Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
    clipboard.setContents(selection, selection);
    System.out.println("=== PASTED LIST TO CLIPBOARD ===");
}
