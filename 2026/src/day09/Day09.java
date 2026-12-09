package day09;

import config.Year2026;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import util.Direction;
import util.Point;

public class Day09 extends Year2026 {

    public static void main(String[] args) throws IOException {

        var d = new Day09();

        var lines = d.readTestInput();

        d.solvePart1(lines);
    }


    @Override
    public void solvePart1(final List<String> lines) {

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

        boolean enriched = true;
        while (enriched) {
            enriched = false;

            for (int y = 0; y < lines.size(); y++) {
                var line = lines.get(y).split("");
                for (int x = 0; x < line.length; x++) {
                    var ch = line[x];

                    if (ch.equalsIgnoreCase("#")) {
                        continue;
                    }

                    Point current = new Point(x, y);

                    if(board.containsKey(current)){
                        continue;
                    }

                    // First corners


                    // Then if we can connect
                    var above = Stream.of("|", "F", "7")
                            .anyMatch(nb -> nb.equalsIgnoreCase(getCharAt(current.moveDirection(Direction.UP), board, lines)));

                    var right = Stream.of("-", "J", "7")
                            .anyMatch(nb -> nb.equalsIgnoreCase(getCharAt(current.moveDirection(Direction.RIGHT), board, lines)));

                    var left = Stream.of("-", "F", "L")
                            .anyMatch(nb -> nb.equalsIgnoreCase(getCharAt(current.moveDirection(Direction.LEFT), board, lines)));

                    var below = Stream.of("|", "L", "J")
                            .anyMatch(nb -> nb.equalsIgnoreCase(getCharAt(current.moveDirection(Direction.DOWN), board, lines)));

                    var poss = Stream.of(above, right, left, below)
                            .filter(b -> b)
                            .count();

                    // Too many or few possibilities for connections
                    if (poss != 2) {
                        continue;
                    }

                    if (above && right) {
                        board.put(current, "L");
                    }
                    if (above && below) {
                        board.put(current, "|");
                    }
                    if (above && left) {
                        board.put(current, "J");
                    }
                    if (right && below) {
                        board.put(current, "F");
                    }
                    if (right && left) {
                        board.put(current, "-");
                    }
                    if (below && left) {
                        board.put(current, "7");
                    }

                    enriched = true;

                }

            }

            System.out.println("done");
        }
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

        if (point.y() < 0 || point.y() >= lines.size() - 1) {
            return "#";
        }

        return lines.get((int) point.y()).split("")[(int) point.x()];
    }
}
