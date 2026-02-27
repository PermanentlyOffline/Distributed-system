package finki.distributed;

public class GaussianElimination {

    public static double[] solve(double[][] matrix, double[] vector) {
        int n = matrix.length;

        // Copy
        double[][] a = new double[n][n];
        double[] b = new double[n];

        for (int i = 0; i < n; i++) {
            System.arraycopy(matrix[i], 0, a[i], 0, n);
            b[i] = vector[i];
        }

        // Forward elimination
        for (int i = 0; i < n; i++) {
            // Find max pivot
            int maxRow = i;
            for (int k = i + 1; k < n; k++) {
                if (Math.abs(a[k][i]) > Math.abs(a[maxRow][i])) {
                    maxRow = k;
                }
            }

            // Swap
            double[] tempRow = a[i];
            a[i] = a[maxRow];
            a[maxRow] = tempRow;

            double tempVal = b[i];
            b[i] = b[maxRow];
            b[maxRow] = tempVal;

            // Check for singular
            if (Math.abs(a[i][i]) < 1e-10) {
                throw new IllegalArgumentException("Matrix is singular");
            }

            // Eliminate
            for (int k = i + 1; k < n; k++) {
                double factor = a[k][i] / a[i][i];
                for (int j = i; j < n; j++) {
                    a[k][j] -= factor * a[i][j];
                }
                b[k] -= factor * b[i];
            }
        }

        // Back substitution
        double[] x = new double[n];
        for (int i = n - 1; i >= 0; i--) {
            double sum = b[i];
            for (int j = i + 1; j < n; j++) {
                sum -= a[i][j] * x[j];
            }
            x[i] = sum / a[i][i];
        }

        return x;
    }
}