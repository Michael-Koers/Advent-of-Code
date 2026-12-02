package day02;

import config.Year2026;

import java.io.IOException;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Day02 extends Year2026 {

    public static String pattern = "roygbv";

    static void main() throws IOException {

        var d = new Day02();

        var lines = d.readInput();

        d.solvePart1(lines);
//        d.solvePart2(lines);
    }

    @Override
    public void solvePart1(List<String> lines) {
        int curr = 0;
        int distance = 0;
        String instructions = lines.getFirst();

        for (String instr : instructions.split("")) {

            int next = pattern.indexOf(instr);

            distance += calculateDistance(instr.toCharArray()[0], curr);
            curr = next;

        }
        System.out.printf("Pattern: '%s', total distance: %d%n", lines.getFirst(), distance);
    }

    @Override
    public void solvePart2(List<String> lines) {
        String instructions = lines.getFirst();

        Map<Character, Integer> counts = new HashMap<>();

        int curr = 0;
        int distance = 0;

        // Frick the pattern, just count how often each instruction happens
        for (char i : instructions.toCharArray()) {
            counts.put(i, counts.getOrDefault(i, 0) + 1);
        }

        while (!counts.isEmpty()) {
            final var currCopy = curr;

            // Find the furthest available waypoint
            var next = counts.entrySet().stream()
                    .max(Comparator.comparing(c -> calculateDistance(c.getKey(), currCopy)))
                    .map(Map.Entry::getKey).get();

            var count = counts.get(next);
            var nextPos = pattern.indexOf(next);
            counts.remove(next);

            // Add the distance to travel to it + from there we loop to itself, so with the remaining steps (count - 1)
            // we traverse the entire pattern over and over again
            int traversed = calculateDistance(next, curr) + (pattern.length() * (count - 1));
            distance += traversed;

            curr = nextPos;
        }

        System.out.printf("Pattern: '%s', total distance: %d%n", instructions, distance);

    }

    public int calculateDistance(Character c, int curr) {
        var next = pattern.indexOf(c);

        // By doing pattern.length + next - curr we don't need logic for <=, >= or == between next / curr
        var traversed = (pattern.length() + next - curr) % pattern.length();

        // If we made a full loop (traversed == 0), then count entire pattern length
        return traversed == 0 ? pattern.length() : traversed;
    }
}
