import java.io.BufferedReader;
import java.io.FileReader;
import java.util.*;
import java.util.function.LongPredicate;
import java.util.function.LongUnaryOperator;

public class Main {

    public static List<String> parseInput(String fileName) throws Exception {
        BufferedReader in = new BufferedReader(
                new FileReader(fileName));
        String line = in.readLine();
        List<String> arr = new ArrayList<>();
        while (line != null) {
            arr.add(line);
            line = in.readLine();
        }
        return arr;
    }

    //can be done more beautifully with functions, but I'm too lazy for that
    public static long parseAndProcess(String line, long val) {
        //find the condition
        if (line.contains(" if ")) {
            String[] parts = line.split(" if ");
            //parse acc < number
            char sign = parts[1].charAt(4);
            if (sign == '>') {
                long num = Long.parseLong(parts[1].substring(6));
                if (val <= num) {
                    return val;
                }
            } else if (sign == '<') {
                long num = Long.parseLong(parts[1].substring(6));
                if (val >= num) {
                    return val;
                }
            } else {
                System.out.println("Parsing error!");
            }
            //now, if we have not returned yet, focus on the command
            line = parts[0];
        }
        //cut off the boring part "acc = "
        line = line.substring(6);
        if (line.contains(" - ")) {
            String[] parts = line.split(" - ");
            if (parts[0].equals("acc")) {
                //this is acc - num
                long num = Long.parseLong(parts[1]);
                return val - num;
            } else {
                //this is num = acc
                long num = Long.parseLong(parts[0]);
                return num - val;
            }
        } else if (line.contains(" + ")) {
            String[] parts = line.split(" \\+ ");
            if (parts[0].equals("acc")) {
                //this is acc + num
                long num = Long.parseLong(parts[1]);
                return val + num;
            } else {
                //this is num + acc
                long num = Long.parseLong(parts[0]);
                return num + val;
            }
        } else {
            System.out.println("Parsing error");
            return -1;
        }
    }

    public static LongUnaryOperator makeReverseFunction(String line) {
        //cut off the boring part "acc = "
        line = line.substring(6);
        if (line.contains(" - ")) {
            String[] parts = line.split(" - ");
            if (parts[0].equals("acc")) {
                //this is acc' = acc - num, thus acc = acc' + num
                long num = Long.parseLong(parts[1]);
                return val -> val + num;
            } else {
                //this is acc' = num - acc, thus acc = num - acc'
                long num = Long.parseLong(parts[0]);
                return val -> num - val;
            }
        } else if (line.contains(" + ")) {
            String[] parts = line.split(" \\+ ");
            if (parts[0].equals("acc")) {
                //this is acc' = acc + num, thus acc = acc' - num
                long num = Long.parseLong(parts[1]);
                return val -> val - num;
            } else {
                //this is acc' = num + acc, thus acc = acc' - num
                long num = Long.parseLong(parts[0]);
                return val -> val - num;
            }
        } else {
            System.out.println("Parsing error");
            return x -> x;
        }
    }


    public static LongPredicate makeComparison(String line) {
        //parse acc < number
        char sign = line.charAt(4);
        if (sign == '>') {
            long num = Long.parseLong(line.substring(6));
            return x -> x > num;
        } else if (sign == '<') {
            long num = Long.parseLong(line.substring(6));
            return x -> x < num;
        } else {
            System.out.println("Parsing error!");
            return x -> x == x;
        }
    }

    static class Range {
        long left;
        long right;

        public Range(long left, long right) {
            this.left = left;
            this.right = right;
        }

        @Override
        public String toString() {
            return "{" + left + "," + right + "}";
        }
    }

    public static List<Range> mergeRanges(List<Range> ranges) {
        List<Range> res = new ArrayList<>();
        ranges.sort(Comparator.comparing(arr -> arr.left));
        Range curr = ranges.getFirst();
        for (int i = 1; i < ranges.size(); i++) {
            Range next = ranges.get(i);
            // overlapping or adjacent; the MAX_VALUE check avoids overflow in hi + 1
            if (next.left <= curr.right + 1) {
                curr = new Range(curr.left, Math.max(curr.right, next.right));
            } else {
                res.add(curr);
                curr = next;
            }
        }
        res.add(curr);
        return res;
    }

    public static List<Range> parseAndReverse(String line, List<Range> ranges) {
        String compare = "";
        if (line.contains(" if ")) {
            String[] parts = line.split(" if ");
            compare = parts[1];
            line = parts[0];
        }
        LongUnaryOperator func = makeReverseFunction(line);
        if (compare.isEmpty()) {
            List<Range> newRanges = new ArrayList<>();
            for (Range range : ranges) {
                long n1 = func.applyAsLong(range.left);
                long n2 = func.applyAsLong(range.right);
                newRanges.add(new Range(Math.min(n1, n2), Math.max(n1, n2)));
            }
            return newRanges;
        }
        //compare is not empty
        long num = Long.parseLong(compare.substring(6));
        LongPredicate comp = makeComparison(compare);
        List<Range> newRanges = new ArrayList<>();
        for (Range range : ranges) {
            if (!comp.test(range.left)) {
                if (!comp.test(range.right)) {
                    newRanges.add(range);
                } else {
                    newRanges.add(new Range(Math.min(range.left, num), Math.max(range.left, num)));
                }
            } else if (!comp.test(range.right)) {
                newRanges.add(new Range(Math.min(range.right, num), Math.max(range.right, num)));
            }
            long n1 = func.applyAsLong(range.left);
            long n2 = func.applyAsLong(range.right);
            if (comp.test(n1)) {
                if (comp.test(n2)) {
                    newRanges.add(new Range(Math.min(n1, n2), Math.max(n1, n2)));
                } else {
                    if (n1 > n2) {
                        newRanges.add(new Range(num + 1, n1));
                    } else {
                        newRanges.add(new Range(n1, num - 1));
                    }
                }
            } else if (comp.test(n2)) {
                if (n1 > n2) {
                    newRanges.add(new Range(n2, num - 1));
                } else {
                    newRanges.add(new Range(num + 1, n2));
                }
            }

        }
        newRanges = mergeRanges(newRanges);
        return newRanges;

    }

    public static long sumRanges(List<Range> ranges) {
        long len = 0L;
        for (Range range : ranges) {
            len += (range.right - range.left + 1);
        }
        return len;
    }

    public static void main(String[] args) {
        try {
            List<String> lines = parseInput("src/main/resources/input.txt");
            long val = 2026L;
            for (String line : lines) {
                val = parseAndProcess(line, val);
            }
            System.out.println("Part I");
            System.out.println(val);
            List<String> linesRev = lines.reversed();
            List<Range> ranges = new ArrayList<>();
            Range start = new Range(2026L, 2026L);
            ranges.add(start);

            for (String line : linesRev) {
                ranges = parseAndReverse(line, ranges);
            }
            System.out.println("Part II");
            System.out.println(sumRanges(ranges));
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}
