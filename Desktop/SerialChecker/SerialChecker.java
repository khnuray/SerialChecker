    import java.util.Scanner;

public class SerialChecker {
    public static void main(String[] args) {
        int[] time = new int[1000];
        int[] transaction = new int[1000];
        String[] type = new String[1000];
        String[] item = new String[1000];
        int[][] graph = new int[100][100];
        int n = 0, t = 0;


        Scanner sc = new Scanner(System.in);
        while (sc.hasNext()) {
            String input = sc.next();
            if (input.equals("T")) {
                t++;
            } else {
                
                int comma = input.indexOf(',');
                time[n] = Integer.parseInt(input.substring(0, comma).trim());
                int open = input.indexOf('(', comma + 1);
                type[n] = input.substring(comma + 1, open);
                int close = input.indexOf(')', open + 1);
                item[n] = input.substring(open + 1, close);
                transaction[n] = t - 1;
                n++;
            }
        }

        // Find conflicts
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (time[i] < time[j]
                        && transaction[i] != transaction[j]
                        && item[i].equals(item[j])
                        && (type[i].equals("WRITE") || type[j].equals("WRITE"))) {
                    graph[transaction[i]][transaction[j]] = 1;
                }
            }
        }

        // Find indirect connections
        for (int k = 0; k < t; k++) {
            for (int i = 0; i < t; i++) {
                for (int j = 0; j < t; j++) {
                    if (graph[i][k] == 1 && graph[k][j] == 1) {
                        graph[i][j] = 1;
                    }
                }
            }
        }

        // Check for cycles
        for (int i = 0; i < t; i++) {
            if (graph[i][i] == 1) {
                System.out.println("0");
                return;
            }
        }
        System.out.println("1");
    }
}


