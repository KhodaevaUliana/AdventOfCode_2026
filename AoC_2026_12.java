import java.io.BufferedReader;
import java.io.FileReader;
import java.util.*;


public class Main {

    public static Map<Character, Karte> parseInput(String fileName) throws Exception {
        BufferedReader in = new BufferedReader(
                new FileReader(fileName));
        String str = in.readLine();
        Map<Character, Karte> maps = new HashMap<>();
        while (str != null) {
            //fist line is always Room "<Char>"
            char name = str.charAt(6);
            str = in.readLine();
            //skip empty lines
            while (str.isEmpty()) {
                str = in.readLine();
            }
            List<String> recursive = new ArrayList<>();
            while (!str.isEmpty()) {
                recursive.add(str);
                str = in.readLine();
            }
            str = in.readLine();
            List<String> mundane = new ArrayList<>();
            while (str != null && !str.isEmpty()) {
                mundane.add(str);
                str = in.readLine();
            }
            maps.put(name, new Karte(recursive, mundane));
            //skip empty lines
            while (str != null && str.isEmpty()) {
                str = in.readLine();
            }
        }
        return maps;
    }

    enum Dirs {
        //directions: from the left exit to the upper exit if LU, etc.
        LU, LR, LD, UR, UD, DR;
    }


    static class Coordinate {
        int i;
        int j;
        int distance;


        public Coordinate(int i, int j) {
            this.i = i;
            this.j = j;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Coordinate that)) return false;
            return i == that.i && j == that.j;
        }

        @Override
        public int hashCode() {
            return Objects.hash(i, j);
        }

        @Override
        public String toString() {
            return "{" + i + "," + j + "}";
        }
    }

    static class CoordSide {
        int i;
        int j;
        String side;


        public CoordSide(int i, int j, String side) {
            this.i = i;
            this.j = j;
            this.side = side;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof CoordSide coordSide)) return false;
            return i == coordSide.i && j == coordSide.j && Objects.equals(side, coordSide.side);
        }

        @Override
        public int hashCode() {
            return Objects.hash(i, j, side);
        }

        @Override
        public String toString() {
            return "{" + i + "," + j + "} " + side;
        }
    }

    static class Karte {
        List<String> recursive;
        List<String> mundane;

        public Karte(List<String> recursive, List<String> mundane) {
            this.recursive = recursive;
            this.mundane = mundane;
        }

        @Override
        public String toString() {
            return recursive + "\n" + mundane;
        }
    }

    public static void bfsMundane(List<String> map, Map<Dirs, Long> dirs, Coordinate start) {
        Queue<Coordinate> queue = new ArrayDeque<>();
        Set<Coordinate> visited = new HashSet<>();
        queue.add(start);
        visited.add(start);
        String side = "";
        if (start.j == 0) {
            side = "L";
        }
        if (start.i == 0) {
            side = "U";
        }
        if (start.i == map.size() - 1) {
            side = "D";
        }
        while (!queue.isEmpty()) {
            Coordinate curr = queue.poll();
            boolean isFinish = false;
            if (curr.i == 0 && !side.equals("U")) {
                //this is the upper entrance
                isFinish = true;
                Dirs dir = null;
                if (side.equals("L")) {
                    dir = Dirs.LU;
                } else if (side.equals("D")) {
                    dir = Dirs.UD;
                }
                dirs.put(dir, (long) curr.distance + 1);
            }
            if (curr.i == map.size() - 1 && !side.equals("D")) {
                //this is the bottom entrance
                isFinish = true;
                Dirs dir = null;
                if (side.equals("L")) {
                    dir = Dirs.LD;
                } else if (side.equals("U")) {
                    dir = Dirs.UD;
                }
                dirs.put(dir, (long) curr.distance + 1);
            }
            if (curr.j == map.getFirst().length() - 1) {
                //this is the right entrance
                isFinish = true;
                Dirs dir = null;
                if (side.equals("L")) {
                    dir = Dirs.LR;
                } else if (side.equals("U")) {
                    dir = Dirs.UR;
                } else {
                    dir = Dirs.DR;
                }
                dirs.put(dir, (long) curr.distance + 1);
            }
            if (!isFinish) {
                if (curr.i > 0) {
                    Coordinate nb = new Coordinate(curr.i - 1, curr.j);
                    if (!visited.contains(nb) && map.get(nb.i).charAt(nb.j) == '.') {
                        nb.distance = curr.distance + 1;
                        queue.add(nb);
                        visited.add(nb);
                    }
                }
                if (curr.i < map.size() - 1) {
                    Coordinate nb = new Coordinate(curr.i + 1, curr.j);
                    if (!visited.contains(nb) && map.get(nb.i).charAt(nb.j) == '.') {
                        nb.distance = curr.distance + 1;
                        queue.add(nb);
                        visited.add(nb);
                    }
                }
                if (curr.j > 0) {
                    Coordinate nb = new Coordinate(curr.i, curr.j - 1);
                    if (!visited.contains(nb) && map.get(nb.i).charAt(nb.j) == '.') {
                        nb.distance = curr.distance + 1;
                        queue.add(nb);
                        visited.add(nb);
                    }
                }
                if (curr.j < map.getFirst().length() - 1) {
                    Coordinate nb = new Coordinate(curr.i, curr.j + 1);
                    if (!visited.contains(nb) && map.get(nb.i).charAt(nb.j) == '.') {
                        nb.distance = curr.distance + 1;
                        queue.add(nb);
                        visited.add(nb);
                    }
                }
            }
        }
    }

    public static long dijkstra(Map<Character, Map<Dirs, Long>> tileToCosts, List<String> map, Dirs dir, CoordSide
                               start) {
        Map<CoordSide, Long> dist = new HashMap<>();
        dist.put(start, 0L);
        PriorityQueue<CoordSide> pq = new PriorityQueue<>(Comparator.comparing(coord -> dist.get(coord)));
        Set<CoordSide> visited = new HashSet<>();
        pq.add(start);
        long diam = Long.MAX_VALUE;
        while (!pq.isEmpty() && diam == Long.MAX_VALUE) {
            CoordSide curr = pq.poll();
            char currChar = map.get(curr.i).charAt(curr.j);
            var costs = tileToCosts.get(currChar);
            //if we want to exit at the right side
            if (dir.equals(Dirs.LR) || dir.equals(Dirs.DR) || dir.equals(Dirs.UR)) {
                if (curr.j == map.getFirst().length() - 1) {
                    if (curr.side.equals("L") && costs.containsKey(Dirs.LR)) {
                        diam = Math.min(dist.get(curr) + costs.get(Dirs.LR), diam);
                    }
                    if (curr.side.equals("U") && costs.containsKey(Dirs.UR)) {
                        diam = Math.min(dist.get(curr) + costs.get(Dirs.UR), diam);
                    }
                    if (curr.side.equals("D") && costs.containsKey(Dirs.DR)) {
                        diam = Math.min(dist.get(curr) + costs.get(Dirs.DR), diam);
                    }
                }
            }
            //if we want to exit at the bottom side
            if (dir.equals(Dirs.LD) || dir.equals(Dirs.UD)) {
                if (curr.i == map.size() - 1) {
                    if (curr.side.equals("L") && costs.containsKey(Dirs.LD)) {
                        diam = Math.min(dist.get(curr) + costs.get(Dirs.LD), diam);
                    }
                    if (curr.side.equals("U") && costs.containsKey(Dirs.UD)) {
                        diam = Math.min(dist.get(curr) + costs.get(Dirs.UD), diam);
                    }
                    if (curr.side.equals("R") && costs.containsKey(Dirs.DR)) {
                        diam = Math.min(dist.get(curr) + costs.get(Dirs.DR), diam);
                    }
                }
            }
            //if we want to exit at the upper side
            if (dir.equals(Dirs.LU)) {
                if (curr.i == 0) {
                    if (curr.side.equals("L") && costs.containsKey(Dirs.LU)) {
                        diam = Math.min(dist.get(curr) + costs.get(Dirs.LU), diam);
                    }
                    if (curr.side.equals("D") && costs.containsKey(Dirs.UD)) {
                        diam = Math.min(dist.get(curr) + costs.get(Dirs.UD), diam);
                    }
                    if (curr.side.equals("R") && costs.containsKey(Dirs.UR)) {
                        diam = Math.min(dist.get(curr) + costs.get(Dirs.UR), diam);
                    }
                }
            }
            visited.add(curr);
            //try to go to the left
            if (curr.j > 0) {
                CoordSide nb = new CoordSide(curr.i, curr.j - 1, "R");
                if (!visited.contains(nb)) {
                    long distToNb = Long.MAX_VALUE;
                    if (curr.side.equals("R") && costs.containsKey(Dirs.LR)) {
                        distToNb = dist.get(curr) + costs.get(Dirs.LR);
                    }
                    if (curr.side.equals("D") && costs.containsKey(Dirs.LD)) {
                        distToNb = dist.get(curr) + costs.get(Dirs.LD);
                    }
                    if (curr.side.equals("U") && costs.containsKey(Dirs.LU)) {
                        distToNb = dist.get(curr) + costs.get(Dirs.LU);
                    }
                    if (distToNb < Long.MAX_VALUE) {
                        dist.put(nb, Math.min(dist.getOrDefault(nb, Long.MAX_VALUE), distToNb));
                        if (!pq.contains(nb)) {
                            pq.add(nb);
                        }
                    }
                }

            }
            //to the right
            if (curr.j < map.getFirst().length() - 1) {
                CoordSide nb = new CoordSide(curr.i, curr.j + 1, "L");
                if (!visited.contains(nb)) {
                    long distToNb = Long.MAX_VALUE;
                    if (curr.side.equals("L") && costs.containsKey(Dirs.LR)) {
                        distToNb = dist.get(curr) + costs.get(Dirs.LR);
                    }
                    if (curr.side.equals("D") && costs.containsKey(Dirs.DR)) {
                        distToNb = dist.get(curr) + costs.get(Dirs.DR);
                    }
                    if (curr.side.equals("U") && costs.containsKey(Dirs.UR)) {
                        distToNb = dist.get(curr) + costs.get(Dirs.UR);
                    }
                    if (distToNb < Long.MAX_VALUE) {
                        dist.put(nb, Math.min(dist.getOrDefault(nb, Long.MAX_VALUE), distToNb));
                        if (!pq.contains(nb)) {
                            pq.add(nb);
                        }
                    }
                }
            }
            //go up
            if (curr.i > 0) {
                CoordSide nb = new CoordSide(curr.i - 1, curr.j, "D");
                if (!visited.contains(nb)) {
                    long distToNb = Long.MAX_VALUE;
                    if (curr.side.equals("R") && costs.containsKey(Dirs.UR)) {
                        distToNb = dist.get(curr) + costs.get(Dirs.UR);
                    }
                    if (curr.side.equals("D") && costs.containsKey(Dirs.UD)) {
                        distToNb = dist.get(curr) + costs.get(Dirs.UD);
                    }
                    if (curr.side.equals("L") && costs.containsKey(Dirs.LU)) {
                        distToNb = dist.get(curr) + costs.get(Dirs.LU);
                    }
                    if (distToNb < Long.MAX_VALUE) {
                        dist.put(nb, Math.min(dist.getOrDefault(nb, Long.MAX_VALUE), distToNb));
                        if (!pq.contains(nb)) {
                            pq.add(nb);
                        }
                    }
                }

            }
            //go down
            if (curr.i < map.size() - 1) {
                CoordSide nb = new CoordSide(curr.i + 1, curr.j, "U");
                if (!visited.contains(nb)) {
                    long distToNb = Long.MAX_VALUE;
                    if (curr.side.equals("R") && costs.containsKey(Dirs.DR)) {
                        distToNb = dist.get(curr) + costs.get(Dirs.DR);
                    }
                    if (curr.side.equals("L") && costs.containsKey(Dirs.LD)) {
                        distToNb = dist.get(curr) + costs.get(Dirs.LD);
                    }
                    if (curr.side.equals("U") && costs.containsKey(Dirs.UD)) {
                        distToNb = dist.get(curr) + costs.get(Dirs.UD);
                    }
                    if (distToNb < Long.MAX_VALUE) {
                        dist.put(nb, Math.min(dist.getOrDefault(nb, Long.MAX_VALUE), distToNb));
                        if (!pq.contains(nb)) {
                            pq.add(nb);
                        }
                    }
                }

            }
        }
        return diam;
    }

    public static long recursiveTraversal(Map<Character, Map<Dirs, Long>> tileToCosts, List<String> map, Dirs dir) {
        long res = Long.MAX_VALUE;
        //start from each left entrance
        for (int i = 0; i < map.size(); i++) {
            CoordSide start = new CoordSide(i, 0, "L");

        }
        if (dir.equals(Dirs.LR) || dir.equals(Dirs.LU) || dir.equals(Dirs.LD)) {
            for (int i = 0; i < map.size(); i++) {
                CoordSide start = new CoordSide(i, 0, "L");
                long diam = dijkstra(tileToCosts, map, dir, start);
                if (diam < res) {
                    res = diam;
                }
            }
        }
        if (dir.equals(Dirs.UD) || dir.equals(Dirs.UR)) {
            for (int j = 0; j < map.getFirst().length(); j++) {
                CoordSide start = new CoordSide( 0, j, "U");
                long diam = dijkstra(tileToCosts, map, dir, start);
                if (diam < res) {
                    res = diam;
                }
            }
        }
        if (dir.equals(Dirs.DR)) {
            for (int j = 0; j < map.getFirst().length(); j++) {
                CoordSide start = new CoordSide( map.size() - 1, j, "D");
                long diam = dijkstra(tileToCosts, map, dir, start);
                if (diam < res) {
                    res = diam;
                }
            }
        }
        return res;
    }

    public static Map<Dirs, Long> processMundane(List<String> map, Coordinate leftUpper) {
        Map<Dirs, Long> dirs = new HashMap<>();
        if (map.get(leftUpper.i).charAt(0) != '.') {
            System.out.println("Wrong assumption");
        }
        bfsMundane(map, dirs, new Coordinate(leftUpper.i, 0));
        if (map.get(0).charAt(leftUpper.j) != '.') {
            System.out.println("Wrong assumption");
        }
        bfsMundane(map, dirs, new Coordinate(0, leftUpper.j));
        if (map.getLast().charAt(leftUpper.j) != '.') {
            System.out.println("Wrong assumption");
        }
        bfsMundane(map, dirs, new Coordinate(map.size() - 1, leftUpper.j));
        return dirs;
    }

    public static Map<Character, Map<Dirs, Long>> processTiles(Map<Character, Karte> maps, Coordinate leftUpper) {
        Map<Character, Map<Dirs, Long>> tiles = new HashMap<>();
        for (Character tile : maps.keySet()) {
            Map<Dirs, Long> dirs = processMundane(maps.get(tile).mundane, leftUpper);
            tiles.put(tile, dirs);
        }
        return tiles;
    }

    public static Coordinate findEntrances(List<String> map) {
        //start with the left
        int left = 0;
        while (left < map.size() && map.get(left).charAt(0) != '.') {
            left++;
        }
        if (left == 0 || left == map.size() - 1) {
            System.out.println("Danger!");
        }
        //now let's find the upper entrance
        int upper = 0;
        while (upper < map.getFirst().length() && map.get(0).charAt(upper) != '.') {
            upper++;
        }
        if (upper == 0 || upper == map.getFirst().length() - 1) {
            System.out.println("Danger!");
        }
        return new Coordinate(left, upper);
    }

    public static void main(String[] args) {
        try {
            Map<Character, Karte> maps = parseInput("src/main/resources/input.txt");
            //find left - upper - right - bottom entrances on one of the tiles
            //hypothesis -- they do coincide everywhere, also left.i = right.i and upper.j = bottom.j
            Coordinate leftUpper = findEntrances(maps.get('T').mundane);
            Map<Character, Map<Dirs, Long>> tileToCosts = processTiles(maps, leftUpper);
            int reps = 9;
            for (int i = 0; i < reps; i++) {
                Map<Character, Map<Dirs, Long>> newTileToCosts = new HashMap<>();
                for (Character tile : tileToCosts.keySet()) {
                    Map<Dirs, Long> newCosts = new HashMap<>();
                    for (Dirs dir : Dirs.values()) {
                        long res = recursiveTraversal(tileToCosts, maps.get(tile).recursive, dir);
                        if (res < Long.MAX_VALUE) {
                            newCosts.put(dir, res);
                        }
                    }
                    newTileToCosts.put(tile, newCosts);
                }
                //System.out.println(newTileToCosts);
                tileToCosts = newTileToCosts;
            }
            System.out.println(tileToCosts.get('T').get(Dirs.LR) - 1);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}
