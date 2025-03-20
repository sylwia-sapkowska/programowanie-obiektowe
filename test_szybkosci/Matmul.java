import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.StringTokenizer;

public class Matmul {
    public static void main(String[] args) {
        try {
            solve();
        }
        catch (IOException e) {
            e.printStackTrace();
            System.exit(5);
        }
    }

    private static void solve() throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        String line = reader.readLine(); // reads line from the standard input
        StringTokenizer tokenizer = new StringTokenizer(line); // splits string on whitespace
        int n = Integer.parseInt(tokenizer.nextToken());
        int[][] a = new int[n][n];
        int[][] b = new int[n][n];
        int[][] c = new int[n][n];
        for (int i = 0; i<n; i++){
            line = reader.readLine();
            tokenizer = new StringTokenizer(line);
            for (int j = 0; j<n; j++){
                a[i][j] = Integer.parseInt(tokenizer.nextToken());
            }
        }
        for (int i = 0; i<n; i++){
            line = reader.readLine();
            tokenizer = new StringTokenizer(line);
            for (int j = 0; j<n; j++){
                b[i][j] = Integer.parseInt(tokenizer.nextToken());
            }
        }
        for (int i = 0; i<n; i++) {
            for (int j = 0; j < n; j++) {
                for (int k = 0; k < n; k++) {
                    c[i][j] += a[i][k] * b[k][j];
                }
            }
        }
        int Trace = 0;
        for (int i = 0; i<n; i++) {
            Trace += c[i][i];
        }
        System.out.println(Trace);
        /*
        for (int i = 0; i<n; i++){
            for (int j = 0; j<n; j++){
                System.out.printf("%d ", c[i][j]);
            }
            System.out.printf("\n");
        }
        */

    }
}