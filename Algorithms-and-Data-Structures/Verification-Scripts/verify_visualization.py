
"""
A* Shortest-Path Visualization Verification

Author: Ebony Anderson, PMP
Course: CS 499 - Computer Science Capstone
University: Southern New Hampshire University
Category: Algorithms and Data Structures

Original verification: November 30, 2026
Reusable script prepared: December 1, 2026

Purpose:
Execute the enhanced Treasure Hunt notebook's visualization
cell and verify that the maze, shortest path, starting
position, treasure position, title, and legend are displayed
correctly.

The script also generates a PNG image and verifies that
the saved image can be opened successfully.

This script does not modify the graded notebook or
overwrite the original testing evidence.
"""

import json
import tempfile
from pathlib import Path

import numpy as np
import matplotlib

# Use a non-interactive backend for automated testing.
matplotlib.use("Agg")

import matplotlib.pyplot as plt
import matplotlib.image as mpimg

# Reuse the existing shortest-path notebook execution logic.
from verify_shortest_path import (
    NOTEBOOK_PATH,
    execute_notebook_cells
)


def verify_visualization():
    """Execute and verify the notebook visualization."""

    # Execute the imports, maze, A*, and BFS cells.
    namespace = execute_notebook_cells()

    maze = np.asarray(namespace["maze"])
    astar_path = namespace["astar_path"]

    start = (0, 0)
    goal = (7, 7)

    # Read the actual enhanced notebook.
    with NOTEBOOK_PATH.open("r", encoding="utf-8") as file:
        notebook = json.load(file)

    # Confirmed zero-based visualization cell index.
    visualization_index = 10

    cell = notebook["cells"][visualization_index]

    if cell["cell_type"] != "code":
        raise ValueError("Visualization cell is not a code cell.")

    source = "".join(cell["source"])

    # Remove interactive display commands from the temporary
    # execution copy without changing the original notebook.
    source = "\n".join(
        line for line in source.splitlines()
        if not line.lstrip().startswith("%matplotlib")
        and line.strip() != "plt.show()"
    )

    print(
        f"\nExecuting notebook visualization cell "
        f"{visualization_index}..."
    )

    exec(
        compile(
            source,
            f"Notebook cell {visualization_index}",
            "exec"
        ),
        namespace
    )

    fig = namespace["fig"]
    ax = namespace["ax"]

    # Convert row-column coordinates to chart x-y coordinates.
    expected_x = [column for row, column in astar_path]
    expected_y = [row for row, column in astar_path]

    # Check 1: Verify that the rendered maze matches the data.
    maze_correct = (
        len(ax.images) > 0
        and np.array_equal(
            ax.images[0].get_array(),
            maze
        )
    )

    # Check 2: Verify that the plotted route matches A*.
    route_correct = any(
        np.array_equal(line.get_xdata(), expected_x)
        and np.array_equal(line.get_ydata(), expected_y)
        for line in ax.lines
    )

    # Collect the coordinates of the plotted markers.
    marker_positions = []

    for collection in ax.collections:
        for position in collection.get_offsets():
            marker_positions.append(tuple(position))

    # Checks 3 and 4: Verify start and treasure positions.
    start_correct = (
        (start[1], start[0]) in marker_positions
    )

    treasure_correct = (
        (goal[1], goal[0]) in marker_positions
    )

    # Check 5: Verify the chart title.
    expected_title = (
        "Treasure Hunt: A* Shortest Path (24 Moves)"
    )

    title_correct = ax.get_title() == expected_title

    # Check 6: Verify the legend identifies the plotted elements.
    legend = ax.get_legend()

    legend_labels = (
        [text.get_text() for text in legend.get_texts()]
        if legend is not None
        else []
    )

    normalized_labels = [
        label.lower() for label in legend_labels
    ]

    legend_correct = (
        any("start" in label for label in normalized_labels)
        and any(
            "treasure" in label or "goal" in label
            for label in normalized_labels
        )
        and any(
            "path" in label or "route" in label
            for label in normalized_labels
        )
    )

    # Generate a temporary PNG so that the original
    # publication evidence remains unchanged.
    with tempfile.TemporaryDirectory(
        prefix="astar_visualization_"
    ) as temporary_directory:

        image_path = (
            Path(temporary_directory)
            / "AStar_Visualization_Verification.png"
        )

        fig.savefig(
            image_path,
            dpi=200,
            bbox_inches="tight"
        )

        # Check 7: Confirm the PNG was successfully generated.
        png_generated = (
            image_path.is_file()
            and image_path.stat().st_size > 0
        )

        # Check 8: Confirm the PNG can be read.
        image = mpimg.imread(image_path)

        png_readable = (
            image.ndim in (2, 3)
            and image.shape[0] > 0
            and image.shape[1] > 0
        )

        print("\n" + "=" * 60)
        print("A* SHORTEST-PATH VISUALIZATION VERIFICATION")
        print("=" * 60)

        print(f"Maze dimensions: {maze.shape}")
        print(f"A* route positions: {len(astar_path)}")
        print(f"A* movement count: {len(astar_path) - 1}")
        print(f"Chart title: {ax.get_title()}")
        print(f"Legend labels: {legend_labels}")
        print(f"PNG file size: {image_path.stat().st_size} bytes")
        print(f"PNG image shape: {image.shape}")
        print(f"PNG width: {image.shape[1]} pixels")
        print(f"PNG height: {image.shape[0]} pixels")

        checks = {
            "Maze rendering": maze_correct,
            "A* route rendering": route_correct,
            "Start marker": start_correct,
            "Treasure marker": treasure_correct,
            "Chart title": title_correct,
            "Chart legend": legend_correct,
            "PNG generation": png_generated,
            "PNG readability": png_readable,
        }

        print("\nVerification results:")

        for description, passed in checks.items():
            status = "PASS" if passed else "FAIL"
            print(f"[{status}] {description}")

        passed_count = sum(
            bool(result) for result in checks.values()
        )

        print(f"\nChecks passed: {passed_count}/{len(checks)}")

        plt.close(fig)

        if not all(checks.values()):
            raise AssertionError(
                "Visualization verification failed."
            )

        print("\nRESULT: VISUALIZATION VERIFICATION PASSED")

    print(
        "Temporary PNG removed. "
        "Original testing evidence preserved."
    )


if __name__ == "__main__":
    verify_visualization()
