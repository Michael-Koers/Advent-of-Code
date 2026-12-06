package day06;

import config.Year2026;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;

public class Day06 extends Year2026 {

    public static void main(String[] args) throws IOException {
        var d = new Day06();

        var input = d.readInput();

        d.solve(input);
//        d.solvePart2(input);
    }

    @Override
    public void solvePart1(final List<String> lines) {

        long result = findEccentricity(parse(lines));
        System.out.println(result);
    }

    private Map<String, List<String>> parse(final List<String> lines) {
        Map<String, List<String>> nodes = new HashMap<>();

        for (final String line : lines) {
            var part = line.split("-");
            var src = part[0];
            var dest = Arrays.stream(part[1].split(",")).toList();

            var neighbors = nodes.getOrDefault(src, new ArrayList<>());
            neighbors.addAll(dest);
            nodes.put(src, neighbors);

            for (final String d : dest) {
                var other = nodes.getOrDefault(d, new ArrayList<>());
                other.add(src);
                nodes.put(d, other);
            }
        }

        return nodes;
    }

    private long findEccentricity(final Map<String, List<String>> grid) {
        long best = Long.MAX_VALUE;
        long id = 0L;

        for (final Map.Entry<String, List<String>> start : grid.entrySet()) {

            Deque<String> queue = new ArrayDeque<>();
            queue.add(start.getKey());

            Map<String, Integer> shortestPaths = new HashMap<>();
            shortestPaths.put(start.getKey(), 0);

            long max = 0L;

            while (!queue.isEmpty()) {

                var current = queue.poll();
                var dist = shortestPaths.get(current);
                max = dist;

                if(dist >= best) {
                    break;
                }

                for (final String next : grid.get(current)) {

                    if (!shortestPaths.containsKey(next)) {
                        shortestPaths.put(next, dist + 1);
                        queue.add(next);
                    }
                }
            }

            if (max < best) {
                best = max;
                id = Long.parseLong(start.getKey());
            }
        }

        return id;
    }


    @Override
    public void solvePart2(final List<String> lines) {
    }

}
