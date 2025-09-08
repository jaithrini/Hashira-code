import java.io.*;
import java.math.BigInteger;
import java.nio.file.*;
import java.util.*;
import com.google.gson.*;

// Rational number class with BigInteger
class Rational {
    BigInteger n, d;
    Rational(BigInteger n, BigInteger d) {
        if (d.equals(BigInteger.ZERO)) throw new RuntimeException("Denominator 0");
        if (d.signum() < 0) { n = n.negate(); d = d.negate(); }
        BigInteger g = n.gcd(d);
        this.n = n.divide(g);
        this.d = d.divide(g);
    }
    Rational(BigInteger n) { this(n, BigInteger.ONE); }
    Rational add(Rational r){ return new Rational(this.n.multiply(r.d).add(r.n.multiply(this.d)), this.d.multiply(r.d)); }
    Rational sub(Rational r){ return new Rational(this.n.multiply(r.d).subtract(r.n.multiply(this.d)), this.d.multiply(r.d)); }
    Rational mul(Rational r){ return new Rational(this.n.multiply(r.n), this.d.multiply(r.d)); }
    Rational div(Rational r){ return new Rational(this.n.multiply(r.d), this.d.multiply(r.n)); }
    boolean isZero(){ return n.equals(BigInteger.ZERO); }
    public String toString(){ return d.equals(BigInteger.ONE) ? n.toString() : n.toString() + "/" + d.toString(); }
}

public class Main {
    // convert value string in given base → BigInteger
    static BigInteger parseInBase(String val, int base){
        return new BigInteger(val, base);
    }

    public static void main(String[] args) throws Exception {
        // read JSON file
        String raw = Files.readString(Paths.get("input.json"));
        JsonObject job = JsonParser.parseString(raw).getAsJsonObject();

        int k = job.getAsJsonObject("keys").get("k").getAsInt();
        int m = k - 1;

        // collect numeric keys
        List<Integer> keys = new ArrayList<>();
        for (String key : job.keySet()) {
            if (key.equals("keys")) continue;
            if (key.matches("\\d+")) keys.add(Integer.parseInt(key));
        }
        Collections.sort(keys);

        if (keys.size() < k) {
            System.err.println("Need at least k entries");
            return;
        }

        // build system
        Rational[][] A = new Rational[k][m+2];
        for (int i = 0; i < k; i++) {
            int x = keys.get(i);
            JsonObject obj = job.getAsJsonObject(String.valueOf(x));
            int base = obj.get("base").getAsInt();
            String valStr = obj.get("value").getAsString();
            BigInteger y = parseInBase(valStr, base);

            BigInteger p = BigInteger.ONE;
            for (int deg = 0; deg <= m; deg++) {
                A[i][deg] = new Rational(p);
                p = p.multiply(BigInteger.valueOf(x));
            }
            A[i][m+1] = new Rational(y);
        }

        // Gaussian elimination
        for (int col = 0; col <= m; col++) {
            int pivot = col;
            while (pivot < k && A[pivot][col].isZero()) pivot++;
            if (pivot == k) throw new RuntimeException("Singular system");
            if (pivot != col) {
                Rational[] tmp = A[col]; A[col] = A[pivot]; A[pivot] = tmp;
            }
            Rational pivVal = A[col][col];
            for (int j = col; j <= m+1; j++) A[col][j] = A[col][j].div(pivVal);
            for (int r = 0; r < k; r++) {
                if (r == col) continue;
                Rational factor = A[r][col];
                if (factor.isZero()) continue;
                for (int j = col; j <= m+1; j++) {
                    A[r][j] = A[r][j].sub(A[col][j].mul(factor));
                }
            }
        }

        // print coefficients
        for (int i = 0; i <= m; i++) {
            System.out.println(A[i][m+1]);
        }
    }
}
