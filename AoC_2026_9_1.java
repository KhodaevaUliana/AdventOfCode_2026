package org.example;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Main {

    public static List<String> parseInput(String fileName) throws Exception {
        BufferedReader in = new BufferedReader(new FileReader(fileName));
        String line = in.readLine();
        List<String> grid = new ArrayList<>();
        while (line != null) {
            grid.add(line);
            line = in.readLine();
        }
        return grid;
    }

    public static char[][] convertToArr(List<String> gridArr) {
        char[][] grid = new char[gridArr.size()][gridArr.getFirst().length()];
        for (int i = 0; i < gridArr.size(); i++) {
            for (int j = 0; j < gridArr.getFirst().length(); j++) {
                grid[i][j] = gridArr.get(i).charAt(j);
            }
        }
        return grid;
    }

    public static int deduceTiles(char[][] grid) {
        int deduced = 0;
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[0].length; j++) {
                if (grid[i][j] == '.') {
                    //dir[0] -- Left, dir[1] -- Right, dir[2] -- Top, dir[3] -- Bottom
                    //dir[i] = +1 -- neighbour induces this direction (e.g. F to the left induces left)
                    //dir[i] = -1 -- neighbour  supresses this dir (e.g. F to the right supr. right)
                    int[] dir = new int[4];
                    if (j == 0) {
                        dir[0] = -1;
                    } else {
                        char left = grid[i][j - 1];
                        if (left == '#' || left == 'J' || left == '7' || left == '|') {
                            dir[0] = -1;
                        } else if (left == 'F' || left == 'L' || left == '-') {
                            dir[0] = 1;
                        }
                    }
                    if (j == grid[0].length - 1) {
                        dir[1] = -1;
                    } else {
                        char right = grid[i][j+1];
                        if (right == '#' || right == 'F' || right == 'L' || right == '|') {
                            dir[1] = -1;
                        } else if (right == 'J' || right == '7' || right == '-') {
                            dir[1] = 1;
                        }
                    }
                    if (i == 0) {
                        dir[2] = -1;
                    } else {
                        char top = grid[i-1][j];
                        if (top == '#' || top == 'J' || top == 'L' || top == '-') {
                            dir[2] = -1;
                        } else if (top == 'F' || top == '7' || top == '|') {
                            dir[2] = 1;
                        }
                    }
                    if (i == grid.length - 1) {
                        dir[3] = -1;
                    } else {
                        char bottom = grid[i+1][j];
                        if (bottom == '#' || bottom == 'F' || bottom == '7' || bottom == '-') {
                            dir[3] = -1;
                        } else if (bottom == 'L' || bottom == 'J' || bottom == '|') {
                            dir[3] = 1;
                        }
                    }
                    if (dir[1] != -1 && dir[2] != -1) {
                        if ((dir[1] == 1 && dir[2] == 1) || (dir[0] == -1 && dir[3] == -1)) {
                            grid[i][j] = 'L';
                            deduced++;
                        }
                    }
                    if (dir[1] != -1 && dir[3] != -1) {
                        if ((dir[1] == 1 && dir[3] == 1) || (dir[0] == -1 && dir[2] == -1)) {
                            grid[i][j] = 'F';
                            deduced++;
                        }
                    }
                    if (dir[0] != -1 && dir[2] != -1) {
                        if ((dir[0] == 1 && dir[2] == 1) || (dir[1] == -1 && dir[3] == -1)) {
                            grid[i][j] = 'J';
                            deduced++;
                        }
                    }
                    if (dir[0] != -1 && dir[3] != -1) {
                        if ((dir[0] == 1 && dir[3] == 1) || (dir[1] == -1 && dir[2] == -1)) {
                            grid[i][j] = '7';
                            deduced++;
                        }
                    }
                    if (dir[2] != -1 && dir[3] != -1) {
                        if ((dir[2] == 1 && dir[3] == 1) || (dir[0] == -1 && dir[1] == -1)) {
                            grid[i][j] = '|';
                            deduced++;
                        }
                    }
                    if (dir[0] != -1 && dir[1] != -1) {
                        if ((dir[0] == 1 && dir[1] == 1) || (dir[2] == -1 && dir[3] == -1)) {
                            grid[i][j] = '-';
                            deduced++;
                        }
                    }
                }
            }
        }
        return deduced;
    }

    public static void prinGrid(char[][] grid) {
        for (int i = 0; i < grid.length; i++) {
            System.out.println(Arrays.toString(grid[i]));
        }
        System.out.println();
    }

    public static long calculateTime(char[][] grid) {
        Map<Character, Integer> costs = Map.of('|', 2, '-', 3,
                'F', 5, '7', 7, 'L', 11, 'J', 13);
        long cost = 0L;
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[0].length; j++) {
                if (grid[i][j] != '#' && grid[i][j] != '.') {
                    long posFactor = 1000L * j + i + 1;
                    cost += (posFactor * costs.get(grid[i][j]));
                }
            }
        }
        return cost;
    }

    public static long solveFirstPart(char[][] grid  ) {
        int deduced = -1;
        while (deduced != 0) {
            deduced = deduceTiles(grid);
        }

        return calculateTime(grid);
    }

    static class Coordinate {
        int x;
        int y;
        //points to the chain
        int dir;

        public Coordinate(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public String toString() {
            return "{" + x + "," + y + "}";
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Coordinate that)) return false;
            return x == that.x && y == that.y;
        }

        @Override
        public int hashCode() {
            return Objects.hash(x, y);
        }
    }

    //dir: 0-L 1-R 2-T 3-B
    public static Coordinate walk (char[][] grid, Coordinate start, int initDir) {
        boolean endReached = false;
        int dir = initDir;
        int nextDir = dir;
        int x = start.x;
        int y = start.y;
        while (!endReached) {
            if (dir == 0) {
                y -= 1;
            }
            if (dir == 1) {
                y += 1;
            }
            if (dir == 2) {
                x -= 1;
            }
            if (dir == 3) {
                x += 1;
            }
            switch (grid[x][y]) {
                case '.':
                    endReached = true;
                    break;
                case 'L':
                    if (dir == 3) {
                        nextDir = 1;
                    } else if (dir == 0) {
                        nextDir = 2;
                    }
                    break;
                case '7':
                    if (dir == 1) {
                        nextDir = 3;
                    } else if (dir == 2) {
                        nextDir = 0;
                    }
                    break;
                case 'J':
                    if (dir == 1) {
                        nextDir = 2;
                    } else if (dir == 3) {
                        nextDir = 0;
                    }
                    break;
                case 'F':
                    if (dir == 0) {
                        nextDir = 3;
                    } else if (dir == 2) {
                        nextDir = 1;
                    }
                    break;
                case '-':
                    break;
                case '|':
                    break;
                default:
                    System.out.println("error");
            }
            dir = nextDir;
        }
        Coordinate result = new Coordinate(x, y);
        if (dir == 0) {
            result.dir = 1;
        }
        if (dir == 1) {
            result.dir = 0;
        }
        if (dir == 2) {
            result.dir = 3;
        }
        if (dir == 3) {
            result.dir = 2;
        }
        return result;
    }







    public static void main(String[] args) {
        try {
            char[][] grid = convertToArr(parseInput("src/main/resources/test.txt"));
            System.out.println("Part I");
            System.out.println(solveFirstPart(grid));
            //prinGrid(grid);
            System.out.println("Part II");
            //System.out.println(solveSecondPart(grid));
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}