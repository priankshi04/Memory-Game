# Memory Flip Game

A Java Swing-based memory card matching game with user authentication and score tracking.

## Setup

1. **Database Setup:**
   - Install MySQL
   - Create database: `CREATE DATABASE memoryflip;`
   - Update connection details in `DatabaseConnection.java` if needed

2. **Dependencies:**
   - Add MySQL JDBC driver to your project classpath
   - Download from: https://dev.mysql.com/downloads/connector/j/

3. **Run:**
   - Compile and run `Main.java`

## Features

- User registration and login
- 5x4 memory card grid with emoji symbols
- 45-second timer
- Scoring system (10 points per pair)
- High score tracking
- Game restart functionality

## Game Rules

- Click two cards to reveal symbols
- Match pairs to keep them revealed
- Complete all pairs or run out of time to end game
- Beat your high score to see "Highest Score!!" message