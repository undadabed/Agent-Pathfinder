## Agent Pathfinder

A visualization of A* search algorithms in a grid world with unknown obstacles. The agent starts at position (0,0) and must navigate to the goal at (100,100) while discovering blocked cells as it moves.

## Algorithms Implemented

1. **Forward A*** - Searches from agent position to goal
2. **Backward A*** - Searches from goal to agent position
3. **Adaptive A*** - Uses previous search results to update heuristics dynamically

## How to Run

### Compile
```bash
cd src
javac App.java TerminalUI.java
```

### Run
```bash
java App
```

### Usage
1. When prompted, select an algorithm:
   - `1` for Forward A*
   - `2` for Backward A*
   - `3` for Adaptive A*
2. Enter the number of runs (grids) to simulate
3. Watch the agent navigate the grid in real-time

### Controls
- The visualization updates every 100ms so you can observe the agent's movement
- Press `Ctrl+C` to exit early if needed

## Grid Legend

| Symbol | Meaning |
|--------|---------|
| `A` | Agent position |
| `T` | Target/Goal position |
| `#` | Blocked cell (known) |
| `.` | Unknown cell |
| `*` | Active path |
| ` ` | Empty/traversable cell |
