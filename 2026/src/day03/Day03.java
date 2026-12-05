package day03;

import config.Year2026;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import util.Point;

public class Day03 extends Year2026 {

    public static void main(String[] args) throws IOException {

        var d = new Day03();

        var input = d.readTestInput()  ;

        d.solvePart1(input);
        d.solvePart2(input);

    }

    @Override
    public void solvePart1(final List<String> lines) {

        Set<Point> trees = new HashSet<>();

        for (int y = 0; y < lines.size(); y++) {
            String line = lines.get(y);

            for (int x = 0; x < line.split("").length; x++) {
                String pos = line.split("")[x];

                if (pos.equalsIgnoreCase("#")) {
                    trees.add(new Point(x, y));
                }

            }
        }

        int maxSize = Math.min(lines.size(), lines.getFirst().length());
        long totalSquares = 0;
        // from this POV, we are always top left tree
        for (final Point tree : trees) {


            for (int i = 1; i < maxSize; i++) {

                boolean topRight = trees.contains(new Point(tree.x(), tree.y() + i));
                boolean bottomLeft = trees.contains(new Point(tree.x() + i, tree.y()));
                boolean bottomRight = trees.contains(new Point(tree.x() + i, tree.y() + i));

                if (topRight && bottomLeft && bottomRight) {
                    totalSquares++;
                }
            }
        }

        System.out.println("Total squares: " + totalSquares);
    }

    @Override
    public void solvePart2(final List<String> lines) {
        Set<Point> trees = new HashSet<>();

        for (int y = 0; y < lines.size(); y++) {
            String line = lines.get(y);

            for (int x = 0; x < line.split("").length; x++) {
                String pos = line.split("")[x];

                if (pos.equalsIgnoreCase("#")) {
                    trees.add(new Point(x, y));
                }

            }
        }

        int maxSize = Math.min(lines.size(), lines.getFirst().length());
        long squareSquares = 0;
        long tiltedSquares = 0;

        // from this POV, we are always top left tree
        // Count non-rotated first!!
        for (final Point tree : trees) {


            for (int i = 1; i < maxSize; i++) {

                boolean topRight = trees.contains(new Point(tree.x(), tree.y() + i));
                boolean bottomLeft = trees.contains(new Point(tree.x() + i, tree.y()));
                boolean bottomRight = trees.contains(new Point(tree.x() + i, tree.y() + i));

                if (topRight && bottomLeft && bottomRight) {
                    squareSquares++;
                }
            }
        }

        // Count rotated squares
        for (final Point tree : trees) {

            for (final Point other : trees) {

                if (tree.equals(other)) {
                    continue;
                }

                // Dont count regulare squares, or squares back the grid, ony "forward"
                if(other.x() < tree.x() || other.y() < tree.y()) {
                    continue;
                }

                Point diff = tree.difference(other);

                // Check if the other two points exist
                Point thirdPoint = tree.moveDistance(new Point(-diff.y(), diff.x()));
                Point fourthPoint = other.moveDistance(new Point(-diff.y(), diff.x()));

                if (trees.contains(thirdPoint) && trees.contains(fourthPoint)) {
                    tiltedSquares++;
                }
            }

        }

        System.out.println("Square: " + squareSquares + ", tilted: " + tiltedSquares + ", total: " + (squareSquares + tiltedSquares));
    }
}
