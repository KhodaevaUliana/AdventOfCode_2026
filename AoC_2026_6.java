import java.io.BufferedReader;
import java.io.FileReader;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Main {
    static class Coordinate {
        int x;
        int y;
        Coordinate(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public String toString() {
            return "{" + x + " " + y + "}";
        }
    }

    public static final Coordinate ONE = new Coordinate(47, 30);
    public static final Coordinate TWO = new Coordinate(29, 59);
    public static final Coordinate THREE = new Coordinate(56, 35);

    public static Map<Integer, List<Integer>> parseInput(String fileName) throws Exception {
        BufferedReader in = new BufferedReader(new FileReader(fileName));
        Map<Integer, List<Integer>> graph = new HashMap<>();
        String str = in.readLine();
        while (str != null) {
            String[] leftRight = str.split("-");
            String[] rightArr = leftRight[1].split(",");
            int mainNum = Integer.parseInt(leftRight[0]);
            if (!graph.containsKey(mainNum)) {
                graph.put(mainNum, new ArrayList<>());
            }
            for (String numStr : rightArr) {
                int num = Integer.parseInt(numStr);
                if (!graph.containsKey(num)) {
                    graph.put(num, new ArrayList<>());
                }
                graph.get(num).add(mainNum);
                graph.get(mainNum).add(num);
            }
            str = in.readLine();
        }
        return graph;
    }

    public static int solveFirstPart(Map<Integer, List<Integer>> graph ) {
        int side = (int)Math.sqrt(graph.size());
        Set<Integer> outerLayers = new HashSet<>();
        for (int num : graph.keySet()) {
            if (graph.get(num).size() == 2 || graph.get(num).size() == 3) {
                outerLayers.add(num);
            }
        }
        Set<Integer> lastInnerLayer = new HashSet<>(outerLayers);
        Set<Integer> nextInnerLayer = new HashSet<>();
        int numLayers = 1;
        while (numLayers <= side / 2) {
            for (int num : lastInnerLayer) {
                for (int neighbour : graph.get(num)) {
                    if (!outerLayers.contains(neighbour)) {
                        nextInnerLayer.add(neighbour);
                    }
                }
            }
            outerLayers.addAll(nextInnerLayer);
            lastInnerLayer = nextInnerLayer;
            nextInnerLayer = new HashSet<>();
            numLayers++;
        }
        //lastInnerLayer must be of size 1 now
        int res = -1;
        for (int num : lastInnerLayer) {
            res = num;
        }
        return res;

    }

    public static Coordinate solveSecondPart(Map<Integer, List<Integer>> graph ) {
        int side = (int)Math.sqrt(graph.size());
        int edge = -1;
        boolean isEdge = false;
        int i = 1;
        while (!isEdge && i < graph.size()) {
            if (graph.get(i).size() == 2) {
                isEdge = true;
            } else {
                i++;
            }
        }
        edge = i;
        List<List<Integer>> sides = new ArrayList<>();
        List<Integer> firstSide = new ArrayList<>();
        boolean isNextEdge = false;
        int curr = edge;
        firstSide.add(edge);
        while (!isNextEdge) {
            for (int neighbour : graph.get(curr)) {
                if (!firstSide.contains(neighbour) && graph.get(neighbour).size() < 4) {
                    firstSide.add(neighbour);
                    curr = neighbour;
                    if (graph.get(neighbour).size() == 2) {
                        isNextEdge = true;
                    }
                    break;
                }
            }
        }
        sides.add(firstSide);
        List<Integer> lastSide = firstSide;
        Set<Integer> inserted = new HashSet<>(firstSide);
        int lineNum = 0;
        Coordinate coord2026 = new Coordinate(-1, -1);
        Coordinate coordOne = new Coordinate(-1, -1);
        Coordinate coordTwo = new Coordinate(-1, -1);
        while (sides.size() < side) {
            //make next side
            List<Integer> nextSide = new ArrayList<>();
            for (int num : lastSide) {
                for (int neighbour : graph.get(num)) {
                    if (!inserted.contains(neighbour)) {
                        nextSide.add(neighbour);
                        inserted.add(neighbour);
                        if (neighbour == 1) {
                            coordOne = new Coordinate(lineNum + 1, nextSide.size() - 1);
                        }
                        if (neighbour == 2) {
                            coordTwo = new Coordinate(lineNum + 1, nextSide.size() - 1);
                        }
                        if (neighbour == 2026) {
                            coord2026 = new Coordinate(lineNum + 1, nextSide.size() - 1);
                        }

                        break;
                    }
                }
            }
            sides.add(nextSide);
            lastSide = nextSide;
            lineNum++;
        }
        int dirX = 1;
        int dirY  = 1;
        int deltaOneTwoLocalX = coordTwo.x - coordOne.x;
        int deltaOneTwoGlobalX = TWO.x - ONE.x;
        if (deltaOneTwoGlobalX == (deltaOneTwoLocalX * (-1))) {
            dirX = -1;
        }
        int deltaOneTwoLocalY = coordTwo.y - coordOne.y;
        int deltaOneTwoGlobalY = TWO.y - ONE.y;
        if (deltaOneTwoGlobalY == (deltaOneTwoLocalY * (-1))) {
            dirY = -1;
        }
        int distOne2026X = coord2026.x - coordOne.x;
        int distOne2026Y = coord2026.y - coordOne.y;
        int global2026X = ONE.x + distOne2026X * dirX;
        int global2026Y = ONE.y + distOne2026Y * dirY;

        return new Coordinate(global2026X, global2026Y);
    }

    public static void main(String[] args) {
        try {
            Map<Integer, List<Integer>> graph = parseInput("src/main/resources/input.txt");
            System.out.println("Part I");
            System.out.println(solveFirstPart(graph));
            System.out.println("Part II");
            //was too lazy to refactor Part I, so Part II starts from scratch
            System.out.println(solveSecondPart(graph));
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}