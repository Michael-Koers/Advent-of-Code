# Day 10

The input consists of several regions separated by a blank line. Each region is a maze of walls (`#`) with robots
(`@`) and shelters (`S`). The answer for each part is the product of the result per region.

## Part 1: every robot on its own

Each robot walks to its nearest shelter independently. The answer per region is the total number of steps.

Instead of searching from every robot, a single breadth-first search starts from **all shelters at once**. This gives
the distance to the nearest shelter for every open tile in the region, so part 1 is just a sum over the robots'
start positions.

## Part 2: one instruction for all robots

All robots receive the same instruction (up, down, left or right) at the same time. A robot that would walk into a
wall stays where it is. The answer per region is the fewest number of instructions until every robot is sheltered at
the same time.

This is solved with an **A\* search** where a single `State` holds the positions of all robots:

- every `State` has four neighbours, one per broadcast direction;
- the heuristic is the distance of the robot that is **furthest from a shelter**, reusing the BFS distances from
  part 1. The heuristic is admissible because one instruction moves each robot at most one step closer. It is `0` only when
  every robot is sheltered, which doubles as the goal check.

## Structure

| Type      | Responsibility                                                               |
|-----------|------------------------------------------------------------------------------|
| `Day10`   | Parses the regions and multiplies the result per region                      |
| `Region`  | The grid, the robots, the distances to the nearest shelter and both searches |
| `State`   | The positions of all robots at one moment                                    |
| `Attempt` | A `State` in the A\* queue: instructions so far and estimated instructions left |

## Requirements

- **JDK 25 or newer** (recommended). `static void main()` is a standard feature since Java 25.
- **JDK 21** also works, but only with `--enable-preview`. Java 22–24 are not supported with the commands below,
  because preview features only work with the exact JDK version they belong to.
- No external libraries. Only the repository's own `util` module (`Point`, `Direction`, `Year`, `Stopwatch`) is used.

With [SDKMAN!](https://sdkman.io), run `sdk env install` from the repository root to install and select the Java 25
version from `.sdkmanrc`. After that, `sdk env` is enough.

## Running

Place `input.txt` in this directory and run `Day10.main()`.

To run the example instead, place it in `input-test.txt` and replace `readInput()` with `readTestInput()` in
`main()`. The example gives `48384` for part 1 and `11424` for part 2.

### Without IntelliJ

Run these commands from the **repository root**, because the input is resolved as `2026/src/day10/input.txt`.

With JDK 25+:

```shell
javac -d out/cli util/src/util/*.java 2026/src/config/Year2026.java 2026/src/day10/Day10.java
java -cp out/cli day10.Day10
```

With JDK 21:

```shell
javac --release 21 --enable-preview -d out/cli util/src/util/*.java 2026/src/config/Year2026.java 2026/src/day10/Day10.java
java --enable-preview -cp out/cli day10.Day10
```

`out/` is gitignored, so the compiled classes are never committed.

> **Getting `Error: Main method not found in class day10.Day10`?**
>
> ```
> Error: Main method not found in class day10.Day10, please define the main method as:
>    public static void main(String[] args)
> or a JavaFX application class must extend javafx.application.Application
> ```
>
> The code uses the Java 25 `static void main()`, but it is being run on an older Java runtime. Check the version
> with `java -version`, and make sure both `javac` and `java` (or the run configuration in your IDE) use Java 25.
> Or use the Java 21 instructions above, which work with `--enable-preview` on JDK 21.
