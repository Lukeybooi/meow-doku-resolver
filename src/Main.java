import utils.Rules;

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

    do {
        Rules.executeRules(grid);
        isGameOver = Rules.isGameOver(grid);
    } while (!isGameOver);

    System.out.println("RESULT: " + Arrays.deepToString(grid));
}
