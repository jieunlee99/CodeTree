import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.StringTokenizer;

public class Main {

    static int N;
    static int[][] P;
    static boolean[] visited;

    static int minDiff = Integer.MAX_VALUE;

    public static void main(String[] args) throws IOException {

        BufferedReader br = new BufferedReader(
                new InputStreamReader(System.in));

        N = Integer.parseInt(br.readLine());

        P = new int[N][N];
        visited = new boolean[N];

        for (int i = 0; i < N; i++) {
            StringTokenizer st = new StringTokenizer(br.readLine());

            for (int j = 0; j < N; j++) {
                P[i][j] = Integer.parseInt(st.nextToken());
            }
        }

        // 0번 업무를 아침 업무로 고정
        // 아침과 저녁이 뒤집힌 중복 조합 제거
        visited[0] = true;

        dfs(1, 1);

        System.out.println(minDiff);
    }

    static void dfs(int start, int depth) {

        // 이미 최솟값을 찾았다면 탐색 종료
        if (minDiff == 0) {
            return;
        }

        // 아침 업무를 N/2개 선택한 경우
        if (depth == N / 2) {
            minDiff = Math.min(minDiff, calcDiff());
            return;
        }

        // 남은 업무로 N/2개를 채울 수 없다면 종료
        if (N - start < N / 2 - depth) {
            return;
        }

        // 조합 탐색
        for (int i = start; i < N; i++) {

            // 업무 선택
            visited[i] = true;

            // 다음 업무 탐색
            dfs(i + 1, depth + 1);

            // 업무 선택 해제
            visited[i] = false;
        }
    }

    static int calcDiff() {

        int day = 0;
        int night = 0;

        // 중복되지 않는 업무 쌍 탐색
        for (int i = 0; i < N; i++) {
            for (int j = i + 1; j < N; j++) {

                // 두 업무 모두 아침 업무인 경우
                if (visited[i] && visited[j]) {
                    day += P[i][j] + P[j][i];
                }

                // 두 업무 모두 저녁 업무인 경우
                else if (!visited[i] && !visited[j]) {
                    night += P[i][j] + P[j][i];
                }
            }
        }

        // 아침과 저녁 업무 강도의 차이
        return Math.abs(day - night);
    }
}