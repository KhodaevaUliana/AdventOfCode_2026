package org.example;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.*;

public class Main {
    public static List<String> parseInput(String fileName) throws Exception {
        BufferedReader in = new BufferedReader(new FileReader(fileName));
        String str = in.readLine();
        List<String> res = new ArrayList<>();
        while (str != null) {
            res.add(str);
            str = in.readLine();
        }
        return res;
    }




    public static long solveFirstPart(List<String> grid) {
        List<List<Integer>> rowHash = new ArrayList<>();
        for (int i = 0; i < grid.size(); i++) {
            List<Integer> row = new ArrayList<>();
            for (int j = 0; j < grid.get(0).length(); j++) {
                if (grid.get(i).charAt(j) == '#') {
                    row.add(j);
                }
            }
            rowHash.add(row);
        }
        long res = 0L;
        for (int i = 0; i < grid.size(); i++) {
            for (int j = 0; j < rowHash.get(i).size() - 1; j++) {
                for (int k = j + 1; k < rowHash.get(i).size(); k++) {
                    int col1 = rowHash.get(i).get(j);
                    int col2 = rowHash.get(i).get(k);
                    int side = col2 - col1;
                    if (i + side < grid.size()
                            && grid.get(i + side).charAt(col1) == '#'
                        && grid.get(i + side).charAt(col2) == '#') {
                        res++;
                    }

                }
            }
        }
        return res;
    }

    public static long solveSecondPart(List<String> grid) {
        List<List<Integer>> rowHash = new ArrayList<>();
        for (int i = 0; i < grid.size(); i++) {
            List<Integer> row = new ArrayList<>();
            for (int j = 0; j < grid.get(0).length(); j++) {
                if (grid.get(i).charAt(j) == '#') {
                    row.add(j);
                }
            }
            rowHash.add(row);
        }
        long res = 0L;
        for (int i = 0; i < grid.size(); i++) {
            for (int j = 0; j < rowHash.get(i).size(); j++) {
                int col1 = rowHash.get(i).get(j);
                for (int row = i + 1; row < grid.size(); row++) {
                    int indCol = 0;
                    while (indCol < rowHash.get(row).size() && rowHash.get(row).get(indCol) <= col1) {
                        indCol++;
                    }
                    while (indCol < rowHash.get(row).size()) {
                        int col2 = rowHash.get(row).get(indCol);
                        int delta1 = row - i;
                        int delta2 = col2 - col1;
                        if (i + delta2 + delta1 < grid.size() && col1 - delta1 >= 0
                            && rowHash.get(i + delta2).contains(col1 - delta1)
                            && rowHash.get(i + delta2 + delta1).contains(col1 + delta2 - delta1)) {
                            res++;
                        }
                        indCol++;
                    }

                }
            }
        }
        return res;
    }

    public static void main(String[] args) {
        try {
            List<String> grid = parseInput("src/main/resources/input.txt");
            System.out.println("Part I");
            long straight = solveFirstPart(grid);
            System.out.println(straight);
            long rotated = solveSecondPart(grid);
            System.out.println("Part II");
            System.out.println(straight + rotated);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}