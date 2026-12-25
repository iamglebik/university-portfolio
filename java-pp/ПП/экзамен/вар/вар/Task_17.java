import java.util.Random;
import java.util.Scanner;

public class Task_17 {

    static int[][] getMatrix(int n) {
        int[][] matrix = new int[n][n];
        Random random = new Random();
        for (int i = 0; i < n; ++i)
            for (int j = 0; j < n; ++j)
                matrix[i][j] = random.nextInt(2 * n + 1) - n;
        return matrix;
    }

    static int[][] transposeMatrix(int[][] matrix) {
        int n = matrix.length;
        int[][] transposed = new int[n][n];
        for (int i = 0; i < n; ++i)
            for (int j = 0; j < n; ++j)
                transposed[j][i] = matrix[i][j];
        return transposed;
    }

    static void printMatrix(int[][] matrix) {
        for (int i = 0; i < matrix.length; ++i) {
            for (int j = 0; j < matrix[i].length; ++j)
                System.out.printf("%4d ", matrix[i][j]);
            System.out.println();
        }
    }

    public static void main(String[] args) {
        System.out.println("Enter matrix dimension:");
        Scanner in = new Scanner(System.in);
        int n = 0;
        while (true) {
            try {
                n = in.nextInt();
                if (n <= 1)
                    throw new IllegalArgumentException("Matrix dimension must be greater than 1");
                break;
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage() + "\nTry again...");
                in.nextLine();
            }
        }
        in.close();

        int[][] matrix = getMatrix(n);
        System.out.println("Original matrix:");
        printMatrix(matrix);

        int[][] transposedMatrix = transposeMatrix(matrix);
        System.out.println("\nTransposed matrix:");
        printMatrix(transposedMatrix);

        System.out.println("The end.");
    }
}