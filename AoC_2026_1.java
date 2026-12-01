import java.io.BufferedReader;
import java.io.FileReader;
import java.util.*;

public class Main {
    public static List<Integer> parseInput(String fileName) throws Exception {
        List<Integer> res = new ArrayList<>();
        BufferedReader in = new BufferedReader(new FileReader(fileName));
        String line = in.readLine();
        while (line != null) {
            res.add(Integer.parseInt(line));
            line = in.readLine();
        }
        return res;
    }

    public static int findMostCommon(Map<Integer, Integer> freq) {
        int mostCommon = -1;
        int mostFreq = 0;
        for (int key : freq.keySet()) {
            if (freq.get(key) > mostFreq) {
                mostCommon = key;
                mostFreq = freq.get(key);
            }
        }
        return mostCommon;
    }

    public static int findLeastCommon(Map<Integer, Integer> freq) {
        int leastCommon = -1;
        int leastFreq = Integer.MAX_VALUE;
        for (int key : freq.keySet()) {
            if (freq.get(key) < leastFreq) {
                leastCommon = key;
                leastFreq = freq.get(key);
            }
        }
        return leastCommon;
    }

    public static long solveFirstPart(List<Integer> input) {
        Map<Integer, Integer> freq = new HashMap<>();
        for (int n : input) {
            freq.put(n, freq.getOrDefault(n, 0) + 1);
        }
        int first = findMostCommon(freq);
        freq.remove(first);
        int second = findMostCommon(freq);
        freq.remove(second);
        int third = findMostCommon(freq);
        return (long)first * second * third;

    }

    public static long solveSecondPart(List<Integer> input) {
        Map<Integer, Integer> freq = new HashMap<>();
        for (int n : input) {
            freq.put(n, freq.getOrDefault(n, 0) + 1);
        }
        int first = findLeastCommon(freq);
        freq.remove(first);
        int second = findLeastCommon(freq);
        freq.remove(second);
        int third = findLeastCommon(freq);
        return (long)first * second * third;

    }

    public static void main(String[] args) {
        try {
            List<Integer> input = parseInput("src/main/resources/input.txt");
            System.out.println(solveFirstPart(input));
            System.out.println(solveSecondPart(input));
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}