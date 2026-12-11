package day11;

import config.Year2026;

import java.io.IOException;
import java.util.List;

public class Day11 extends Year2026 {

    static void main() throws IOException {
        var d = new Day11();

        List<String> lines = d.readInput();

        d.solvePart1(lines);
        d.solvePart2(lines);
    }

    @Override
    public void solvePart1(List<String> lines) {
        long acc = 2026L;

        for (String line : lines) {
            var instruction = parseInstruction(line);
            acc = applyInstruction(acc, instruction);
        }

        System.out.println(acc);
    }

    private long applyInstruction(long acc, Instruction instr) {
        if (!instr.meetsCondition(acc)) {
            return acc;
        }

        boolean accFirstArg = instr.firstArg().equalsIgnoreCase("acc");
        return switch (instr.op()) {
            case ADD -> accFirstArg ? acc + Long.parseLong(instr.secondArg()) : Long.parseLong(instr.firstArg()) + acc;
            case SUB -> accFirstArg ? acc - Long.parseLong(instr.secondArg()) : Long.parseLong(instr.firstArg()) - acc;
        };
    }

    private static Instruction parseInstruction(String line) {
        var parts = line.split(" ");

        var op = parts[3].equalsIgnoreCase("+") ? Operation.ADD : Operation.SUB;

        // there is IF-condition
        boolean condition = parts.length > 5;
        boolean greaterThan = false;
        long other = 0L;
        if (condition) {
            greaterThan = parts[7].equalsIgnoreCase(">");
            other = Long.parseLong(parts[8]);
        }

        return new Instruction(op, parts[2], parts[4], condition, greaterThan, other);
    }

    @Override
    public void solvePart2(List<String> lines) {

    }
}

record Instruction(Operation op, String firstArg, String secondArg, boolean hasCondition, boolean greaterThan,
                   Long compareTo) {

    boolean meetsCondition(long acc) {
        if (!hasCondition) return true;

        if (greaterThan) {
            return acc > compareTo;
        } else {
            return acc < compareTo;
        }
    }
}

enum Operation {
    ADD,
    SUB
}