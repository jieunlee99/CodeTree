import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.StringTokenizer;

public class Main {

    static int n, m, k;

    static int[] dr = { -1, 1, 0, 0 };
    static int[] dc = { 0, 0, 1, -1 };

    // 투석기 정보
    static class Launcher {
        int c, s, d, a, h, p;
        int fired; // 현재 발사된 돌의 개수

        public Launcher(int c, int s, int d, int a, int h, int p) {
            this.c = c;
            this.s = s;
            this.d = d;
            this.a = a;
            this.h = h;
            this.p = p;
            this.fired = 0;
        }
    }

    // 공중에 있는 돌 정보
    static class Stone {
        int r, c;
        int a; // 무게
        int targetRow;

        public Stone(int r, int c, int a, int targetRow) {
            this.r = r;
            this.c = c;
            this.a = a;
            this.targetRow = targetRow;
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(System.out));
        StringBuilder sb = new StringBuilder();
        StringTokenizer st;

        int T = Integer.parseInt(br.readLine());

        for (int tc = 1; tc <= T; tc++) {
            st = new StringTokenizer(br.readLine());

            n = Integer.parseInt(st.nextToken());
            m = Integer.parseInt(st.nextToken());
            k = Integer.parseInt(st.nextToken()); // 투석기 개수

            // 투석기 목록
            List<Launcher> launchers = new ArrayList<>();

            // 앞으로 발사해야 할 돌의 개수
            int remaining = 0;

            for (int i = 0; i < k; i++) {

                st = new StringTokenizer(br.readLine());

                int c = Integer.parseInt(st.nextToken()); // 투석기가 놓인 열
                int s = Integer.parseInt(st.nextToken()); // 발사 시작 시간
                int d = Integer.parseInt(st.nextToken()); // 발사 간격
                int a = Integer.parseInt(st.nextToken()); // 돌의 무게
                int h = Integer.parseInt(st.nextToken()); // 날아가는 거리
                int p = Integer.parseInt(st.nextToken()); // 돌의 수

                launchers.add(new Launcher(c, s, d, a, h, p));

                remaining += p;
            }

            // 현재 공중에 있는 돌 목록
            List<Stone> stones = new ArrayList<>();

            long[][] mud = new long[n][m];

            sb.append("#").append(tc);

            // 대회는 최대 50턴까지 진행함
            for (int t = 1; t <= 50; t++) {

                // 이번 턴의 물결 세기
                long[][] wave = new long[n][m];

                // 1. 돌 이동
                for (Stone stone : stones) {
                    stone.r--;
                }

                // 2. 돌 발사
                for (Launcher launcher : launchers) {
                    // 발사할 돌이 남아있고, 이번 턴이 발사 예정 시각일 때
                    if (launcher.fired < launcher.p && (t == launcher.s + launcher.fired * launcher.d)) {
                        // 돌은 n-1행에서 출발, 목표 행은 n-h
                        stones.add(new Stone(n - 1, launcher.c, launcher.a, n - launcher.h));
                        launcher.fired++;
                        remaining--;
                    }
                }

                // 3. 돌 낙하 및 물결 생성
                for (int i = stones.size() - 1; i >= 0; i--) {
                    Stone stone = stones.get(i);

                    if (stone.r == stone.targetRow) {
                        spreadWave(wave, stone);
                        stones.remove(i);
                    }
                }

                // 4. 점수 계산
                long score = 0;

                for (int r = 0; r < n; r++) {
                    for (int c = 0; c < m; c++) {
                        score += Math.max(0L, wave[r][c] - mud[r][c]);
                    }
                }

                sb.append(" ").append(score);

                // 5. 흙탕물 가라앉기
                settle(mud);

                // 6. 물살
                moveMud(mud);

                // 7. 흙탕물 일기
                addMud(wave, mud);

                // 종료 조건

                if (t == 50) {
                    break;
                }

                if (remaining == 0 && stones.isEmpty()) {
                    // 더 발사할 돌도 없고 공중에 있는 돌도 없다면 종료
                    break;
                }
            }

            sb.append("\n");
        }

        bw.write(sb.toString());
        bw.flush();

        br.close();
        bw.close();
    }

    private static void addMud(long[][] wave, long[][] mud) {
        boolean[][] visited = new boolean[n][m];

        Queue<Integer> queue = new ArrayDeque<>();

        for (int r = 0; r < n; r++) {
            for (int c = 0; c < m; c++) {

                if (wave[r][c] == 0 || visited[r][c]) {
                    continue;
                }

                long sum = 0;

                ArrayList<Integer> component = new ArrayList<>();

                queue.clear();

                queue.offer(r * m + c);
                visited[r][c] = true;

                while (!queue.isEmpty()) {
                    int cur = queue.poll();

                    int cr = cur / m;
                    int cc = cur % m;

                    sum += wave[cr][cc];

                    component.add(cur);

                    for (int d = 0; d < 4; d++) {
                        int nr = cr + dr[d];
                        int nc = cc + dc[d];

                        if (nr < 0 || nr >= n || nc < 0 || nc >= m) {
                            continue;
                        }

                        if (wave[nr][nc] == 0 || visited[nr][nc]) {
                            continue;
                        }

                        visited[nr][nc] = true;
                        queue.offer(nr * m + nc);
                    }
                }

                long average = sum / component.size();

                for (int pos : component) {
                    int cr = pos / m;
                    int cc = pos % m;
                    mud[cr][cc] += average;
                }
            }
        }

    }

    private static void moveMud(long[][] mud) {
        // 오른쪽 칸의 혼탁도를 왼쪽으로 이동
        // 0열의 흙탕물은 사라지고, 마지막 열은 0이 됨
        for (int r = 0; r < n; r++) {

            for (int c = 0; c < m - 1; c++) {
                mud[r][c] = mud[r][c + 1];
            }

            mud[r][m - 1] = 0;
        }
    }

    private static void settle(long[][] mud) {
        // 동시 감소를 위한 배열
        long[][] nextMud = new long[n][m];

        for (int r = 0; r < n; r++) {
            for (int c = 0; c < m; c++) {

                if (mud[r][c] == 0) {
                    continue;
                }

                // 네 방향 모두 격자 내부인지 확인
                boolean surrounded = r > 0 && r < n - 1 && c > 0 && c < m - 1;

                // 네 방향 모두 흙탕물인지 확인
                if (surrounded) {
                    surrounded = mud[r - 1][c] > 0 && mud[r + 1][c] > 0 && mud[r][c - 1] > 0 && mud[r][c + 1] > 0;
                }

                long decrease = surrounded ? 1 : 2;

                nextMud[r][c] = Math.max(0L, mud[r][c] - decrease);
            }
        }

        for (int r = 0; r < n; r++) {
            for (int c = 0; c < m; c++) {
                mud[r][c] = nextMud[r][c];
            }
        }
    }

    private static void spreadWave(long[][] wave, Main.Stone stone) {

        for (int r = 0; r < n; r++) {
            for (int c = 0; c < m; c++) {

                int dist = Math.abs(r - stone.r) + Math.abs(c - stone.c);

                long power = 3L * stone.a - 5L * dist;

                if (power > 0) {
                    wave[r][c] += power;
                }
            }
        }

    }
}