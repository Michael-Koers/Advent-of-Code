package day10;

import config.Year2026;
import util.Direction;
import util.Point;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

public class Day10 extends Year2026 {

    static void main(String[] args) throws IOException {
        var day = new Day10();
        day.solve(day.readInput());
    }

    /**
     * Challenge: Every robot walks to its nearest shelter on its own.
     * The answer is the product of the total number of steps per region.
     */
    @Override
    public void solvePart1(List<String> lines) {

        long result = Region.parseAll(lines).stream()
                .mapToLong(Region::totalStepsToShelter)
                .reduce(1L, Math::multiplyExact);

        System.out.printf("Part 1: %d%n", result);
    }

    /**
     * Challenge: All robots in a region receive the same instruction at the same time.
     * The answer is the product of the fewest instructions needed per region for all robots to reach a shelter.
     */
    @Override
    public void solvePart2(List<String> lines) {

        long result = Region.parseAll(lines).stream()
                .mapToLong(Region::fewestBroadcastInstructions)
                .reduce(1L, Math::multiplyExact);

        System.out.printf("Part 2: %d%n", result);
    }
}

final class Region {

    private static final char WALL = '#';
    private static final char ROBOT = '@';
    private static final char SHELTER = 'S';

    private final List<String> grid;
    private final List<Point> robots;
    private final Map<Point, Integer> stepsToShelter;

    private Region(List<String> grid) {
        this.grid = grid;
        this.robots = positionsOf(ROBOT);
        // Use BFS to count total steps from all robots to their shelter
        // This is the solution for part 1, and an important heuristic for part 2 (A*)
        this.stepsToShelter = stepsToNearestShelter();

        // Robots can never leave the area they start in, so checking their start positions is enough
        if (!stepsToShelter.keySet().containsAll(robots)) {
            throw new IllegalArgumentException("Not every robot can reach a shelter");
        }
    }

    static List<Region> parseAll(List<String> lines) {
        return Arrays.stream(String.join("\n", lines).split("\n\n"))
                .map(block -> new Region(block.lines().toList()))
                .toList();
    }

    /**
     * @return the total number of steps all robots have to take to reach a shelter
     */
    long totalStepsToShelter() {
        return robots.stream()
                .mapToLong(stepsToShelter::get)
                .sum();
    }

    /**
     * Use A* search to find the fewest number of broadcast instructions needed for all robots to reach a shelter.
     *
     * @return the fewest number of broadcast instructions needed for all robots to reach a shelter
     */
    long fewestBroadcastInstructions() {
        var start = new State(robots);
        Map<State, Integer> fewestInstructions = new HashMap<>(Map.of(start, 0));

        var queue = new PriorityQueue<>(Comparator.comparingInt(Attempt::priority));
        queue.add(new Attempt(start, 0, estimateRemaining(start)));

        while (!queue.isEmpty()) {
            var attempt = queue.poll();

            // If the estimate is 0, all robots are sheltered, and we can return the number of instructions taken to reach this state.
            if (attempt.estimate() == 0) {
                return attempt.instructions();
            }

            // If we have already found a way to reach this state with fewer instructions, skip it.
            if (attempt.instructions() > fewestInstructions.get(attempt.state())) {
                continue;
            }

            // Try moving all robots in each of the four cardinal directions.
            for (Direction direction : Direction.cardinal()) {
                var next = broadcast(attempt.state(), direction);
                int instructions = attempt.instructions() + 1;

                if (instructions < fewestInstructions.getOrDefault(next, Integer.MAX_VALUE)) {
                    fewestInstructions.put(next, instructions);
                    queue.add(new Attempt(next, instructions, estimateRemaining(next)));
                }
            }
        }

        throw new IllegalStateException("Robots can never be sheltered at the same time");
    }

    /**
     * The robot furthest away from a shelter needs at least that many instructions,
     * which makes this an admissible heuristic. It is 0 only when every robot is sheltered.
     */
    private int estimateRemaining(State state) {
        return state.robots().stream()
                .mapToInt(stepsToShelter::get)
                .max()
                .orElse(0);
    }

    /**
     * Move every robot in the given direction, unless it would hit a wall.
     *
     * @param state     the current state of all robots
     * @param direction the direction to move the robots
     * @return the new state after moving the robots
     */
    private State broadcast(State state, Direction direction) {
        return new State(state.robots().stream()
                                 .map(robot -> move(robot, direction))
                                 .toList());
    }

    /**
     * Move a single robot in the given direction, unless it would hit a wall.
     *
     * @param robot     the current position of the robot
     * @param direction the direction to move the robot
     * @return the new position of the robot after moving, or the same position if it would hit a wall
     */
    private Point move(Point robot, Direction direction) {
        Point next = robot.moveDirection(direction);
        return isWall(next) ? robot : next;
    }

    /**
     * Use BFS to find the number of steps from every position in the grid to the nearest shelter.
     *
     * @return a map of positions with the number of steps to the nearest shelter
     */
    private Map<Point, Integer> stepsToNearestShelter() {
        List<Point> shelters = positionsOf(SHELTER);

        Map<Point, Integer> steps = new HashMap<>();
        shelters.forEach(shelter -> steps.put(shelter, 0));
        Deque<Point> queue = new ArrayDeque<>(shelters);

        while (!queue.isEmpty()) {
            Point current = queue.poll();

            for (Direction direction : Direction.cardinal()) {
                Point next = current.moveDirection(direction);

                if (!isWall(next) && !steps.containsKey(next)) {
                    steps.put(next, steps.get(current) + 1);
                    queue.add(next);
                }
            }
        }

        return steps;
    }

    /**
     * Find all positions of the given tile in the grid.
     *
     * @param tile the tile to search for
     * @return a list of points where the tile is located
     */
    private List<Point> positionsOf(char tile) {
        List<Point> positions = new ArrayList<>();

        for (int y = 0; y < grid.size(); y++) {
            for (int x = 0; x < grid.get(y).length(); x++) {
                if (grid.get(y).charAt(x) == tile) {
                    positions.add(new Point(x, y));
                }
            }
        }

        return positions;
    }

    /**
     * Check if the given position is a wall in the grid.
     *
     * @param position the position to check
     * @return true if the position is a wall, false otherwise
     */
    private boolean isWall(Point position) {
        return grid.get((int) position.y()).charAt((int) position.x()) == WALL;
    }
}

/**
 * A state in the A* search tree, representing the positions of all robots.
 *
 * @param robots the positions of all robots in the region
 */
record State(List<Point> robots) {
    State {
        robots = List.copyOf(robots);
    }
}

/**
 * Represents a node in the A* search tree, priority is used as the heuristic for the search.
 *
 * @param state        the current state of all robots
 * @param instructions the number of instructions taken to reach this state
 * @param estimate     the estimated number of instructions remaining to shelter all robots (used as a heuristic for A*)
 */
record Attempt(State state, int instructions, int estimate) {
    int priority() {
        return instructions + estimate;
    }
}
