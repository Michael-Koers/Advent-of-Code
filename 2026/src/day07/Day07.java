package day07;

import config.Year2026;
import util.Point;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Day07 extends Year2026 {

    Map<String, Point> cache = new HashMap<>();
    Map<String, String> indexed = new HashMap<>();

    static void main() throws IOException {
        var d = new Day07();

        var lines = d.readTestInput();

//        d.solvePart1(lines);
        d.solvePart2(lines);
    }

    @Override
    public void solvePart1(List<String> lines) {

        indexed = indexLines(lines);

        var result = findCoords("SHOVEL");

        System.out.printf("SHOVEL is at %s%n", result);
    }

    private Point findCoords(String start) {

        if (cache.containsKey(start)) {
            return cache.get(start);
        }
        // at, from, between
        String instruction = indexed.get(start);

        Point pos;
        if (instruction.contains("between")) {
            var parts = instruction.split("between")[1].split("and");
            var point1 = parts[0].trim();
            var point2 = parts[1].trim();

            var c1 = findCoords(point1);
            var c2 = findCoords(point2);

            pos = new Point((c1.x() + c2.x()) / 2, (c1.y() + c2.y()) / 2);


        } else if (instruction.contains("at")) {
            var parts = instruction.split("at")[1].split(",");
            var x = Long.parseLong(parts[0].trim());
            var y = Long.parseLong(parts[1].trim());

            pos = new Point(x, y);
        } else if (instruction.contains("from")) {
            var parts = instruction.split("from");
            var from = parts[1].trim();
            var offset = parts[0].split("is")[1].trim().split(",");

            var xOffset = Long.parseLong(offset[0]);
            var yOffset = Long.parseLong(offset[1]);

            var other = findCoords(from);

            pos = new Point(other.x() + xOffset, other.y() + yOffset);
        } else {
            throw new UnsupportedOperationException("Instruction: [%s] is not supported".formatted(instruction));
        }

        cache.put(start, pos);
        return pos;
    }

    private Map<String, String> indexLines(List<String> lines) {

        var indexed = new HashMap<String, String>();

        for (String line : lines) {
            indexed.put(line.split("is")[0].trim(), line);
        }

        return indexed;
    }

    @Override
    public void solvePart2(List<String> lines) {
        indexed = indexLines(lines);

        var result = findCoords("X");

        System.out.println();
    }

}
