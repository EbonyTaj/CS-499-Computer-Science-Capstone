# Algorithms and Data Structures Enhancement

**Author:** Ebony Anderson, PMP®  
**Course:** CS 499 – Computer Science Capstone  
**University:** Southern New Hampshire University  
**Original Artifact:** CS 370 – Treasure Hunt Game  
**Enhancement:** A* Shortest-Path Search Algorithm  
**Milestone Grade:** 40/40 (A)  
**Original Publication Verification:** November 30, 2026  
**Reusable Verification Scripts and Dependency Validation:** December 1, 2026

---

## Project Overview

This project demonstrates my Algorithms and Data Structures enhancement for my Computer Science capstone ePortfolio.

The original artifact was a Treasure Hunt Game developed in CS 370, where a pirate uses deep Q-learning to learn how to navigate a maze and reach a treasure.

I enhanced the original project by implementing the A* search algorithm as an alternative approach to maze navigation while preserving the existing deep Q-learning implementation.

My goal was to demonstrate how algorithm selection, appropriate data structures, and systematic testing can be used to solve a computing problem and verify the correctness of its results.

## Problem and Solution

### Original Approach

The original Treasure Hunt Game uses deep Q-learning, a reinforcement learning technique that allows an intelligent agent to learn through experience.

The pirate learns which actions are more rewarding by repeatedly interacting with its environment.

Although this approach demonstrates machine learning, I wanted to explore an alternative that could calculate a shortest route through a known maze without requiring neural network training.

### Enhanced Approach

I implemented A* as a separate Python module named `AStarPathfinder.py`.

A* evaluates possible routes by considering the distance already traveled and an estimate of the remaining distance to the destination.

I also implemented breadth-first search (BFS) as an independent verification method to confirm that the route returned by A* was a shortest valid route.

This approach allowed me to explore classical artificial intelligence alongside the original machine learning implementation.

## Algorithm Design

### A* Search Algorithm

A* uses the following calculation to prioritize positions:

**f(n) = g(n) + h(n)**

- `g(n)` represents the actual movement cost from the starting position.
- `h(n)` represents the estimated remaining movement cost.
- `f(n)` represents the estimated total movement cost.

For example, if the pirate has already traveled six squares and the estimated remaining distance is eight squares, the estimated total cost is 14 moves.

### Manhattan Distance

My implementation uses Manhattan distance as its heuristic.

Manhattan distance measures the horizontal and vertical distance between two positions.

For example, if the pirate needs to move three squares to the right and two squares down, the estimated minimum distance is five moves.

This heuristic is appropriate because the maze permits horizontal and vertical movements with equal movement costs but does not permit diagonal movement.

Walls may require additional movements, so the estimate does not necessarily represent the actual route length.

### Breadth-First Search

Breadth-first search explores positions according to their distance from the starting position.

It first explores positions one move away, followed by positions two moves away, and continues until it reaches the destination or exhausts all reachable positions.

Because each movement has the same cost, BFS provides an independent method of determining the minimum number of moves required to reach the treasure.

## Data Structures

I selected data structures based on the responsibilities they perform within each algorithm.

| Data Structure | Implementation | Purpose |
|---|---|---|
| Priority queue | Python `heapq` | Prioritizes positions with the lowest estimated total path cost. |
| Dictionary | `g_score` | Tracks the best known movement cost for each position. |
| Dictionary | `came_from` | Records previous positions to reconstruct the completed route. |
| Set | `closed_set` | Tracks positions already processed by A*. |
| Queue | Python `deque` | Processes BFS positions in first-in, first-out order. |
| Set | BFS visited set | Prevents repeated exploration of discovered positions. |
| List | Reconstructed path | Stores the ordered positions from the starting point to the treasure. |
| NumPy array | Maze representation | Represents open and blocked maze positions. |

These structures allow the algorithms to organize information according to how it needs to be accessed and processed.

## Project Structure

```text
Algorithms-and-Data-Structures/
├── README.md
├── requirements.txt
├── Documentation/
│   ├── Algorithms_and_Data_Structures_Narrative.pdf
│   └── Algorithms_and_Data_Structures_Testing_Report.pdf
├── Original-Source-Code/
│   ├── Anderson_Ebony_ProjectTwo(1).ipynb
│   ├── GameExperience.py
│   └── TreasureMaze.py
├── Enhanced-Source-Code/
│   ├── AStarPathfinder.py
│   ├── CS499_TreasureHunt_AStar_Enhanced.ipynb
│   ├── GameExperience.py
│   ├── TreasureMaze.py
│   └── test_astar_validation.py
├── Testing-Evidence/
└── Verification-Scripts/
    ├── test_astar_correctness.py
    ├── verify_shortest_path.py
    └── verify_visualization.py
```

The original and enhanced source code are maintained separately to demonstrate the changes introduced during the capstone enhancement.

## Technologies and Tools

| Technology | Purpose |
|---|---|
| Python 3.11.5 | Programming language |
| Jupyter Notebook | Interactive development and documentation |
| NumPy 1.26.4 | Maze representation and numerical operations |
| TensorFlow 2.15.1 | Original reinforcement learning implementation |
| TensorFlow-Intel 2.15.1 | Windows TensorFlow implementation |
| Keras 2.15.0 | Neural network development |
| Matplotlib 3.11.2 | Maze and shortest-path visualization |
| IPykernel 7.4.0 | Python notebook kernel |
| Python unittest | Supplemental automated testing |
| pip and requirements.txt | Pinned primary dependencies and compatibility checks |
| PowerShell | Environment setup and verification |
| SHA-256 | File integrity verification |
| Git and GitHub | Version control and ePortfolio publication |

## Testing and Verification

Before preparing this enhancement for publication, I performed additional verification in a separate Python development environment.

I verified that the publication workspace initially matched my original graded submission archive, recreated the primary development dependencies, reran the original validation scenarios, and performed supplemental automated testing.

On December 1, I preserved the supplemental tests, shortest-path verification, and visualization verification as three reusable Python scripts. All three executed successfully in the verified Windows environment with exit code 0. I also validated the six pinned primary package versions in `requirements.txt` and confirmed that pip reported no broken requirements. These additions support reproducibility without modifying the graded algorithm implementation.

### Consolidated Results

| Verification Category | Result | Status |
|---|---|---|
| Original submission file integrity | 13/13 files matched | PASS |
| Python environment | Python 3.11.5 recreated | PASS |
| Primary dependency versions | 6/6 matched | PASS |
| Dependency compatibility | No broken requirements reported | PASS |
| Library imports | 5/5 successful | PASS |
| Original validation scenarios | 3/3 passed | PASS |
| Supplemental automated unit tests | 7/7 passed | PASS |
| Combined algorithm test scenarios | 10/10 passed | PASS |
| A* shortest-path verification | 24 moves | PASS |
| Independent BFS verification | 24 moves | PASS |
| Reusable shortest-path verification | 9/9 checks passed | PASS |
| Visualization verification | 8/8 checks passed | PASS |

The seven supplemental unit tests and eight visualization checks were successfully repeated on December 1. The nine explicit shortest-path checks are separate from the ten algorithm test scenarios; repeated executions are not counted as additional test cases. The 13-file integrity result refers to the initial publication workspace before documentation and verification additions.

### Algorithm Test Coverage

The original and supplemental tests evaluated:

- Invalid starting and ending positions.
- Starting and ending positions blocked by walls.
- Identical starting and ending positions.
- Unreachable destinations.
- Shortest routes through open mazes.
- Shortest routes requiring obstacle detours.
- Legal horizontal and vertical movements.
- Maze boundary compliance and obstacle avoidance.

## Shortest-Path Verification

The original Treasure Hunt maze contains 64 positions arranged in an 8×8 grid.

| Maze Property | Configuration |
|---|---|
| Starting position | (0, 0) |
| Treasure position | (7, 7) |
| Allowed movements | Up, down, left, and right |
| Movement cost | 1 per move |
| A* heuristic | Manhattan distance |

Both algorithms independently confirmed the following result:

| Algorithm | Verified Route Length |
|---|---:|
| A* Search | 24 moves |
| Breadth-First Search | 24 moves |
| Difference | 0 moves |

The A* route contains 25 positions, including the starting position, which represents 24 actual movements.

The matching results confirmed that A* returned a shortest valid route for the original maze configuration.

The reusable shortest-path script executed notebook cells at zero-based indexes 5, 7, 8, and 9 and passed all nine checks: maze dimensions, starting position, treasure position, boundary compliance, obstacle avoidance, legal movements, A* movement count, BFS movement count, and agreement between algorithms.

## Shortest-Path Visualization

![A* shortest-path visualization showing the verified 24-move route](Testing-Evidence/AStar_Shortest_Path_Reverification.png)

The blue line represents the route calculated by A*. The green circle identifies the starting position, and the red star identifies the treasure.

Black squares represent walls, while white squares represent open positions.

Eight automated visualization checks confirmed that the plotted route, maze data, markers, title, legend, and generated image accurately represented the verified results.

On December 1, the reusable visualization script executed the same four notebook cells and visualization cell 10. All eight checks passed again. The temporary PNG was 45,426 bytes, measured 1,309 × 1,361 pixels, and contained four image channels (RGBA), matching the previously recorded properties. The temporary file was removed without overwriting the publication evidence. Matching properties do not establish byte-for-byte identity.

## Installation and Execution

### Prerequisites

- Python 3.11.5
- Windows and PowerShell (the verified environment)
- A Jupyter-compatible notebook editor for interactive notebook execution

### Create a Virtual Environment

From the project directory, run:

```powershell
py -3.11 --version
py -3.11 -m venv .venv
```

A virtual environment keeps the project's dependencies separate from other Python projects. For the closest match to the tested environment, confirm that the launcher selects Python 3.11.5.

### Install the Verified Dependencies

```powershell
.\.venv\Scripts\python.exe -m pip install -r requirements.txt
```

The requirements file pins the six primary packages verified on Windows, with a Windows-specific condition for TensorFlow Intel. It is not a complete environment lockfile. The file was validated against the existing environment; a fresh installation using this file has not been separately tested.

### Verify Dependency Compatibility

```powershell
.\.venv\Scripts\python.exe -m pip check
```

Expected result:

```text
No broken requirements found.
```

### Run the Original Validation Tests

From the project root, run:

```powershell
.\.venv\Scripts\python.exe ".\Enhanced-Source-Code\test_astar_validation.py"
```

The script evaluates invalid and blocked maze positions and prints the corresponding validation results.

### Reproduce the Supplemental Verification Results

From the project root, run each command separately:

**Supplemental automated unit tests**

```powershell
.\.venv\Scripts\python.exe -B ".\Verification-Scripts\test_astar_correctness.py"
```

Expected result: seven tests pass (`OK`).

**A* and BFS shortest-path verification**

```powershell
.\.venv\Scripts\python.exe -B ".\Verification-Scripts\verify_shortest_path.py"
```

Expected result: both algorithms return 24 moves, and all nine checks pass.

**Visualization verification**

```powershell
.\.venv\Scripts\python.exe -B ".\Verification-Scripts\verify_visualization.py"
```

Expected result: all eight checks pass, and the temporary PNG is removed.

Each reusable script completed with exit code 0 in the verified environment. In PowerShell, use `Write-Host "Exit code: $LASTEXITCODE"` immediately after each command to inspect its exit code. The `-B` option prevents Python from writing bytecode cache files. TensorFlow oneDNN informational messages and a Keras deprecation warning appeared during notebook verification but did not prevent successful execution.

The notebook verification scripts execute selected cells from the trusted enhanced notebook, not the complete training workflow. If the notebook cell order changes, the selected indexes must be reviewed.

### Explore the Enhanced Notebook

Open the following notebook using a Jupyter-compatible editor configured to use the project's Python virtual environment:

[Enhanced Treasure Hunt Notebook](Enhanced-Source-Code/CS499_TreasureHunt_AStar_Enhanced.ipynb)

The notebook contains the original reinforcement learning implementation, the A* enhancement, BFS shortest-path verification, and maze visualization. Install dependencies from the project root before opening the notebook. The original notebook installation cell uses a relative requirements path; it can be skipped when the verified environment is already configured.

## Project Documentation

| Resource | Description |
|---|---|
| [Enhancement Narrative](Documentation/Algorithms_and_Data_Structures_Narrative.pdf) | Explains artifact selection, algorithm design, implementation decisions, challenges, and course outcomes. |
| [Testing and Verification Report](Documentation/Algorithms_and_Data_Structures_Testing_Report.pdf) | Provides detailed testing procedures, expected and actual results, supporting evidence, and limitations. |
| [Original Source Code](Original-Source-Code/) | Original CS 370 Treasure Hunt implementation. |
| [Enhanced Source Code](Enhanced-Source-Code/) | Enhanced implementation containing A* and independent shortest-path verification. |
| [Testing Evidence](Testing-Evidence/) | Supporting evidence from the testing and verification process. |
| [Supplemental Unit Tests](Verification-Scripts/test_astar_correctness.py) | Seven automated A* correctness tests. |
| [Shortest-Path Verification](Verification-Scripts/verify_shortest_path.py) | Nine checks using the enhanced notebook and independent BFS results. |
| [Visualization Verification](Verification-Scripts/verify_visualization.py) | Eight chart and PNG verification checks. |
| [Dependency Requirements](requirements.txt) | Pinned primary Python dependencies. |

## Publication Privacy and Artifact Integrity

**Privacy review completed: December 2, 2026**

Before publishing this enhancement to GitHub, I reviewed the source code, Jupyter notebooks, project documentation, and testing evidence for information that should not be publicly accessible.

During this review, I identified local environment paths in previously recorded notebook outputs and two testing screenshots. Although these paths were not necessary to understand or execute the A* algorithm, they exposed information about my private development environment.

My objective was to remove this information without changing the original code, algorithm behavior, or recorded testing results.

### Jupyter Notebook Sanitization

Jupyter notebooks store both executable code and the results produced when that code runs. This means a notebook can contain private information in its historical outputs even when the source code itself does not contain that information.

I replaced private environment paths with standardized `[REDACTED_ENV]` markers while preserving the relevant technical package information and execution results.

| Verification | Result |
|---|---:|
| Notebooks sanitized | 2/2 |
| Local environment paths sanitized | 29 |
| Historical output objects modified | 5 |
| Total notebook cells preserved | 75/75 |
| Executable code cells preserved | 35/35 |
| Unexpected content modifications | 0 |
| Remaining targeted private directory indicators | 0 |

To verify that the sanitization did not introduce unintended changes, I independently reconstructed the expected sanitized notebooks from the private baseline and compared them with the public copies.

This comparison confirmed that all source code, notebook and cell metadata, execution counts, output structures, and unaffected historical results remained unchanged.

### Testing Evidence Sanitization

Two testing screenshots also contained private directory information:

- `AStar_Original_Maze_Integration_Passed.png`
- `AStar_Validation_Tests_Passed.png`

Rather than deleting the screenshots and losing valuable testing evidence, I permanently replaced the sensitive pixels with opaque black pixels.

This approach allowed me to protect private information while preserving the original maze configuration, A* route, 24-move result, successful treasure destination, Python validation command, and all three passing validation tests.

I then compared the original and redacted screenshots pixel by pixel. Every pixel outside the approved redaction regions was required to remain identical to the original image.

| Verification | Result |
|---|---:|
| Screenshots sanitized | 2/2 |
| Approved redaction regions verified | 3/3 |
| Total image pixels inspected | 4,742,760 |
| Actual pixels intentionally modified | 14,387 |
| Unexpected pixel modifications | 0 |
| Original image dimensions preserved | 2/2 |
| Original RGBA color mode preserved | 2/2 |

The verification confirmed that the approved regions were fully opaque and that no pixels outside those regions were modified.

### Artifact Preservation and Integrity

I maintained separate private and public copies of the enhancement so that publication-related changes would not affect the original academic submission or private publication baseline.

I used SHA-256 hashing to support file integrity verification. A SHA-256 hash functions like a digital fingerprint: when a file changes, its fingerprint also changes with overwhelming probability.

The sanitized notebooks and redacted screenshots intentionally have different SHA-256 fingerprints from their private baseline counterparts. These differences are expected because the files were modified to protect private information.

Independent content and pixel-level comparisons provided additional evidence that the modifications were limited to their intended scope rather than changes to the executable algorithms or recorded testing outcomes.

### Professional Application

This process reinforced my understanding that software security extends beyond writing secure code. It also involves reviewing documentation, execution outputs, screenshots, and other supporting artifacts before making them publicly accessible.

By identifying potential information exposure, applying controlled privacy modifications, and independently verifying artifact integrity, I demonstrated how security, privacy, quality assurance, and configuration management work together throughout the software development lifecycle.

These practices support CS 499 Course Outcome Five by demonstrating a security mindset focused on identifying vulnerabilities, mitigating risks, protecting private information, and maintaining the integrity of computing solutions.

## Testing Limitations and Future Improvements

The documented results demonstrate correctness within the tested maze configurations and development environment.

I did not rerun the complete deep Q-learning training process during publication verification or conduct a comparative performance benchmark.

Reusable verification scripts and a pinned primary dependency file are now available. Verification was performed on Windows using Python 3.11.5; fresh installation from the requirements file, cross-platform compatibility, and exact indirect dependency reproduction have not been established. Visualization checks validate plotted data, labels, marker positions, and image readability, not every aspect of visual appearance.

Future development opportunities include:

- Expanding automated test coverage to larger and differently shaped mazes.
- Comparing execution time, memory usage, and explored positions across algorithms.
- Strengthening input validation and defensive programming.
- Expanding automated testing and validating fresh installations, cross-platform compatibility, and complete dependency locking.
- Integrating continuous integration workflows.
- Dynamically generating visualization titles.
- Improving visualization accessibility and presentation.

These improvements represent future development opportunities rather than completed functionality.

## Computer Science Competencies

This enhancement demonstrates my ability to apply:

- Algorithm design and evaluation.
- Appropriate data structure selection.
- Classical artificial intelligence techniques.
- Independent result verification.
- Automated software testing.
- Input validation and defensive programming.
- Reproducible development practices.
- Technical documentation and visual communication.
- Evaluation of design trade-offs and software limitations.

## Professional Reflection

My professional background in healthcare technology and product management has taught me the importance of developing solutions that address business needs and produce reliable results.

This enhancement strengthened my ability to evaluate different technical approaches, establish measurable testing expectations, independently verify results, and communicate technical information to diverse audiences.

I also learned that selecting an algorithm requires understanding the characteristics of the problem rather than assuming that one approach is always better than another.

These skills support my continued professional development in technical product management, artificial intelligence, and software engineering.

---

[Return to My Computer Science Capstone ePortfolio](https://ebonytaj.github.io/CS-499-Computer-Science-Capstone/)
