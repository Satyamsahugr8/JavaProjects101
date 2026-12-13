# 12 · Snake Game

> The arcade classic — a real game loop with Swing.

**Beginner** · about 45 minutes

The classic Snake game: steer with the arrow keys, eat the food to grow, and do not run into the wall or yourself. It is a complete little game built on a Swing timer game-loop, keyboard handling and custom painting — the perfect capstone for the desktop projects, and a genuinely fun portfolio piece to demo.

### The mistake this avoids: Driving animation from a raw thread

The game loop is a javax.swing.Timer, which fires on the event dispatch thread. That matters: the tick moves the snake and calls repaint(), and both must happen where Swing expects them. A plain thread calling repaint() in a loop appears to work and then tears or deadlocks under load.

## What you'll learn

- game loop with Timer
- key bindings
- custom painting
- collision detection

## What it does

- Arrow-key controls
- Growing snake and food
- Score and game over
- Restart on demand

## How it works

1. A Swing Timer ticks the game loop at a fixed interval.
2. Each tick moves the snake one cell in the current direction.
3. Eating food grows the snake and spawns new food; a crash ends the game.
4. paintComponent draws the board, the snake and the food every frame.

## Files in this project

- `SnakeGame.java` — entry point — the class you run (`main` lives here)
- `README.md` — this document

## Running it

**Requirements:** a JDK, Java 17 or newer. Check it is installed with:

```bash
java -version
javac -version
```

From this project's folder, compile everything and run it:

```bash
cd src/12-snake-game
javac *.java
java SnakeGame
```

This opens a desktop window, so run it on a machine with a screen.

## What to expect

A window opens with the app running. Everything happens in the UI — there is no console output to watch.

## Check yourself

Answer these before you open the code. The answers are at the bottom of this file, so you have to commit to an answer first — which is the entire point.

1. Why is the snake's direction only applied at the start of a tick, rather than the moment a key is pressed?
2. The board is drawn from scratch on every repaint. Is that wasteful?

## Now you try

Each one is a change to code that already runs, easiest first. Reading this project teaches you what it does; changing it is what makes it yours. Suggested approaches are at the bottom — try the exercise before you read one.

**1. Add pause on the space bar, with the word paused drawn on the board.**

> Hint: The Timer can be stopped and started; the key handler already exists.

**2. Speed the game up as the score grows.**

> Hint: Timer.setDelay changes the tick interval while it runs.

**3. Keep a high score between runs.**

> Hint: A single number in a file next to the program.

**4. Add walls or obstacles that end the game on contact.**

> Hint: The collision check already exists for the snake's own body.

## Answers

**Check 1.** Why is the snake's direction only applied at the start of a tick, rather than the moment a key is pressed?

Because two quick key presses between ticks could reverse the snake into itself. Applying at most one direction change per tick makes the rule 'you cannot turn back on yourself' actually hold, however fast the player presses keys.

**Check 2.** The board is drawn from scratch on every repaint. Is that wasteful?

At this size, no - a few hundred rectangles is nothing, and redrawing everything is far simpler to get right than tracking which cells changed. Optimising this before measuring it would trade real clarity for imaginary speed.

**Exercise 1.** Add pause on the space bar, with the word paused drawn on the board.

Toggle a paused flag, stop and start the timer with it, and draw the text in paintComponent when it is set. Make sure the game does not accept direction changes while paused.

**Exercise 2.** Speed the game up as the score grows.

Reduce the delay every few points, down to a floor so it stays playable. Making the floor a constant with a name saves the next person from guessing why the number is what it is.

**Exercise 3.** Keep a high score between runs.

Read it at startup, write it when the game ends and the score is higher, and handle the file not existing on the first run. Do not let a missing or corrupt file stop the game from starting.

**Exercise 4.** Add walls or obstacles that end the game on contact.

Keep a set of blocked cells, draw them, and add them to the same check the body uses. Placing food on a wall is the bug to watch for - the food picker has to know about them too.

---

**ByteMart Digital** · bytemartdigital.com · contact@bytemartdigital.in  
Part of the *Real-World Java Projects* pack — Desktop Apps.
