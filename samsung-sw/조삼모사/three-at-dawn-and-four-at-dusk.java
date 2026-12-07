import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.StringTokenizer;

public class Main {

    static int N;
    
    static int[][] P;
    static boolean[] visited;
    
    static int minDiff = Integer.MAX_VALUE;

    public static void main(String[] args) throws NumberFormatException, IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        N = Integer.parseInt(br.readLine());

        P = new int[N][N];
        visited = new boolean[N];

        for (int i = 0; i < N; i++) {
            StringTokenizer st = new StringTokenizer(br.readLine());
            for (int j = 0; j < N; j++) {
                P[i][j] = Integer.parseInt(st.nextToken());
            }
        }

        // 아침과 저녁 업무 강도 차이 최소화
        for(int i=0; i<N; i++) {
            dfs(i, 0);
        }
        
        System.out.println(minDiff);
    }
    
    static void dfs(int i, int depth) {
        if(depth == N/2) {
            minDiff = Math.min(minDiff, calcDiff());
            return;
        }
        
        visited[i] = true;
        
        for(int j=i+1; j<N; j++) {
            dfs(j, depth+1);
        }
        
        visited[i] = false;
    }
    
    static int calcDiff() {
        
        int day = 0;
        int night = 0;
        
        for(int i=0; i<N; i++) {
            for(int j=i+1; j<N; j++) {
                if(visited[i] && visited[j]) {
                    day += P[i][j] + P[j][i];
                } else if(!visited[i] && !visited[j]) {
                    night += P[i][j] + P[j][i];
                }
            }
        }
        
        return Math.abs(day-night);
    }
}