package day08;

import config.Year2026;

import javax.swing.*;
import java.io.IOException;
import java.util.List;

public class Day08 extends Year2026 {

    // TEST
//    public static final String SEED = "abcde";
//    public static final int START = 60;
//    public static final int LENGTH = 8;

    //REAL
    public static final String SEED = "fgncvprw";
    public static final int START = 1529;
    public static final int LENGTH = 16;

    static void main() {

        var day = new Day08();

//        day.solvePart1(List.of());
        day.solvePart2(List.of());

    }


    @Override
    public void solvePart1(final List<String> lines) {

        String password = new String(SEED);
        int n = 1;

        while (password.length() < (START + LENGTH)) {

            String part = password.substring(n - 1, (n + n) - 1);
            String extension = new StringBuilder(part).reverse().toString();
            password = password.concat(extension);
            n++;
        }

        System.out.println("Password: " + password.substring(START - 1, START + LENGTH - 1));

    }

    @Override
    public void solvePart2(final List<String> lines) {

        long pwdStart = START + 100_000_000_000_000L;

        StringBuilder sb = new StringBuilder();

        // Basically, we are going to back-track every character to its original seed
        // Using Gauss's formula
        for (int i = 0; i < LENGTH; i++) {
            sb.append(getCharacter(SEED, pwdStart + i));
        }

        System.out.println(sb);
    }

    private char getCharacter(String seed, long index) {
        // Nicely stolen from: https://aoc.csokavar.hu/2026/8/
        if (index <= seed.length()) {
            return seed.charAt((int) index - 1);
        }

        var round = (-1 + Math.sqrt(1 + 4 * 2 * (index - seed.length()))) / 2;
        round = Math.ceil(round);

        var nextRoundStart = (1 + round) / 2 * round + seed.length() + 1;
        // a round is exactly 'round' charactes long, so:
        var roundStart = nextRoundStart - round;
        var indexWithinRound = index - roundStart;
        var firstCharacterComesFrom = (round - 1) * 2;
        var smallerPos = firstCharacterComesFrom - indexWithinRound + 1;

        return getCharacter(seed, (long) smallerPos);

    }
}
