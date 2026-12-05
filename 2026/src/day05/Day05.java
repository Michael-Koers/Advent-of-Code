package day05;

import config.Year2026;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Day05 extends Year2026 {

    // Test
//    List<String> globalInstructions = List.of("9", "*9", "/2", "1->9", "oct", "bksp");
    // Real
    List<String> globalInstructions = List.of("1", "*6", "8", "0->5", "/3", "oct", "bksp", "1->9", "*7");

    public static void main(String[] args) throws IOException {
        var d = new Day05();

        var input = d.readTestInput();

//        d.solvePart1(input);
        d.solvePart2(input);
    }


    @Override
    public void solvePart1(final List<String> lines) {

        Set<Long> uniq = new HashSet<>();
        uniq.add(0L);
        String value = "0";
        int appliedInstructions = 0;

        List<String> validInstructions = globalInstructions.stream().filter(s -> isValid(value, s)).toList();

        for (final String validInstruction : validInstructions) {
            traverseByDepth(uniq, value, validInstruction, appliedInstructions);
        }

        long result = uniq.stream().mapToLong(Long::longValue).sum();
        System.out.println("Final result(%d): %d".formatted(uniq.size(), result));
    }

    @Override
    public void solvePart2(final List<String> lines) {

        Set<Long> uniq = new HashSet<>();
        uniq.add(0L);
        String value = "0";

        List<String> validInstructions = globalInstructions.stream().filter(s -> isValid(value, s)).toList();

        for (final String validInstruction : validInstructions) {
            traverseByLength(uniq, value, validInstruction);
        }

        long result = uniq.stream().mapToLong(Long::longValue).sum();
        System.out.println("Final result(%d): %d".formatted(uniq.size(), result));
    }

    void traverseByLength(Set<Long> uniq, String value, String instruction) {
        // apply the instruction
        String newValue = applyInstruction(value, instruction);

        if(newValue.length() > 4){
            return;
        }
        if(uniq.contains(Long.parseLong(newValue))){
            return;
        }
        uniq.add(Long.parseLong(newValue));

        List<String> validInstructions = globalInstructions.stream().filter(s -> isValid(newValue, s)).toList();

        for (final String validInstruction : validInstructions) {
            traverseByLength(uniq, newValue, validInstruction);
        }
    }

    void traverseByDepth(Set<Long> uniq, String value, String instruction, int appliedInstructions) {
        if(appliedInstructions >= 3){
            return;
        }
        // apply the instruction
        String newValue = applyInstruction(value, instruction);

        uniq.add(Long.parseLong(newValue));

        List<String> validInstructions = globalInstructions.stream().filter(s -> isValid(newValue, s)).toList();

        for (final String validInstruction : validInstructions) {
            traverseByDepth(uniq, newValue, validInstruction, appliedInstructions + 1);
        }
    }

    private String applyInstruction(final String value, final String instruction) {
        if (instruction.equals("oct")) {
            long parsedValue = Long.parseLong(value);
            return Long.toOctalString(parsedValue);
        } else if (instruction.equals("bksp")) {
            if(value.length() == 1) {
                return "0";
            }
            return value.substring(0, value.length() - 1);
        } else if (instruction.contains("*")) {
            long parsedValue = Long.parseLong(value);
            long multiplier = Long.parseLong(instruction.replace("*", ""));
            return String.valueOf(parsedValue * multiplier);
        } else if (instruction.contains("/")) {
            long parsedValue = Long.parseLong(value);
            long divisor = Long.parseLong(instruction.replace("/", ""));
            return String.valueOf(Math.floorDiv(parsedValue, divisor));
        } else if (instruction.contains("->")) {
            String left = instruction.split("->")[0];
            String right = instruction.split("->")[1];
            return value.replace(left, right);
        } else {
            if(value.equals("0")) {
                return instruction;
            }
            return value + instruction;
        }
    }

    private boolean isValid(String value, String instruction) {

        long parsedValue = Long.parseLong(value);

        if (parsedValue == 0 && (instruction.contains("*") || instruction.contains("/") ||
                instruction.contains("oct") || instruction.contains("bksp"))) {
            return false;
        }

        if (instruction.contains("->")) {
            String left = instruction.split("->")[0];
            return value.contains(left);
        }


        return true;
    }
}
