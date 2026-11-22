# Meowdoku Solver

A Java-based puzzle solver for **Meowdoku** (a color-region logic puzzle similar to Star Battle / Queens). 

## Overview

This project analyzes colored regions on a 2D grid to deduce target cell placements and eliminate invalid cells based on puzzle constraints. 

### Core Logic (`utils.Details`)

The `Details` class inspects a single color region within the puzzle grid and tracks its current state:

* **Grid Representation:** A 3D integer array (`int[][][] grid`) where each `[y][x]` coordinate holds `[C_COLOR, C_VALUE]`.
* **Cell States:** Evaluates cells against `enums.CellState` (`EMPTY`, `CROSSED`, `FOUND`).
* **Region Metrics:** Calculates total cells in the region, counts of empty vs. crossed-out cells, and tracks unique row (`x`) and column (`y`) positions occupied by the region.
* **Rule Execution:** Automatically processes region statistics upon instantiation and triggers deduction rules (`executeRules()`).

## Project Structure

```text
src/
├── enums/
│   └── CellState.java      # Enum defining cell states (EMPTY, CROSSED, FOUND)
└── utils/
    └── Details.java        # Region analyzer and rule execution engine
```

## Prerequisites

* **Java 22+** (Uses unnamed variables `_` in lambda expressions, finalized in JDK 22)

## Usage

Instantiate `Details` by passing the puzzle grid and the target color ID you want to analyze:

```java
int[][][] puzzleGrid = {
    // [y][x] -> {colorId, cellStateValue}
};

int targetColor = 1;
Details regionDetails = new Details(puzzleGrid, targetColor);
```

## Contributing

Feel free to open an issue or submit a pull request if you add new deduction rules or grid-parsing utilities.
