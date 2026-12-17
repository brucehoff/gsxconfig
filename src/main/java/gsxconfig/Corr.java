package gsxconfig;

import java.util.Random;

public class Corr {
    private static final double ccThresh = 0.0016699999999999493;
    private static final int numVectors = 1000;
    private static final int vectorLength = 1000;

    public static void main(String[] args) throws Exception {
        o("Generating random data...");
        double[][] data = new double[numVectors][vectorLength];
        Random r = new Random();

        for (int i = 0; i < numVectors; i++) {
            for (int j = 0; j < vectorLength; j++) {
                data[i][j] = r.nextGaussian();
            }
        }

        o("...done.  Computing and counting correlations bet. " + numVectors * (numVectors - 1) / 2 + " pairs...");
        double[][] normed = new double[numVectors][vectorLength];
        o("Vector length\tfrac w/ cc>" + ccThresh);

        for (int i : new int[]{10, 50, 100, 200, 300, 400, 500, 600, 700, 800, 900, 1000}) {
            for (int j = 0; j < numVectors; j++) {
                normalizeInto(data[j], normed[j], i);
            }

            int count = 0;
            int highCC = 0;

            for (int j = 0; j < numVectors - 1; j++) {
                for (int k = j + 1; k < numVectors; k++) {
                    double corr = dot(normed[j], normed[k], i);
                    count++;
                    if (Math.abs(corr) > ccThresh) {
                        highCC++;
                    }
                }
            }

            double frac = (double)highCC / (double)count;
            o(i + "\t" + frac);
        }

        o("...done.");
    }

    private static void normalizeInto(double[] x, double[] ans, int n) {
        if (x == null || x.length < n || ans.length < n) {
            throw new IllegalArgumentException();
        }
        double mean = mean(x, n);
        double normSq = 0.0;

        for (int i = 0; i < n; i++) {
            normSq += (x[i] - mean) * (x[i] - mean);
        }

        for (int i = 0; i < n; i++) {
            ans[i] = (x[i] - mean) / Math.sqrt(normSq);
        }
    }

    private static double corr(double[] x, double[] y, int n) {
        double[] xn = normalize(x, n);
        double[] yn = normalize(y, n);
        return dot(xn, yn, n);
    }

    private static double[] normalize(double[] x, int n) {
        if (x == null || x.length < n) {
            throw new IllegalArgumentException();
        }
        double[] demeaned = new double[n];
        double mean = mean(x, n);

        for (int i = 0; i < n; i++) {
            demeaned[i] = x[i] - mean;
        }

        double[] ans = new double[n];
        double norm = Math.sqrt(dot(demeaned, demeaned, n));

        for (int i = 0; i < n; i++) {
            ans[i] = demeaned[i] / norm;
        }

        return ans;
    }

    private static double mean(double[] x, int n) {
        if (x == null || x.length < n) {
            throw new IllegalArgumentException();
        }
        double sum = 0.0;

        for (int i = 0; i < n; i++) {
            sum += x[i];
        }

        return sum / n;
    }

    private static double dot(double[] x, double[] y, int n) {
        if (x == null || y == null) {
            throw new IllegalArgumentException();
        }
        if (x.length < n || y.length < n) {
            throw new IllegalArgumentException();
        }
        double ans = 0.0;

        for (int i = 0; i < n; i++) {
            ans += x[i] * y[i];
        }

        return ans;
    }

    private static void o(Object s) {
        System.out.println(s);
    }
}
