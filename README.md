# <img src="assets/icon.png" width="40" height="40" alt="Crossah Icon" valign="middle"> Crossah

A clean, purely visual river-crossing logic puzzle game for Android built with **Kotlin** and **Jetpack Compose (Material 3)**.

---

## Features

- **30 Solver-Verified Puzzles**: 10 **Easy**, 10 **Medium**, and 10 **Hard** puzzles covering classic and combined river-crossing mechanics:
  - Forbidden pairs (wolf/goat/cabbage, predator/prey, food chains)
  - Ratio / outnumbering constraints (missionaries & cannibals, guards & bandits)
  - Protective pairs (jealous couples) & chaperone rules
  - Boat capacity, weight limits, and non-rowers
  - Timed crossings (bridge & torch budgets)
  - Mid-river island stopovers
- **Pure Drag-and-Drop Gameplay**: Drag characters from the golden sandy shore into the wooden rowboat, then drag the boat smoothly across the river to dock.
- **Randomized Queue & Difficulty Selection**: Prompts for Easy, Medium, or Hard on launch, shuffles unsolved puzzles first, lets you skip to the next puzzle anytime, or browse all 30 puzzles with star ratings.
- **Live Optimal Solver & Smart Hints**: Built-in BFS / Dijkstra solver verifies every puzzle in unit tests, computes exact par scores, and generates optimal next-move hints from any board state.
- **Offline Progress**: Tracks solved puzzles, best moves/times, and 1–3 star ratings locally.

## Building & Testing

```bash
./gradlew testDebugUnitTest assembleRelease
```
