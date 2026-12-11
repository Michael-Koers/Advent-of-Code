package day09;

import config.Year2026;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import util.Direction;
import util.Point;

public class Day09 extends Year2026 {

    static void main() throws IOException {

        var d = new Day09();

        var lines = d.readInput();

        d.solvePart1(lines);
    }


    @Override
    public void solvePart1(final List<String> lines) {

        Map<Point, String> board = parseBoard(lines);

        boolean enriched = true;
        while (enriched) {
            enriched = false;

            for (int y = 0; y < lines.size(); y++) {
                var line = lines.get(y).split("");
                for (int x = 0; x < line.length; x++) {

                    var current = new Point(x, y);

                    if (board.containsKey(current)) {
                        continue;
                    }

                    if (getCharAt(current, board, lines).equalsIgnoreCase("#")) {
                        continue;
                    }

                    var possibilities = getPossibleShapes(current, board, lines);

                    if (possibilities.size() == 1) {
                        board.put(current, possibilities.getFirst());
                        enriched = true;
                    }
                }
            }
//            printBoard(lines, board);
        }

        long cost = calculatePrintCost(board);

        System.out.printf("Final print cost: %d%n", cost);
    }

    private long calculatePrintCost(Map<Point, String> board) {
        return board.entrySet().stream()
                .filter(e -> !e.getValue().equalsIgnoreCase("#"))
                .mapToLong(e -> {
                    var cost = getPrintCost(e.getValue());
                    var factor = getPositionFactor(e.getKey());

                    return cost * factor;
                })
                .sum();

    }

    private long getPositionFactor(Point point) {
        return 1 + point.y() + (point.x() * 1000L);
    }

    private List<String> getPossibleShapes(Point current, Map<Point, String> board, List<String> lines) {
        List<String> shapes = new ArrayList<>(
                List.of("|", "-", "F", "7", "L", "J")
        );

        List<String> possible = new ArrayList<>();

        for (String shape : shapes) {

            boolean valid = true;

            // We check all neighbours, because if the neighbour to our LEFT is, for example,
            // a "-", we must(?) try to connect to it.
            for (Direction direction : List.of(Direction.UP, Direction.RIGHT, Direction.DOWN, Direction.LEFT)) {

                Point neighbour = current.moveDirection(direction);

                // Check if current tile can connect to neighbour
                boolean canCurrentConnect = hasConnection(shape, direction);

                // Check if neighbour can connect back to us
                String neighbourShape = getCharAt(neighbour, board, lines);

                if (neighbourShape.equals(".")) {
                    // Unknown neighbour: connection must be possible, but not required
                    if (canCurrentConnect && !canConnect(neighbourShape, direction.opposite())) {
                        // break because shape doesn't fit, it breaks one of the rules
                        valid = false;
                        break;
                    }
                } else {
                    // Known neighbour: connections must match exactly.
                    if (canCurrentConnect != hasConnection(neighbourShape, direction.opposite())) {
                        // break because shape doesn't fit, it breaks one of the rules
                        valid = false;
                        break;
                    }
                }
            }

            if (valid) {
                possible.add(shape);
            }
        }

        return possible;
    }

    private boolean canConnect(String tile, Direction direction) {
        if (tile.equals(".")) {
            return true;
        }

        if (tile.equals("#")) {
            return false;
        }

        return hasConnection(tile, direction);
    }


    private static Map<Point, String> parseBoard(List<String> lines) {
        Map<Point, String> board = new HashMap<>();
        for (int y = 0; y < lines.size(); y++) {
            var line = lines.get(y).split("");
            for (int x = 0; x < line.length; x++) {

                var ch = line[x];

                if (ch.equalsIgnoreCase(".")) {
                    continue;
                }

                board.put(new Point(x, y), ch);
            }
        }

        return board;
    }

    private void printBoard(List<String> map, Map<Point, String> board) {
        for (int y = 0; y < map.size(); y++) {
            for (int x = 0; x < map.get(y).split("").length; x++) {
                System.out.print(board.getOrDefault(new Point(x, y), "."));
            }
            System.out.println();
        }

        System.out.println();
        System.out.println();
    }

    int getPrintCost(String shape) {
        return switch (shape) {
            case "|" -> 2;
            case "-" -> 3;
            case "F" -> 5;
            case "7" -> 7;
            case "L" -> 11;
            case "J" -> 13;
            default -> throw new IllegalArgumentException("Shape '%s' is unknown".formatted(shape));
        };
    }

    @Override
    public void solvePart2(final List<String> lines) {

    }

    String getCharAt(Point point, Map<Point, String> board, List<String> lines) {
        if (board.containsKey(point)) {
            return board.get(point);
        }

        if (point.x() < 0 || point.x() >= lines.getFirst().split("").length) {
            return "#";
        }

        if (point.y() < 0 || point.y() >= lines.size()) {
            return "#";
        }

        return lines.get((int) point.y()).split("")[(int) point.x()];
    }

    boolean hasConnection(String tile, Direction direction) {
        return switch (tile) {
            case "|" -> direction == Direction.UP
                    || direction == Direction.DOWN;

            case "-" -> direction == Direction.LEFT
                    || direction == Direction.RIGHT;

            case "F" -> direction == Direction.RIGHT
                    || direction == Direction.DOWN;

            case "7" -> direction == Direction.LEFT
                    || direction == Direction.DOWN;

            case "L" -> direction == Direction.UP
                    || direction == Direction.RIGHT;

            case "J" -> direction == Direction.UP
                    || direction == Direction.LEFT;

            default -> false;
        };
    }
}
