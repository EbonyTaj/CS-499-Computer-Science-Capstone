
"""
A* and BFS Shortest-Path Verification

Author: Ebony Anderson, PMP
Course: CS 499 - Computer Science Capstone
University: Southern New Hampshire University
Category: Algorithms and Data Structures

Original verification: November 30, 2026
Reusable script prepared: December 1, 2026

Purpose:
Execute selected cells from the enhanced Treasure Hunt
notebook and verify that A* returns a valid shortest path
of 24 moves, independently confirmed using BFS.

This script does not modify the original notebook or
execute the complete reinforcement learning process.
"""

import json
import sys
from pathlib import Path

import numpy as np


# Locate the enhanced notebook and supporting Python modules.
PROJECT_ROOT = Path(__file__).resolve().parent.parent
SOURCE_DIRECTORY = PROJECT_ROOT / "Enhanced-Source-Code"

NOTEBOOK_PATH = (
    SOURCE_DIRECTORY / "CS499_TreasureHunt_AStar_Enhanced.ipynb"
)

sys.path.insert(0, str(SOURCE_DIRECTORY))


def execute_notebook_cells():
    """Execute only the cells required for path verification."""

    with NOTEBOOK_PATH.open("r", encoding="utf-8") as file:
        notebook = json.load(file)

    # Share variables between cells, just like a Jupyter notebook.
    namespace = {"__name__": "__main__"}

    # These cell indexes correspond to the verified notebook.
    selected_cells = [5, 7, 8, 9]

    for index in selected_cells:

        cell = notebook["cells"][index]

        if cell["cell_type"] != "code":
            raise ValueError(f"Cell {index} is not a code cell.")

        source = "".join(cell["source"])

        # Remove Jupyter-specific magic commands from the
        # temporary execution copy, not the original notebook.
        source = "\n".join(
            line for line in source.splitlines()
            if not line.lstrip().startswith("%matplotlib")
        )

        print(f"Executing notebook cell {index}...")

        exec(
            compile(source, f"Notebook cell {index}", "exec"),
            namespace
        )

    return namespace


def verify_shortest_path():
    """Verify route validity and independent shortest-path results."""

    namespace = execute_notebook_cells()

    maze = np.asarray(namespace["maze"])
    astar_search = namespace["astar_search"]
    bfs_shortest_path = namespace["bfs_shortest_path"]

    start = (0, 0)
    goal = (7, 7)
    expected_moves = 24

    # Run both algorithms using the notebook's actual maze.
    path = astar_search(maze, start=start, goal=goal)

    bfs_moves = bfs_shortest_path(
        maze, start=start, goal=goal
    )

    if path is None:
        raise AssertionError("A* did not return a valid route.")

    rows, columns = maze.shape
    astar_moves = len(path) - 1

    # Confirm that every position is within the maze.
    within_boundaries = all(
        0 <= row < rows and 0 <= column < columns
        for row, column in path
    )

    # Confirm that the route does not pass through walls.
    avoids_obstacles = within_boundaries and all(
        maze[row, column] != 0
        for row, column in path
    )

    # Confirm that each movement travels exactly one square.
    legal_movements = all(
        abs(current[0] - following[0])
        + abs(current[1] - following[1]) == 1
        for current, following in zip(path, path[1:])
    )

    checks = {
        "Maze dimensions are 8x8": maze.shape == (8, 8),
        "Correct starting position": path[0] == start,
        "Correct treasure position": path[-1] == goal,
        "Maze boundary compliance": within_boundaries,
        "Obstacle avoidance": avoids_obstacles,
        "Legal horizontal and vertical movements": legal_movements,
        "A* returned 24 moves": astar_moves == expected_moves,
        "BFS returned 24 moves": bfs_moves == expected_moves,
        "A* and BFS results match": astar_moves == bfs_moves,
    }

    print("\n" + "=" * 60)
    print("A* AND BFS SHORTEST-PATH VERIFICATION")
    print("=" * 60)

    print(f"Maze dimensions: {rows} x {columns}")
    print(f"Starting position: {start}")
    print(f"Treasure position: {goal}")
    print(f"A* path positions: {len(path)}")
    print(f"A* movement count: {astar_moves}")
    print(f"BFS movement count: {bfs_moves}")

    print("\nVerified A* route:")
    print(path)

    print("\nVerification results:")

    for description, passed in checks.items():
        status = "PASS" if passed else "FAIL"
        print(f"[{status}] {description}")

    passed_count = sum(bool(result) for result in checks.values())

    print(f"\nChecks passed: {passed_count}/{len(checks)}")

    if not all(checks.values()):
        raise AssertionError("Shortest-path verification failed.")

    print("\nRESULT: SHORTEST-PATH VERIFICATION PASSED")


if __name__ == "__main__":
    verify_shortest_path()

