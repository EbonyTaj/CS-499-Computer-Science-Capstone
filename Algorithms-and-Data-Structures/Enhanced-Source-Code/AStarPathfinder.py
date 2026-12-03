
"""A* pathfinding enhancement for the CS 370 Treasure Hunt maze."""

import heapq

# Movement is limited to the same four directions as TreasureMaze.
DIRECTIONS = [
    (-1, 0),  # Up
    (1, 0),   # Down
    (0, -1),  # Left
    (0, 1),   # Right
]


def manhattan_distance(current, goal):
    """Estimate how many horizontal and vertical moves remain."""

    # Count the horizontal and vertical moves needed to reach the treasure.
    # This estimate ignores walls, so the actual route may be longer.
    return abs(current[0] - goal[0]) + abs(current[1] - goal[1])




def astar_search(maze, start=(0, 0), goal=None):
    """Find a shortest path from the pirate to the treasure using A*."""

    rows, cols = maze.shape

    # The treasure is in the bottom-right corner unless specified.
    if goal is None:
        goal = (rows - 1, cols - 1)

    # Make sure the starting point and treasure are valid.
    for position in (start, goal):
        row, col = position

        # Prevent the pirate from starting or ending outside the maze.
        if not (0 <= row < rows and 0 <= col < cols):
            raise ValueError("Start or goal is outside the maze.")

        # The pirate cannot start or finish on a wall.
        if maze[row, col] == 0:
            raise ValueError("Start or goal is blocked.")

    # Check the routes with the lowest estimated total cost first.
    # A priority queue keeps those routes organized.
    open_set = [(manhattan_distance(start, goal), 0, start)]

    # Track where each position came from and its lowest known cost.
    came_from = {}
    g_score = {start: 0}

    # Keep track of positions already explored.
    closed_set = set()

    while open_set:
        # Get the position with the lowest estimated total cost.
        _, current_cost, current = heapq.heappop(open_set)

        # Skip positions that have already been explored.
        if current in closed_set:
            continue

        # If the pirate reaches the treasure, rebuild the route.
        if current == goal:
            path = [current]

            # Follow previous positions back to the starting point.
            while current in came_from:
                current = came_from[current]
                path.append(current)

            # Reverse the route so it starts at the pirate's position.
            path.reverse()
            return path

        # Mark the current position as explored.
        closed_set.add(current)

        # Check all four possible directions.
        for dr, dc in DIRECTIONS:
            neighbor = (current[0] + dr, current[1] + dc)
            row, col = neighbor

            # Stay within the maze boundaries.
            if not (0 <= row < rows and 0 <= col < cols):
                continue

            # Avoid walls and positions already explored.
            if maze[row, col] == 0 or neighbor in closed_set:
                continue

            # Each valid movement costs one step.
            tentative_g = current_cost + 1

            # Update the route only when a shorter one is found.
            if tentative_g < g_score.get(neighbor, float("inf")):
                came_from[neighbor] = current
                g_score[neighbor] = tentative_g

                # Add the moves already taken to the estimated moves left.
                # A* uses this total to decide which position to explore next.
                estimated_cost = tentative_g + manhattan_distance(
                    neighbor, goal
                )

                # Add this position to the priority queue.
                heapq.heappush(
                    open_set,
                    (estimated_cost, tentative_g, neighbor)
                )

    # Return None when the treasure cannot be reached.
    return None
