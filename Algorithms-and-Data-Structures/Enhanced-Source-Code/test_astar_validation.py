import numpy as np
from AStarPathfinder import astar_search

# Create an open maze with eight rows and eight columns.
maze = np.ones((8, 8))

try:
    # Test what happens when the pirate starts outside the maze.
    astar_search(maze, start=(-1, 0))

    # Reaching this line means the invalid position was accepted.
    print("INVALID START TEST FAILED")

except ValueError as error:
    # A clear error confirms the algorithm rejected the position.
    print("Error caught:", error)
    print("INVALID START TEST PASSED")

    # Create a maze with a wall at the pirate's starting position.
blocked_maze = np.ones((8, 8))
blocked_maze[0, 0] = 0

try:
    # Try starting the pirate on a blocked square.
    astar_search(blocked_maze, start=(0, 0))

    # The test fails if the algorithm accepts the blocked position.
    print("BLOCKED START TEST FAILED")

except ValueError as error:
    # Confirm the algorithm prevents the pirate from starting on a wall.
    print("Error caught:", error)
    print("BLOCKED START TEST PASSED")

    # Create a maze where the treasure's location is blocked.
blocked_goal_maze = np.ones((8, 8))
blocked_goal_maze[7, 7] = 0

try:
    # Try finding treasure on a square the pirate cannot enter.
    astar_search(blocked_goal_maze, start=(0, 0), goal=(7, 7))

    # The test fails if the algorithm accepts the blocked treasure.
    print("BLOCKED GOAL TEST FAILED")

except ValueError as error:
    # Confirm the algorithm rejects an unreachable treasure location.
    print("Error caught:", error)
    print("BLOCKED GOAL TEST PASSED")