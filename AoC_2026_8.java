import java.io.BufferedReader;
import java.io.FileReader;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Main {

    public static final long SHIFT = 100000000000000L;

    public static String solveFirstPart(String seed, int start, int length ) {
        StringBuilder passwortBuilder = new StringBuilder(seed);
        int numStep = 0;
        while (passwortBuilder.length() < start + length) {
            StringBuilder subStr = new StringBuilder(passwortBuilder.substring(numStep, 2 * numStep + 1));
            passwortBuilder.append(subStr.reverse());
            numStep++;
        }
        return passwortBuilder.substring(start - 1, start - 1 + length);
    }

    //n^2 - n + 2(length + 1) - 2*pos = 0;
    public static double solveQuadraticEq(int length, long pos) {
        long c = 2L * (length + 1) - 2 * pos;
        double sqrd = Math.sqrt(1 - 4 * c);
        return (1 + sqrd) / 2;
    }

    public static long findNewStart(long pos, int length, int seedLength) {
        long step = (long)solveQuadraticEq(length, pos);
        long stepStart = seedLength + 1 + (step * (step - 1))/2;
        long stepFinish = stepStart + step;
        if (stepStart > pos) {
            return -1;
        }
        if (stepFinish < pos + length) {
            return -1;
        }
        //inverted passwort starts at i = newStart
        long newStart = step + stepFinish - (pos + length);
        return newStart;
    }


    public static String solveSecondPart(String seed, int start, int length ) {
        long realStart = start + SHIFT;
        boolean isBetweenSteps = false;
        boolean isInverted = false;
        long newStart = realStart;
        while (!isBetweenSteps) {
            long res = findNewStart(newStart, length, seed.length());
            if (res == -1) {
                isBetweenSteps = true;
            } else {
                newStart = res;
                isInverted = !isInverted;
            }
        }
        String str = solveFirstPart(seed, (int)newStart, length);
        if (isInverted) {
            return new StringBuilder(str).reverse().toString();
        } else {
            return str;
        }
    }

    public static void main(String[] args) {
        try {
            String seed = "abcde";
            int start = 60;
            int length = 8;
            System.out.println("Part I");
            System.out.println(solveFirstPart(seed, start, length));
            System.out.println("Part II");
            System.out.println(solveSecondPart(seed, start, length));
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}