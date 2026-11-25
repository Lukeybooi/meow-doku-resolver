package enums;

public enum Coords {
    ROW(56),
    COL(21);

    final int state;

    Coords(int state) {
        this.state = state;
    }

    public int getNumber() {
        return this.state;
    }

    public static int ROW_CODE = Coords.ROW.getNumber();
    public static int COL_CODE = Coords.COL.getNumber();

}
