import utils.Rules;

import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or

// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.

void main() {


    int[][][] grid = {
            {{44, 0}, {44, 0}, {44, 0}, {44, 0}, {44, 0}, {44, 0}, {44, 0}, {18, 0}, {18, 0}, {65, 0}, {65, 0}},
            {{31, 0}, {44, 0}, {44, 0}, {72, 0}, {44, 0}, {72, 0}, {72, 0}, {77, 0}, {18, 0}, {18, 0}, {65, 0}},
            {{31, 0}, {31, 0}, {31, 0}, {72, 0}, {44, 0}, {72, 0}, {72, 0}, {77, 0}, {18, 0}, {18, 0}, {65, 0}},
            {{31, 0}, {83, 0}, {31, 0}, {72, 0}, {44, 0}, {44, 0}, {72, 0}, {77, 0}, {29, 0}, {29, 0}, {29, 0}},
            {{31, 0}, {83, 0}, {83, 0}, {72, 0}, {72, 0}, {72, 0}, {72, 0}, {77, 0}, {77, 0}, {77, 0}, {29, 0}},
            {{31, 0}, {31, 0}, {83, 0}, {72, 0}, {50, 0}, {72, 0}, {50, 0}, {77, 0}, {22, 0}, {22, 0}, {22, 0}},
            {{31, 0}, {31, 0}, {83, 0}, {72, 0}, {50, 0}, {50, 0}, {50, 0}, {22, 0}, {22, 0}, {22, 0}, {22, 0}},
            {{31, 0}, {31, 0}, {83, 0}, {72, 0}, {50, 0}, {22, 0}, {22, 0}, {22, 0}, {22, 0}, {22, 0}, {22, 0}},
            {{83, 0}, {83, 0}, {83, 0}, {72, 0}, {50, 0}, {50, 0}, {50, 0}, {50, 0}, {22, 0}, {22, 0}, {22, 0}},
            {{83, 0}, {83, 0}, {83, 0}, {72, 0}, {72, 0}, {72, 0}, {72, 0}, {50, 0}, {22, 0}, {22, 0}, {50, 0}},
            {{83, 0}, {36, 0}, {36, 0}, {50, 0}, {50, 0}, {50, 0}, {50, 0}, {50, 0}, {50, 0}, {50, 0}, {50, 0}},
    };

    boolean isGameOver;
    int iterations = 0;
    int CNT = 50;

    do {
        Rules.executeRules(grid);
        isGameOver = Rules.isGameOver(grid);
        iterations++;

        // Copy to clipboard once on the 50th iteration
        if (iterations == CNT) {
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