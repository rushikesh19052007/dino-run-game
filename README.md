# Dino Run: Offline Survival

A Java Swing endless-runner game where a dino jumps over cacti to survive and score points, with custom jump physics, collision detection, and sound effects.

## Features
- Jump physics with gravity
- Collision detection and game-over state
- Score tracking with a victory state at 2000 points
- Sound effects for jump, game over, and victory
- Restart with the R key

## Controls
- **Space:** Start the game and jump
- **R:** Restart after game over or victory

## Tech Stack
- Java
- Java Swing (custom rendering and keyboard handling)

## How to Run
Run from the folder that contains `assets/`, since the game loads images and sounds with relative paths:

```
javac Main.java GamePanel.java
java Main
```

## Project Structure
- `Main.java`: creates the game window
- `GamePanel.java`: game loop, physics, rendering, and input
- `assets/`: images and sound files
