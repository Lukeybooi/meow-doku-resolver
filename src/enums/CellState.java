package enums;

public enum CellState {
    EMPTY(0),
    CROSSED(1),
    FOUND(2);

    final int state;

    CellState(int state) {
        this.state = state;
    }

    public int getNumber() {
        return this.state;
    }
}