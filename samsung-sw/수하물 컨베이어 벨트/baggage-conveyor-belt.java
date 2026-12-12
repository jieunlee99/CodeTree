
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.StringTokenizer;

public class Main {

    static int N, B;
    static int[][] map;
    static Baggage[] baggage;
    static Baggage[][] board;

    static int[] dr = {0, 1, 0, -1, 0};
    static int[] dc = {0, 0, -1, 0, 1};

    static int[] nr, nc;
    static boolean[] winner;
    static boolean[] canMove;
    static int[] state;

    static class Baggage {
        int id, weight;
        int r, c;
        int startTurn;

        int failCount;
        int loadTurn;

        boolean inserted;
        boolean loaded;
        boolean broken;

        Baggage(int id, int startTurn, int r, int c, int weight) {
            this.id = id;
            this.startTurn = startTurn;
            this.r = r;
            this.c = c;
            this.weight = weight;
        }
    }

    // 이동 가능 여부 DFS
    static boolean dfs(int id) {

        if (!winner[id]) return false;

        if (state[id] == 2) {
            return canMove[id];
        }

        // 레일 방향 특성상 순환은 발생하지 않음
        state[id] = 1;

        int r = nr[id];
        int c = nc[id];

        // 적재 장소
        if (map[r][c] == 9) {
            canMove[id] = true;
        }
        // 빈칸
        else if (board[r][c] == null) {
            canMove[id] = true;
        }
        // 앞에 수하물이 있는 경우
        else {
            Baggage front = board[r][c];
            canMove[id] = dfs(front.id);
        }

        state[id] = 2;

        return canMove[id];
    }

    // 1단계: 수하물 이동
    static void move(int turn) {

        nr = new int[B + 1];
        nc = new int[B + 1];

        winner = new boolean[B + 1];
        canMove = new boolean[B + 1];
        state = new int[B + 1];

        // 1. 각 수하물의 이동 목적지 계산
        for (int i = 1; i <= B; i++) {
            Baggage b = baggage[i];

            if (!b.inserted || b.loaded) continue;

            int d = map[b.r][b.c];

            nr[i] = b.r + dr[d];
            nc[i] = b.c + dc[d];
        }

        // 2. 목적지별 충돌 승자 결정
        for (int i = 1; i <= B; i++) {
            Baggage a = baggage[i];

            if (!a.inserted || a.loaded) continue;

            winner[i] = true;

            for (int j = 1; j <= B; j++) {
                Baggage b = baggage[j];

                if (!b.inserted || b.loaded || i == j) continue;

                if (nr[i] == nr[j] && nc[i] == nc[j]) {

                    if (b.weight > a.weight ||
                        (b.weight == a.weight && b.id < a.id)) {

                        winner[i] = false;
                        break;
                    }
                }
            }
        }

        // 3. DFS로 실제 이동 가능 여부 판정
        for (int i = 1; i <= B; i++) {
            Baggage b = baggage[i];

            if (!b.inserted || b.loaded) continue;

            if (state[i] == 0) {
                dfs(i);
            }
        }

        // 4. 이동하는 수하물의 기존 위치를 모두 비움
        for (int i = 1; i <= B; i++) {
            Baggage b = baggage[i];

            if (!b.inserted || b.loaded) continue;

            if (canMove[i]) {
                board[b.r][b.c] = null;
            }
        }

        // 5. 이동 결과 반영 및 파손 처리
        for (int i = 1; i <= B; i++) {
            Baggage b = baggage[i];

            if (!b.inserted || b.loaded) continue;

            if (canMove[i]) {

                b.r = nr[i];
                b.c = nc[i];

                b.failCount = 0;

                // 적재 장소 도착
                if (map[b.r][b.c] == 9) {
                    b.loaded = true;
                    b.loadTurn = turn;
                } else {
                    board[b.r][b.c] = b;
                }

            } else {

                b.failCount++;

                if (b.failCount >= 3) {
                    b.broken = true;
                }
            }
        }
    }

    // 3단계: 수하물 투입
    static void insert(int turn) {

        for (int i = 1; i <= B; i++) {
            Baggage a = baggage[i];

            if (a.inserted || a.startTurn > turn) continue;

            boolean first = true;

            // 같은 투입 칸을 원하는 수하물 중
            // 투입 예정 턴이 가장 빠른 수하물만 선택
            for (int j = 1; j <= B; j++) {
                Baggage b = baggage[j];

                if (b.inserted || j == i || b.startTurn > turn) {
                    continue;
                }

                if (a.r == b.r && a.c == b.c) {
                    if (b.startTurn < a.startTurn) {
                        first = false;
                        break;
                    }
                }
            }

            if (!first) continue;

            // 투입 칸이 비어 있어야 투입 가능
            if (board[a.r][a.c] == null) {
                a.inserted = true;
                board[a.r][a.c] = a;
            }
        }
    }

    public static void main(String[] args) throws IOException {

        BufferedReader br = new BufferedReader(
            new InputStreamReader(System.in)
        );

        N = Integer.parseInt(br.readLine());

        map = new int[N][N];
        board = new Baggage[N][N];

        for (int i = 0; i < N; i++) {
            StringTokenizer st = new StringTokenizer(br.readLine());

            for (int j = 0; j < N; j++) {
                map[i][j] = Integer.parseInt(st.nextToken());
            }
        }

        B = Integer.parseInt(br.readLine());

        baggage = new Baggage[B + 1];

        for (int i = 1; i <= B; i++) {
            StringTokenizer st = new StringTokenizer(br.readLine());

            int t = Integer.parseInt(st.nextToken());
            int r = Integer.parseInt(st.nextToken()) - 1;
            int c = Integer.parseInt(st.nextToken()) - 1;
            int w = Integer.parseInt(st.nextToken());

            baggage[i] = new Baggage(i, t, r, c, w);
        }

        int turn = 1;
        int loadedCount = 0;

        while (loadedCount < B) {

            // 1단계: 이동
            move(turn);

            // 2단계: 적재
            loadedCount = 0;

            for (int i = 1; i <= B; i++) {
                if (baggage[i].loaded) {
                    loadedCount++;
                }
            }

            // 3단계: 투입
            insert(turn);

            turn++;
        }

        StringBuilder sb = new StringBuilder();

        for (int i = 1; i <= B; i++) {
            Baggage b = baggage[i];

            int answer = b.loadTurn;

            if (b.broken) {
                answer *= -1;
            }

            sb.append(answer).append(" ");
        }

        System.out.println(sb);
    }
}
