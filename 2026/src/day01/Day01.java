package day01;

import config.Year2026;

import java.io.IOException;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Day01 extends Year2026 {

    public static void main(String[] args) throws IOException {

        var d = new Day01();

        var lines = d.readInput();

        d.solvePart1(lines);
        d.solvePart2(lines);
    }

    @Override
    public void solvePart1(List<String> lines) {
        Map<Long, Long> gizmos = new HashMap<>();

        for (String line : lines) {
            var number = Long.parseLong(line);
            gizmos.put(number, gizmos.getOrDefault(number, 0L) + 1);

        }

        var sorted = gizmos.entrySet()
                .stream()
                .sorted(Comparator.comparingLong((Map.Entry<Long, Long> e) -> e.getValue()).reversed())
                .limit(3)
                .map(Map.Entry::getKey)
                .toList();

        long result = sorted.stream().reduce(1L, (l,r) -> l * r);
        System.out.println(result);
    }

    @Override
    public void solvePart2(List<String> lines) {

        Map<Long, Long> gizmos = new HashMap<>();

        for (String line : lines) {
            var number = Long.parseLong(line);
            gizmos.put(number, gizmos.getOrDefault(number, 0L) + 1);

        }

        var sorted = gizmos.entrySet()
                .stream()
                .sorted(Comparator.comparingLong(Map.Entry::getValue))
                .limit(3)
                .map(Map.Entry::getKey)
                .toList();

        long result = sorted.stream().reduce(1L, (l,r) -> l * r);
        System.out.println(result);

    }
}
