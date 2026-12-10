import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;
import java.util.StringTokenizer;

public class Main {

    static int N, M;

    static int[][] city;

    static List<int[]> hospitals = new ArrayList<>();
    static boolean[] visited;

    static int hospitalCnt = 0;
    static int virusCnt = 0;

    static int[] dr = { 1, -1, 0, 0 };
    static int[] dc = { 0, 0, 1, -1 };

    static int minTime = Integer.MAX_VALUE;

    public static void main(String[] args) throws NumberFormatException, IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        StringTokenizer st = new StringTokenizer(br.readLine());
        N = Integer.parseInt(st.nextToken());
        M = Integer.parseInt(st.nextToken());

        city = new int[N][N];

        for (int i = 0; i < N; i++) {
            st = new StringTokenizer(br.readLine());
            for (int j = 0; j < N; j++) {
                // 0: 바이러스, 1: 벽, 2: 병원
                city[i][j] = Integer.parseInt(st.nextToken());

                if (city[i][j] == 0) {
                    virusCnt++;
                } else if (city[i][j] == 2) {
                    hospitals.add(new int[] { i, j });
                }
            }
        }

        hospitalCnt = hospitals.size();
        visited = new boolean[hospitalCnt];

        if (virusCnt == 0) {
            System.out.println(0);
            return;
        }

        dfs(0, 0); // M개의 병원 선택

        System.out.println(minTime == Integer.MAX_VALUE ? -1 : minTime);
    }

    // 병원 고르기
    private static void dfs(int start, int depth) {
        if (depth == M) {
            minTime = Math.min(measureTime(), minTime);
            return;
        }

        for (int i = start; i < hospitalCnt; i++) {
            visited[i] = true;
            dfs(i + 1, depth + 1);
            visited[i] = false;
        }
    }

    // 현재 골라진 조합으로 바이러스를 전부 없애는 데 걸리는 시간 측정
    private static int measureTime() {
        Queue<int[]> queue = new ArrayDeque<>();

        // 백신 도달 시간 및 방문 여부 관리
        int[][] removeTime = new int[N][N];
        for (int i = 0; i < N; i++) {
            Arrays.fill(removeTime[i], -1);
        }

        for (int i = 0; i < hospitalCnt; i++) {
            if (visited[i]) {
                int[] h = hospitals.get(i);
                
                removeTime[h[0]][h[1]] = 0;
                queue.offer(new int[] { h[0], h[1] });
            }
        }

        int removedCnt = 0;
        int time = 0;

        while (!queue.isEmpty()) {
            int[] cur = queue.poll();

            int r = cur[0];
            int c = cur[1];

            for (int i = 0; i < 4; i++) {

                int nr = r + dr[i];
                int nc = c + dc[i];

                if (nr < 0 || nr >= N || nc < 0 || nc >= N) {
                    continue;
                }

                // 벽은 통과할 수 없음
                if (city[nr][nc] == 1) {
                    continue;
                }

                // 이미 방문
                if (removeTime[nr][nc] != -1) {
                    continue;
                }

                removeTime[nr][nc] = removeTime[r][c] + 1;
                queue.offer(new int[] { nr, nc });

                // 바이러스 제거
                if (city[nr][nc] == 0) {
                    removedCnt++;
                    time = removeTime[nr][nc];

                    if (removedCnt == virusCnt) {
                        return time;
                    }
                }
            }
        }

        return Integer.MAX_VALUE;
    }

}