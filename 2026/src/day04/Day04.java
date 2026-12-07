package day04;

import config.Year2026;

import java.io.IOException;
import java.util.List;

public class Day04 extends Year2026 {

    static void main() throws IOException {

        var d = new Day04();

        var lines = d.readInput();

        d.solve(lines);
        d.solvePart1(lines);
        d.solvePart2(lines);
    }


    @Override
    public void solvePart1(List<String> lines) {

        long cost = 0;

        for (String line : lines) {
            var c = minimumInstruction(line);
            cost += c;
//            System.out.printf("'%s' shortest cost: %d%n", line, c);
        }

        System.out.printf("Total cost: %d%n", cost);
    }

    @Override
    public void solvePart2(List<String> lines) {

        var bigLine = lines.stream().reduce(String::concat).get();

        long cost = minimumInstruction(bigLine);

        System.out.printf("Total cost: %d%n", cost);
    }

    private int minimumInstruction(String barcode) {

        if (barcode.chars().allMatch(c -> c == '?')) {
            return 1;
        }

        int barcodeLength = barcode.length();

        for (int length = 1; length < barcodeLength; length++) {

            char[] pattern = new char[length];
            boolean valid = true;

            for (int i = 0; i < barcodeLength; i++) {
                char current = barcode.charAt(i);

                if (current == '?') {
                    continue;
                }

                // If barcode is longer than pattern, we need to find its location in the pattern
                int index = i % length;

                // If pattern still empty at this index, it means pattern doesn't break yet, insert character
                // required to keep pattern going.
                if (pattern[index] == 0) {
                    pattern[index] = current;
                } else if (pattern[index] != current) {
                    valid = false;
                    break;
                }

            }

            if (valid) {
                return length;
            }
        }
        return barcodeLength;
    }
}
