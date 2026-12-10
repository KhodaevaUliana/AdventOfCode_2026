import java.io.BufferedReader;
import java.io.FileReader;
import java.util.*;

public class Main {

    static class Coordinate {
        int x;
        int y;
        int dist;

        public Coordinate(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public String toString() {
            return "{" + x + "," + y + "} " + dist;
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

    static class State {
        List<Coordinate> robots;
        int dist;
        int toGoals;

        State(List<Coordinate> robots, int dist) {
            this.robots = robots;
            this.dist = dist;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof State state)) return false;
            return Objects.equals(robots, state.robots);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(robots);
        }

        @Override
        public String toString() {
            return "State{" +
                    "robots=" + robots +
                    ", dist=" + dist +
                    '}';
        }
    }

    //calculates distance to the goals (L1-metrics)
    //we make use of the input properties: we read off robots in the same order as their goals
    public static int calculateToGoals(List<Coordinate> robots, List<Coordinate> goals) {
        int dist = 0;
        for (int i = 0; i < robots.size(); i++) {
            dist += Math.abs(goals.get(i).x - robots.get(i).x);
            dist += Math.abs(goals.get(i).y - robots.get(i).y);
        }
        return dist;
    }


    public static int processRegionPartTwo(List<String> grid) {
        List<Coordinate> robots = new ArrayList<>();
        List<Coordinate> goals = new ArrayList<>();
        for (int i = 0; i < grid.size(); i++) {
            for (int j = 0; j < grid.getFirst().length(); j++) {
                if (grid.get(i).charAt(j) == '@') {
                    robots.add(new Coordinate(i, j));
                } else if (grid.get(i).charAt(j) == 'S') {
                    goals.add(new Coordinate(i, j));
                }
            }
        }
        int res = 0;
        Set<State> visited = new HashSet<>();
        //low-key A-start. Becomes exact without taking into account state.toGoals, but state,toGoals accelerates the search,
        //especially when there are a lot of robots. state.toGoals alone would not provide us with the optimal results.
        //state.dist : state.toGoals = 5 : 1 is pure heuristics.
        PriorityQueue<State> queue = new PriorityQueue<>(Comparator.comparing(state -> state.toGoals + 5 * state.dist));

        State start = new State(robots, 0);
        start.toGoals = calculateToGoals(start.robots, goals);
        visited.add(start);
        queue.add(start);
        boolean goalReached = false;
        while (!queue.isEmpty() && !goalReached) {
            State currState = queue.poll();
            if (goals.equals(currState.robots)) {
                res += currState.dist;
                goalReached = true;
            } else {
                List<Coordinate> directions = List.of(new Coordinate(0,1),
                        new Coordinate(0,-1), new Coordinate(1,0),
                        new Coordinate(-1,0));
                for (Coordinate dir : directions) {
                    List<Coordinate> newRobots = new ArrayList<>();
                    for (Coordinate robot : currState.robots) {
                        int newX = robot.x + dir.x;
                        int newY = robot.y + dir.y;
                        if (newX >= 0 && newX < grid.size()
                                && newY >= 0 && newY < grid.getFirst().length()
                                && grid.get(newX).charAt(newY) != '#') {
                            newRobots.add(new Coordinate(newX, newY));
                        } else {
                            newRobots.add(robot);
                        }
                    }
                    State newState = new State(newRobots, currState.dist + 1);
                    if (!visited.contains(newState)) {
                        newState.toGoals = calculateToGoals(newState.robots, goals);
                        visited.add(newState);
                        queue.add(newState);
                    }
                }

            }
        }
        return res;

    }

    public static int processRegionPartOne(List<String> grid) {
        List<Coordinate> robots = new ArrayList<>();
        List<Coordinate> goals = new ArrayList<>();
        for (int i = 0; i < grid.size(); i++) {
            for (int j = 0; j < grid.getFirst().length(); j++) {
                if (grid.get(i).charAt(j) == '@') {
                    robots.add(new Coordinate(i, j));
                } else if (grid.get(i).charAt(j) == 'S') {
                    goals.add(new Coordinate(i, j));
                }
            }
        }
        int res = 0;
        for (Coordinate robot : robots) {
            Set<Coordinate> visited = new HashSet<>();
            Queue<Coordinate> queue = new ArrayDeque<>();
            visited.add(robot);
            queue.add(robot);
            boolean goalReached = false;
            while (!queue.isEmpty() && !goalReached) {
                Coordinate curr = queue.poll();
                if (goals.contains(curr)) {
                    res += curr.dist;
                    goalReached = true;
                } else {
                    if (curr.x > 0) {
                        if (grid.get(curr.x - 1).charAt(curr.y) != '#') {
                            Coordinate neighbour = new Coordinate(curr.x - 1, curr.y);
                            if (!visited.contains(neighbour)) {
                                neighbour.dist = curr.dist + 1;
                                visited.add(neighbour);
                                queue.add(neighbour);
                            }
                        }
                    }
                    if (curr.x < grid.size() - 1) {
                        if (grid.get(curr.x + 1).charAt(curr.y) != '#') {
                            Coordinate neighbour = new Coordinate(curr.x + 1, curr.y);
                            if (!visited.contains(neighbour)) {
                                neighbour.dist = curr.dist + 1;
                                visited.add(neighbour);
                                queue.add(neighbour);
                            }
                        }
                    }
                    if (curr.y > 0) {
                        if (grid.get(curr.x).charAt(curr.y - 1) != '#') {
                            Coordinate neighbour = new Coordinate(curr.x, curr.y - 1);
                            if (!visited.contains(neighbour)) {
                                neighbour.dist = curr.dist + 1;
                                visited.add(neighbour);
                                queue.add(neighbour);
                            }
                        }
                    }
                    if (curr.y < grid.getFirst().length() - 1) {
                        if (grid.get(curr.x).charAt(curr.y + 1) != '#') {
                            Coordinate neighbour = new Coordinate(curr.x, curr.y + 1);
                            if (!visited.contains(neighbour)) {
                                neighbour.dist = curr.dist + 1;
                                visited.add(neighbour);
                                queue.add(neighbour);
                            }
                        }
                    }
                }
            }
        }
        //System.out.println(res);
        return res;

    }


    public static void main(String[] args) {
        try {
            BufferedReader in = new BufferedReader(
                    new FileReader("src/main/resources/input.txt"));
            String str = in.readLine();
            long prodResPartOne = 1L;
            long prodResPartTwo = 1L;
            while (str != null) {
                List<String> grid = new ArrayList<>();
                grid.add(str);
                str = in.readLine();
                while (str != null && !str.isEmpty()) {
                    grid.add(str);
                    str = in.readLine();
                }
                int resOne = processRegionPartOne(grid);
                int resTwo = processRegionPartTwo(grid);
                prodResPartOne *= (long) resOne;
                prodResPartTwo *= (long) resTwo;
                while (str != null && str.isEmpty()) {
                    str = in.readLine();
                }
            }
            System.out.println("Part I");
            System.out.println(prodResPartOne);
            System.out.println("Part II");
            System.out.println(prodResPartTwo);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}