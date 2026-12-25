package university_pp;
import java.util.Scanner;
import java.util.Random;
import java.util.Date;

public class Matrix {
    public static void main(String args[]) {
        System.out.print("Enter n: ");
        Scanner in = new Scanner(System.in);
        int n = in.nextInt();
        in.close();
        
        if (n <= 1) {
            System.err.println("Invalid n value, require n > 1");
            System.exit(1);
        }
        
        Random rnd = new Random((new Date()).getTime());
        int[][] arr = new int[n][n];
        
        System.out.println("Source matrix:");
        for(int i = 0; i < n; i++) {
            for(int j = 0; j < n; j++) {
                arr[i][j] = rnd.nextInt(2 * n + 1) - n;
                System.out.printf("%4d", arr[i][j]);
            }
            System.out.println();
        }
        
        int maxUpperLeft = Integer.MIN_VALUE;
        int maxUpperRight = Integer.MIN_VALUE;
        int maxLowerLeft = Integer.MIN_VALUE;
        int maxLowerRight = Integer.MIN_VALUE;
        
        for(int i = 0; i < n; i++) {
            for(int j = 0; j < n; j++) {
                boolean isMainDiagonal = (i == j);
                boolean isAntiDiagonal = (i + j == n - 1);
                
                if (isMainDiagonal || isAntiDiagonal) continue;
                
                if (i < j && i + j < n - 1) {
                    if (arr[i][j] > maxUpperLeft) {
                        maxUpperLeft = arr[i][j];
                    }
                }
                else if (i < j && i + j > n - 1) {
                    if (arr[i][j] > maxUpperRight) {
                        maxUpperRight = arr[i][j];
                    }
                }
                else if (i > j && i + j < n - 1) {
                    if (arr[i][j] > maxLowerLeft) {
                        maxLowerLeft = arr[i][j];
                    }
                }
                else if (i > j && i + j > n - 1) {
                    if (arr[i][j] > maxLowerRight) {
                        maxLowerRight = arr[i][j];
                    }
                }
            }
        }
        
        System.out.println("\nResults:");
        System.out.println("Max in upper-left triangle: " + 
            (maxUpperLeft == Integer.MIN_VALUE ? "No elements" : maxUpperLeft));
        System.out.println("Max in upper-right triangle: " + 
            (maxUpperRight == Integer.MIN_VALUE ? "No elements" : maxUpperRight));
        System.out.println("Max in lower-left triangle: " + 
            (maxLowerLeft == Integer.MIN_VALUE ? "No elements" : maxLowerLeft));
        System.out.println("Max in lower-right triangle: " + 
            (maxLowerRight == Integer.MIN_VALUE ? "No elements" : maxLowerRight));
    }
}