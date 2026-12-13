import java.io.BufferedReader;
import java.io.FileReader;
import java.util.*;

public class Main {

    enum Dir {
        L, R, U, D
    }

    public static boolean isDirFree(String grid, int numLines, int i, int j, Dir dir) {
        int lineLen = grid.length() / numLines;
        if (dir.equals(Dir.D)) {
            if (i == numLines - 1) {
                return false;
            }
            char c = grid.charAt((i + 1) * lineLen + j);
            return c != '-' && c != '#' && c != '7' && c != 'F';
        }
        if (dir.equals(Dir.U)) {
            if (i == 0) {
                return false;
            }
            char c = grid.charAt((i - 1) * lineLen + j);
            return c != '-' && c != '#' && c != 'L' && c != 'J';
        }
        if (dir.equals(Dir.R)) {
            if (j == lineLen - 1) {
                return false;
            }
            char c = grid.charAt(i * lineLen + j + 1);
            return c != '|' && c != '#' && c != 'L' && c != 'F';
        }
        if (dir.equals(Dir.L)) {
            if (j == 0) {
                return false;
            }
            char c = grid.charAt(i * lineLen + j - 1);
            return c != '|' && c != '#' && c != '7' && c != 'J';
        }
        System.out.println("Unknown Direction");
        return false;
    }

    public static boolean isDirSuggesting(String grid, int numLines, int i, int j, Dir dir) {
        int lineLen = grid.length() / numLines;
        if (dir.equals(Dir.D)) {
            if (i == numLines - 1) {
                return false;
            }
            char c = grid.charAt((i + 1) * lineLen + j);
            return c == 'J' || c == 'L' || c == '|';
        }
        if (dir.equals(Dir.U)) {
            if (i == 0) {
                return false;
            }
            char c = grid.charAt((i - 1) * lineLen + j);
            return c == 'F' || c == '7' || c == '|';
        }
        if (dir.equals(Dir.R)) {
            if (j == lineLen - 1) {
                return false;
            }
            char c = grid.charAt(i * lineLen + j + 1);
            return c == 'J' || c == '7' || c == '-';
        }
        if (dir.equals(Dir.L)) {
            if (j == 0) {
                return false;
            }
            char c = grid.charAt(i * lineLen + j - 1);
            return c == 'L' || c == 'F' || c == '-';
        }
        System.out.println("Unknown Direction");
        return false;
    }

    public static boolean isCharPossible(String grid, int numLines, int i, int j, char c) {
        if (c == 'F') {
            return isDirFree(grid, numLines, i, j, Dir.D) && isDirFree(grid, numLines, i, j, Dir.R)
                    && !isDirSuggesting(grid, numLines, i, j, Dir.U)
                    && !isDirSuggesting(grid, numLines, i, j, Dir.L);
        }
        if (c == 'L') {
            return isDirFree(grid, numLines, i, j, Dir.U) && isDirFree(grid, numLines, i, j, Dir.R)
                    && !isDirSuggesting(grid, numLines, i, j, Dir.D)
                    && !isDirSuggesting(grid, numLines, i, j, Dir.L);
        }
        if (c == '7') {
            return isDirFree(grid, numLines, i, j, Dir.L) && isDirFree(grid, numLines, i, j, Dir.D)
                    && !isDirSuggesting(grid, numLines, i, j, Dir.U)
                    && !isDirSuggesting(grid, numLines, i, j, Dir.R);
        }
        if (c == 'J') {
            return isDirFree(grid, numLines, i, j, Dir.U) && isDirFree(grid, numLines, i, j, Dir.L)
                    && !isDirSuggesting(grid, numLines, i, j, Dir.D)
                    && !isDirSuggesting(grid, numLines, i, j, Dir.R);
        }
        if (c == '-') {
            return isDirFree(grid, numLines, i, j, Dir.L) && isDirFree(grid, numLines, i, j, Dir.R)
                    && !isDirSuggesting(grid, numLines, i, j, Dir.U)
                    && !isDirSuggesting(grid, numLines, i, j, Dir.D);
        }
        if (c == '|') {
            return isDirFree(grid, numLines, i, j, Dir.U) && isDirFree(grid, numLines, i, j, Dir.D)
                    && !isDirSuggesting(grid, numLines, i, j, Dir.R)
                    && !isDirSuggesting(grid, numLines, i, j, Dir.L);
        }
        System.out.println("Unknown char");
        return false;
    }

    public static String deduceTiles(String grid, int numLines) {
        int lineLen = grid.length() / numLines;
        StringBuilder gridBuild = new StringBuilder(grid);
        for (int i = 0; i < numLines; i++) {
            for (int j = 0; j < lineLen; j++) {
                if (gridBuild.charAt(i * lineLen + j) == '.') {
                    //dir[0] -- Left, dir[1] -- Right, dir[2] -- Top, dir[3] -- Bottom
                    //dir[i] = +1 -- neighbour induces this direction (e.g. F to the left induces left)
                    //dir[i] = -1 -- neighbour  supresses this dir (e.g. F to the right supr. right)
                    int[] dir = new int[4];
                    if (j == 0) {
                        dir[0] = -1;
                    } else {
                        char left = gridBuild.charAt(i * lineLen + j - 1);
                        if (left == '#' || left == 'J' || left == '7' || left == '|') {
                            dir[0] = -1;
                        } else if (left == 'F' || left == 'L' || left == '-') {
                            dir[0] = 1;
                        }
                    }
                    if (j == lineLen - 1) {
                        dir[1] = -1;
                    } else {
                        char right = gridBuild.charAt(i * lineLen + j + 1);
                        if (right == '#' || right == 'F' || right == 'L' || right == '|') {
                            dir[1] = -1;
                        } else if (right == 'J' || right == '7' || right == '-') {
                            dir[1] = 1;
                        }
                    }
                    if (i == 0) {
                        dir[2] = -1;
                    } else {
                        char top = gridBuild.charAt((i - 1) * lineLen + j);
                        if (top == '#' || top == 'J' || top == 'L' || top == '-') {
                            dir[2] = -1;
                        } else if (top == 'F' || top == '7' || top == '|') {
                            dir[2] = 1;
                        }
                    }
                    if (i == numLines - 1) {
                        dir[3] = -1;
                    } else {
                        char bottom = gridBuild.charAt((i + 1) * lineLen + j);
                        if (bottom == '#' || bottom == 'F' || bottom == '7' || bottom == '-') {
                            dir[3] = -1;
                        } else if (bottom == 'L' || bottom == 'J' || bottom == '|') {
                            dir[3] = 1;
                        }
                    }
                    if (dir[1] != -1 && dir[2] != -1) {
                        if ((dir[1] == 1 && dir[2] == 1) || (dir[0] == -1 && dir[3] == -1)) {
                            gridBuild.setCharAt(i * lineLen + j, 'L');
                        }
                    }
                    if (dir[1] != -1 && dir[3] != -1) {
                        if ((dir[1] == 1 && dir[3] == 1) || (dir[0] == -1 && dir[2] == -1)) {
                            gridBuild.setCharAt(i * lineLen + j, 'F');
                        }
                    }
                    if (dir[0] != -1 && dir[2] != -1) {
                        if ((dir[0] == 1 && dir[2] == 1) || (dir[1] == -1 && dir[3] == -1)) {
                            gridBuild.setCharAt(i * lineLen + j, 'J');
                        }
                    }
                    if (dir[0] != -1 && dir[3] != -1) {
                        if ((dir[0] == 1 && dir[3] == 1) || (dir[1] == -1 && dir[2] == -1)) {
                            gridBuild.setCharAt(i * lineLen + j, '7');
                        }
                    }
                    if (dir[2] != -1 && dir[3] != -1) {
                        if ((dir[2] == 1 && dir[3] == 1) || (dir[0] == -1 && dir[1] == -1)) {
                            gridBuild.setCharAt(i * lineLen + j, '|');
                        }
                    }
                    if (dir[0] != -1 && dir[1] != -1) {
                        if ((dir[0] == 1 && dir[1] == 1) || (dir[2] == -1 && dir[3] == -1)) {
                            gridBuild.setCharAt(i * lineLen + j, '-');
                        }
                    }
                }
            }
        }
        return gridBuild.toString();
    }


    public static void printGridStr(String grid, int numLines) {
        int lineLen = grid.length() / numLines;
        for (int i = 0; i < numLines; i++) {
            System.out.println(grid.substring(i * lineLen, (i + 1) * lineLen));
        }
    }

    public static long calculateTime(String gridStr, int numLines) {
        Map<Character, Integer> costs = Map.of('|', 2, '-', 3,
                'F', 5, '7', 7, 'L', 11, 'J', 13);
        long cost = 0L;
        int lineLen = gridStr.length() / numLines;
        for (int i = 0; i < numLines; i++) {
            for (int j = 0; j < lineLen; j++) {
                char c = gridStr.charAt(lineLen * i + j);
                if (c != '#' && c != '.') {
                    long posFactor = 1000L * j + i + 1;
                    cost += (posFactor * costs.get(c));
                }
            }
        }
        return cost;
    }


    public static String solveFirstPartStr(String gridStr, int numLines) {
        String newGrid = deduceTiles(gridStr, numLines);
        String prevGrid = gridStr;
        while (!newGrid.equals(prevGrid)) {
            prevGrid = newGrid;
            newGrid = deduceTiles(newGrid, numLines);
        }
        return newGrid;
    }


    static int[] ends(char c, int lineLen) {
        return switch (c) {
            //up or down
            case '|' -> new int[]{-lineLen, lineLen};
            //right or left
            case '-' -> new int[]{-1, 1};
            //right or down
            case 'F' -> new int[]{1, lineLen};
            case '7' -> new int[]{-1, lineLen};
            case 'L' -> new int[]{-lineLen, 1};
            case 'J' -> new int[]{-lineLen, -1};
            default -> null; // '.' or '#'
        };
    }

    public static boolean hasSmallLoop(String grid, int numLines) {
        int nonHashCnt = 0;
        for (int i = 0; i < grid.length(); i++)  {
            if (grid.charAt(i) != '#')  {
                nonHashCnt++;
            }
        }
        int lineLen = grid.length() / numLines;
        boolean[] seen = new boolean[grid.length()];
        for (int i = 0; i < grid.length(); i++) {
            if (grid.charAt(i) == '.' || grid.charAt(i) == '#') {
                //it is . or #
                continue;
            }
            if (seen[i]) {
                continue;
            }
            //start from i and walk, trying to find a loop including this point
            int prev = -1;
            int curr = i;
            int len = 0;
            while (true) {
                seen[curr] = true;
                if (grid.charAt(curr) == '#' || grid.charAt(curr) == '.') {
                    break;
                }
                len++;
                int[] dirs = ends(grid.charAt(curr), lineLen);
                int next = curr + dirs[0] != prev ? curr + dirs[0] : curr + dirs[1];
                if (next == i) {
                    // walked all the way round
                    if (len < nonHashCnt) {
                        return true;
                    }
                }
                if (next < 0 || next >= grid.length() || seen[next]) {
                    //if the chain is open or we already know it
                    break;
                }
                prev = curr;
                curr = next;
            }
        }
        return false;
    }

    public static String bfs(String gridStr, int numLine) {
        Deque<String> queue = new ArrayDeque<>();
        queue.add(gridStr);
        while (!queue.isEmpty()) {
            String curr = queue.pop();
            int indDot = 0;
            while (indDot < curr.length() && curr.charAt(indDot) != '.') {
                indDot++;
            }
            if (indDot == curr.length()) {
                return curr;
            } else {
                int i = indDot / numLine;
                int j = indDot % numLine;
                List<Character> chars = List.of('|', '-', 'F', 'L', 'J', '7');
                for (char c : chars) {
                    if (isCharPossible(curr, numLine, i, j, c)) {
                        String next = curr.substring(0, indDot) + c + curr.substring(indDot + 1);
                        next = deduceTiles(next, numLine);
                        if (!hasSmallLoop(next, numLine)) {
                            queue.push(next);
                        }
                    }
                }
            }
        }
        return "";
    }


    public static void main(String[] args) {
        try {
            BufferedReader in = new BufferedReader(new FileReader("src/main/resources/input.txt"));
            String line = in.readLine();
            int numLines = 0;
            StringBuilder gridStrBuilder = new StringBuilder();
            while (line != null) {
                numLines++;
                gridStrBuilder.append(line);
                line = in.readLine();
            }
            String gridStr = gridStrBuilder.toString();
            System.out.println("Part I");
            String newGrid = solveFirstPartStr(gridStr, numLines);
            //printGridStr(newGrid, numLines);
            System.out.println(calculateTime(newGrid, numLines));
            String res = bfs(newGrid, numLines);
            System.out.println("Part II");
            if (!res.isEmpty()) {
                System.out.println(calculateTime(res, numLines));
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}
