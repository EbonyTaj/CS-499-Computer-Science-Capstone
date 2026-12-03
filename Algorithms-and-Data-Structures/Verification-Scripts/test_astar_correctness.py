
"""
Supplemental A* Correctness Tests

Author: Ebony Anderson, PMP
Course: CS 499 - Computer Science Capstone
University: Southern New Hampshire University
Category: Algorithms and Data Structures

Original verification: November 30, 2026
Reusable script prepared: December 1, 2026

Purpose:
Reproduce the seven supplemental test scenarios used to
evaluate the correctness of the enhanced A* algorithm.

This script is separate from the original graded implementation.
"""

import sys
import unittest
from pathlib import Path

import numpy as np


# Locate the enhanced source code relative to this script.
# This allows the tests to run on different computers.
PROJECT_ROOT = Path(__file__).resolve().parent.parent
SOURCE_DIRECTORY = PROJECT_ROOT / "Enhanced-Source-Code"

sys.path.insert(0, str(SOURCE_DIRECTORY))

from AStarPathfinder import astar_search


class AStarCorrectnessTests(unittest.TestCase):
    """Evaluate A* behavior under different maze conditions."""

    def setUp(self):
        """Create fresh test mazes before each test."""

        # An open 8x8 maze with no obstacles.
        self.open_maze = np.ones((8, 8), dtype=int)

        # A 5x5 maze with a wall that requires a detour.
        self.detour_maze = np.ones((5, 5), dtype=int)
        self.detour_maze[0:4, 2] = 0

    def test_T04_invalid_goal(self):
        """An out-of-bounds goal should raise ValueError."""

        with self.assertRaises(ValueError):
            astar_search(
                self.open_maze,
                start=(0, 0),
                goal=(8, 8)
            )

    def test_T05_start_equals_goal(self):
        """No movement is needed when already at the goal."""

        path = astar_search(
            self.open_maze,
            start=(0, 0),
            goal=(0, 0)
        )

        self.assertEqual(path, [(0, 0)])
        self.assertEqual(len(path) - 1, 0)

    def test_T06_unreachable_destination(self):
        """A completely blocked destination has no valid route."""

        maze = self.open_maze.copy()

        # Create a wall across the entire maze.
        maze[3, :] = 0

        path = astar_search(
            maze,
            start=(0, 0),
            goal=(7, 7)
        )

        self.assertIsNone(path)

    def test_T07_open_maze_shortest_path(self):
        """An open 8x8 maze requires exactly 14 moves."""

        path = astar_search(
            self.open_maze,
            start=(0, 0),
            goal=(7, 7)
        )

        self.assertIsNotNone(path)
        self.assertEqual(len(path) - 1, 14)

    def test_T08_obstacle_detour(self):
        """The shortest route around the wall requires 10 moves."""

        path = astar_search(
            self.detour_maze,
            start=(0, 1),
            goal=(0, 3)
        )

        self.assertIsNotNone(path)
        self.assertEqual(len(path) - 1, 10)

    def test_T09_path_endpoints_and_movements(self):
        """The route must have correct endpoints and legal moves."""

        path = astar_search(
            self.detour_maze,
            start=(0, 0),
            goal=(4, 4)
        )

        self.assertIsNotNone(path)

        # Confirm the route starts and ends correctly.
        self.assertEqual(path[0], (0, 0))
        self.assertEqual(path[-1], (4, 4))

        # Each movement must travel exactly one square.
        for current, following in zip(path, path[1:]):

            row_distance = abs(current[0] - following[0])
            col_distance = abs(current[1] - following[1])

            self.assertEqual(
                row_distance + col_distance,
                1
            )

    def test_T10_boundaries_and_obstacle_avoidance(self):
        """Every route position must be inside the maze and open."""

        path = astar_search(
            self.detour_maze,
            start=(0, 0),
            goal=(4, 4)
        )

        self.assertIsNotNone(path)

        rows, columns = self.detour_maze.shape

        for row, column in path:

            # Confirm the position is inside the maze.
            self.assertTrue(0 <= row < rows)
            self.assertTrue(0 <= column < columns)

            # Confirm the position is not a wall.
            self.assertNotEqual(
                self.detour_maze[row, column],
                0
            )


# Execute all seven tests when this script is run directly.
if __name__ == "__main__":
    unittest.main(verbosity=2)
