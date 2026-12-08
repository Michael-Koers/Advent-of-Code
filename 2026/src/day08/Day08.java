package day08;

import config.Year2026;
import java.io.IOException;
import java.util.List;

public class Day08 extends Year2026 {

    // TEST
//    public static final String SEED = "abcde";
//    public static final int START = 60;
//    public static final int LENGTH = 8;

    //REAL
    public static final String SEED="fgncvprw";
    public static final int START = 1529;
    public static final int LENGTH = 16;

    public static void main(String[] args) throws IOException {

        var day = new Day08();

        day.solvePart1(List.of());
        day.solvePart2(List.of());

    }


    @Override
    public void solvePart1(final List<String> lines) {

        String password = new String(SEED);
        int n = 1;

        while (password.length() < (START + LENGTH)) {

            String part = password.substring(n - 1, (n+n)-1);
            String extension = new StringBuilder(part).reverse().toString();
            password = password.concat(extension);
            n++;
        }

        System.out.println("Password: " + password.substring(START-1, START + LENGTH-1));

    }

    @Override
    public void solvePart2(final List<String> lines) {

    }
}
