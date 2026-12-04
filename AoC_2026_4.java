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

    public static boolean testN(String s, int n) {
        if (n >= s.length()) {
            return true;
        }
        char[] motifs = new char[n];
        for (int i = 0; i < n; i++) {
            for (int j = i; j < s.length(); j += n) {
                if (s.charAt(j) != '?') {
                    if (motifs[i] >= 'a' && motifs[i] <= 'z') {
                        if (s.charAt(j) != motifs[i]) {
                            return false;
                        }
                    } else {
                        motifs[i] = s.charAt(j);
                    }
                }
            }
        }
        return true;
    }


    public static int solveFirstPart(List<String> barcodes) {
        int res = 0;
        for (String barcode : barcodes) {
            boolean costFound = false;
            int cost = 1;
            while (!costFound && cost < barcodes.size()) {
                if (testN(barcode, cost)) {
                    costFound = true;
                } else {
                    cost++;
                }
            }
            res += cost;
        }
        return res;
    }

    public static int solveSecondPart(List<String> barcodes) {
        StringBuilder longBarcodeBuilder = new StringBuilder();
        for (String barcode : barcodes) {
            longBarcodeBuilder.append(barcode);
        }
        String longBarcode = longBarcodeBuilder.toString();
        boolean costFound = false;
        int cost = 1;
        while (!costFound && cost < longBarcode.length()) {
            if (testN(longBarcode, cost)) {
                costFound = true;
            } else {
                cost++;
            }
        }

        return cost;
    }

    public static void main(String[] args) {
        try {
            List<String> barcodes = parseInput("src/main/resources/input.txt");
            System.out.println("Part I");
            System.out.println(solveFirstPart(barcodes));
            System.out.println("Part II");
            System.out.println(solveSecondPart(barcodes));
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}