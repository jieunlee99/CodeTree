import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.StringTokenizer;

public class Main {

    static int N, M, K, C;
    static int[][] map, herbicide;

    static int[] dr = { -1, -1, 0, 1, 1, 1, 0, -1 };
    static int[] dc = { 0, 1, 1, 1, 0, -1, -1, -1 };

    static int eradication = 0;

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        StringTokenizer st = new StringTokenizer(br.readLine());
        N = Integer.parseInt(st.nextToken()); // 격자 크기
        M = Integer.parseInt(st.nextToken()); // 박멸 진행 년수
        K = Integer.parseInt(st.nextToken()); // 제초제 확산 범위
        C = Integer.parseInt(st.nextToken()); // 제초제 남아있는 년수

        map = new int[N][N]; // 나무 수, 벽, 정보
        herbicide = new int[N][N]; // 제초제의 남은 기간

        for (int i = 0; i < N; i++) {
            st = new StringTokenizer(br.readLine());
            for (int j = 0; j < N; j++) {
                // -1: 벽, 0: 빈 칸, 양수: 나무
                map[i][j] = Integer.parseInt(st.nextToken());
            }
        }

        while (M-- > 0) {
            grow();
            reproduce();
            weed();
            decreaseHerbicide();
        }

        System.out.println(eradication);
    }

    private static int countEradication(int r, int c) {
        int cnt = map[r][c];

        for (int d = 1; d < 8; d += 2) {

            for (int k = 1; k <= K; k++) {
                int nr = r + dr[d] * k;
                int nc = c + dc[d] * k;

                if (!isInRange(nr, nc)) {
                    break;
                }

                if (map[nr][nc] <= 0) {
                    break;
                }

                cnt += map[nr][nc];
            }
        }

        return cnt;
    }

    private static void weed() {

        int maxCnt = 0;
        int mr = -1, mc = -1;

        // 각 칸 중 제초제를 뿌렸을 때 나무가 가장 많이 박멸되는 칸 찾기
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {

                if (map[i][j] <= 0) {
                    continue;
                }

                int cnt = countEradication(i, j);

                if (cnt > maxCnt) {
                    maxCnt = cnt;
                    mr = i;
                    mc = j;
                }
            }
        }

        if (mr == -1) {
            return;
        }

        // 제초제 뿌림
        spreadHerbicide(mr, mc);

        // 박멸된 나무 수 합
        eradication += maxCnt;
    }

    private static void decreaseHerbicide() {
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                if (herbicide[i][j] > 0) {
                    herbicide[i][j]--;
                }
            }
        }
    }

    private static void spreadHerbicide(int r, int c) {

        // 1. 현재 칸의 나무 제거 및 제초제 살포
        map[r][c] = 0;
        herbicide[r][c] = C + 1;

        // 2. 대각선 4방향으로 제초제 확산
        for (int d = 1; d < 8; d += 2) {

            for (int k = 1; k <= K; k++) {
                int nr = r + dr[d] * k;
                int nc = c + dc[d] * k;

                // 격자 밖이면 확산 종료
                if (!isInRange(nr, nc)) {
                    break;
                }

                // 제초제 유지 기간 갱신
                herbicide[nr][nc] = C + 1;

                // 벽이나 빈 칸이면 제초제를 뿌리고 확산 종료
                if (map[nr][nc] <= 0) {
                    break;
                }

                // 나무 박멸
                map[nr][nc] = 0;
            }
        }
    }

    private static boolean isInRange(int r, int c) {
        return r >= 0 && r < N && c >= 0 && c < N;
    }

    private static boolean canReproduce(int r, int c) {
        return isInRange(r, c) && map[r][c] == 0 && herbicide[r][c] == 0;
    }

    private static void reproduce() {
        // 동시 번식을 위해 임시 저장
        int[][] temp = new int[N][N];

        // 인전한 칸 중 벽, 나무, 제초제가 없는 칸에서 번식 진행
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {

                if (map[i][j] <= 0) {
                    continue;
                }

                int cnt = 0;

                for (int d = 0; d < 8; d += 2) {
                    int nr = i + dr[d];
                    int nc = j + dc[d];

                    if (canReproduce(nr, nc)) {
                        cnt++;
                    }
                }

                if (cnt == 0) {
                    continue;
                }

                int amount = map[i][j] / cnt;

                for (int d = 0; d < 8; d += 2) {
                    int nr = i + dr[d];
                    int nc = j + dc[d];

                    if (canReproduce(nr, nc)) {
                        temp[nr][nc] += amount;
                    }
                }
            }
        }

        // 동시 번식
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                map[i][j] += temp[i][j];
            }
        }
    }

    private static int countNeighbor(int r, int c) {
        int cnt = 0;

        for (int i = 0; i < 8; i += 2) {
            int nr = r + dr[i];
            int nc = c + dc[i];

            if (nr < 0 || nr >= N || nc < 0 || nc >= N) {
                continue;
            }

            if (map[nr][nc] > 0) {
                cnt++;
            }
        }

        return cnt;
    }

    private static void grow() {

        // 인전한 칸 중 나무가 있는 칸의 수만큼 나무가 성장함
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                if (map[i][j] > 0) {
                    map[i][j] += countNeighbor(i, j);
                }
            }
        }
    }
}