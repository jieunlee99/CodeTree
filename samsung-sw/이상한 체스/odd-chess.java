import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

public class Main {

    static int N, M;

    static int[][] board;

    static List<Piece> pieses = new ArrayList<>();

    static int[] selected;

    static int minArea = Integer.MAX_VALUE;

    // 상, 우, 하, 좌
    static int[] dr = { -1, 0, 1, 0 };
    static int[] dc = { 0, 1, 0, -1 };

    // 말 종류 -> 선택지 번호 -> 이동 방향
    static int[][][] directions = { {}, { { 0 }, { 1 }, { 2 }, { 3 } }, { { 0, 2 }, { 1, 3 } },
            { { 0, 1 }, { 1, 2 }, { 2, 3 }, { 3, 0 } }, { { 0, 1, 2 }, { 1, 2, 3 }, { 2, 3, 0 }, { 3, 0, 1 } },
            { { 0, 1, 2, 3 } } };

    static class Piece {
        int r, c, type;

        public Piece(int r, int c, int type) {
            this.r = r;
            this.c = c;
            this.type = type;
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        StringTokenizer st = new StringTokenizer(br.readLine());
        N = Integer.parseInt(st.nextToken());
        M = Integer.parseInt(st.nextToken());

        board = new int[N][M];

        for (int i = 0; i < N; i++) {
            st = new StringTokenizer(br.readLine());
            for (int j = 0; j < M; j++) {
                board[i][j] = Integer.parseInt(st.nextToken());

                if (board[i][j] >= 1 && board[i][j] <= 5) {
                    pieses.add(new Piece(i, j, board[i][j]));
                }
            }
        }

        selected = new int[pieses.size()];

        dfs(0); // 모든 말의 방향 조합 탐색

        System.out.println(minArea);

    }

    private static void dfs(int depth) {
        if (depth == pieses.size()) {
            minArea = Math.min(minArea, calculate());
            return;
        }

        Piece piece = pieses.get(depth);

        for (int i = 0; i < directions[piece.type].length; i++) {
            selected[depth] = i;
            dfs(depth + 1);
        }
    }

    private static int calculate() {
        boolean[][] covered = new boolean[N][M];

        for (int i = 0; i < pieses.size(); i++) {
            Piece piece = pieses.get(i);

            int[] dirs = directions[piece.type][selected[i]];

            for (int d : dirs) {
                mark(covered, piece.r, piece.c, d);
            }
        }

        int cnt = 0;

        for (int i = 0; i < N; i++) {
            for (int j = 0; j < M; j++) {
                if (board[i][j] == 0 && !covered[i][j]) {
                    cnt++;
                }
            }
        }

        return cnt;
    }

    private static void mark(boolean[][] covered, int r, int c, int d) {
        int nr = r;
        int nc = c;

        while (true) {
            nr += dr[d];
            nc += dc[d];

            if (!isInRange(nr, nc)) {
                break;
            }

            if (board[nr][nc] == 6) {
                break;
            }

            covered[nr][nc] = true;
        }
    }

    private static boolean isInRange(int r, int c) {
        return 0 <= r && r < N && 0 <= c && c < M;
    }

}