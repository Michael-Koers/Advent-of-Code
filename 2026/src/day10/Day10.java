package day10;

import config.Year2026;
import util.Direction;
import util.Point;

import java.io.IOException;
import java.util.*;

public class Day10 extends Year2026 {

    static void main() throws IOException {

        var d = new Day10();

        List<String> lines = d.readTestInput();

        // Simple fix by making String.isBlank recognize final region
        lines.addLast("");

//        d.solvePart1(lines);
        d.solvePart2(lines);
    }

    @Override
    public void solvePart1(List<String> lines) {

        var regions = parseRegions(lines);
        long result = 1L;

        for (List<String> region : regions) {

            Deque<Point> starts = new ArrayDeque<>(findRobots(region));
            long count = 0L;

            pathFind:
            for (Point start : starts) {

                Deque<Path> paths = new ArrayDeque<>();
                paths.add(new Path(start, new HashSet<>()));

                while (!paths.isEmpty()) {

                    var path = paths.removeFirst();

                    for (Direction d : List.of(Direction.UP, Direction.LEFT, Direction.RIGHT, Direction.DOWN)) {

                        var next = path.current().moveDirection(d);

                        // prevent backtracking
                        if (path.path().contains(next)) continue;

                        String tile = findTileOccupant(next, region);

                        switch (tile) {
                            case "#":
                                continue;
                            case "S":
                                count += path.path().size() + 1;
                                continue pathFind;
                            case ".":
                                var newPath = new HashSet<>(path.path());
                                newPath.add(path.current());
                                paths.addLast(new Path(next, newPath));
                        }
                    }
                }


            }

            result = result * count;

            System.out.printf("region: %d%n", count);
        }

        System.out.printf("Part 1: %s%n", result);
    }

    @Override
    public void solvePart2(List<String> lines) {
        long result = 1L;
        var regions = parseRegions(lines);

        for (List<String> region : regions) {
            long cost = findMinimumInstructions(region);
            result *= cost;
        }

        System.out.printf("Part 2: %s%n", result);
    }

    private long findMinimumInstructions(List<String> region) {

        State start = new State(findRobots(region).stream().toList());

        // Number of instructions required to reach each state.
        var shelterDistances = calculateShelterDistances(region);

        // Queue that sorts by best heuristic
        PriorityQueue<SearchNode> queue = new PriorityQueue<>(
                Comparator.comparingInt(SearchNode::priority)
        );
        queue.add(new SearchNode(start, 0, heuristic(start, shelterDistances)));

        Map<State, Integer> distances = new HashMap<>();
        distances.put(start, 0);

        while (!queue.isEmpty()) {

            SearchNode current = queue.poll();
            int distance = distances.get(current.state());

            if (isGoal(current.state(), region)) {
                return distance;
            }

            for (Direction direction : Direction.cardinal()) {
                var next = broadcastMove(current.state(), direction, region);
                int nextCost = current.cost() + 1;

                // If we know a faster path, stop this branch
                if (nextCost >= distances.getOrDefault(next, Integer.MAX_VALUE)) {
                    continue;
                }

                distances.put(next, nextCost);
                int estimate = heuristic(next, shelterDistances);
                queue.add(new SearchNode(next, nextCost, estimate));
            }
        }

        // If we get here, it means all of our robots never simultaneously hit Shelter
        throw new IllegalStateException("No solution found");
    }

    private State broadcastMove(State state, Direction direction, List<String> region) {

        List<Point> newRobots = new ArrayList<>();

        for (Point robot : state.robots()) {

            Point next = robot.moveDirection(direction);
            String tile = findTileOccupant(next, region);

            if (tile.equalsIgnoreCase("#")) {
                // Hit wall, dont move
                newRobots.add(robot);
            } else {
                // Hit nothing, we can move
                newRobots.add(next);
            }
        }
        return new State(newRobots);
    }

    /**
     * Checks whether all robots are currently standing on top of a shelter
     *
     * @param state  Current state of all robots
     * @param region The region we are currently exploring
     * @return True if all robots are sheltered
     */
    private boolean isGoal(State state, List<String> region) {
        for (Point robot : state.robots()) {
            if (!findTileOccupant(robot, region).equalsIgnoreCase("S")) {
                return false;
            }
        }

        return true;
    }

    private List<List<String>> parseRegions(List<String> lines) {
        List<String> region = new ArrayList<>();
        List<List<String>> regions = new ArrayList<>();

        for (String line : lines) {
            if (line.isBlank()) {
                regions.add(new ArrayList<>(region));
                region.clear();
            } else {
                region.add(line);
            }
        }
        return regions;
    }

    /**
     * Use bfs to precalculate distance from tile to shelter
     *
     * @param region Current region we are exploring
     * @return Map of all points in region and their distance to the shelter
     */
    private Map<Point, Integer> calculateShelterDistances(List<String> region) {
        List<Point> shelters = findShelters(region);

        Deque<Point> queue = new ArrayDeque<>(shelters);
        Map<Point, Integer> distances = new HashMap<>();
        shelters.forEach(s -> distances.put(s, 0));

        while (!queue.isEmpty()) {
            Point current = queue.removeFirst();
            int distance = distances.get(current);

            Direction.cardinal()
                    .stream()
                    .map(current::moveDirection)
                    .filter(next -> !findTileOccupant(next, region).equalsIgnoreCase("#"))
                    .filter(next -> !distances.containsKey(next))
                    .forEach(next -> {
                        distances.put(next, distance + 1);
                        queue.addLast(next);
                    });
        }

        return distances;
    }

    private int heuristic(State state, Map<Point, Integer> shelterDistances) {
        int maximumDistance = 0;

        for (Point robot : state.robots()) {
            int distance = shelterDistances.getOrDefault(robot, Integer.MAX_VALUE);

            if (distance == Integer.MAX_VALUE) {
                return Integer.MAX_VALUE;
            }

            maximumDistance = Math.max(maximumDistance, distance);
        }

        return maximumDistance;
    }

    /**
     * Finds what kind of object is occupying the given position
     *
     * @param position Position you are querying
     * @param region   Current region you are exploring
     * @return Return String representation of the object on current position
     */
    private String findTileOccupant(Point position, List<String> region) {
        return String.valueOf(region.get((int) position.y()).charAt((int) position.x()));
    }

    private List<Point> findRobots(List<String> region) {
        var result = new ArrayList<Point>();

        // All robots start in the top left
        var startLine = region.get(1).split("");

        for (int x = 0; x < startLine.length; x++) {
            if (!startLine[x].equalsIgnoreCase("@")) {
                continue;
            }
            result.add(new Point(x, 1));
        }
        return result;
    }

    private List<Point> findShelters(List<String> region) {
        var result = new ArrayList<Point>();

        // All shelters are at the bottom to last row
        int shelterRow = region.size() - 2;

        var startLine = region.get(shelterRow).split("");

        for (int x = 0; x < startLine.length; x++) {
            if (!startLine[x].equalsIgnoreCase("S")) {
                continue;
            }
            result.add(new Point(x, shelterRow));
        }
        return result;
    }


}

record Path(Point current, Set<Point> path) {
}

record State(List<Point> robots) {
    State {
        robots = List.copyOf(robots);
    }
}

record SearchNode(State state, int cost, int estimate) {
    int priority() {
        return cost + estimate;
    }
}
