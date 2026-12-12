import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.StringTokenizer;

public class Main {

    static int Q, N;
    static int[][] board;

    // 상, 우, 하, 좌
    static int[] dr = {-1, 0, 1, 0};
    static int[] dc = {0, 1, 0, -1};

    // 회전 대칭인 퍼즐을 같은 종류로 관리
    static int[] kind = new int[81];

    // 종류별 여분 퍼즐 개수
    static int[] spare = new int[81];

    // 종류별 현재 구멍 개수
    static int[] holes = new int[81];

    // 현재 정답
    static long answer;

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        Q = Integer.parseInt(br.readLine());

        // 회전 대칭 관계 미리 계산
        initKind();

        StringBuilder sb = new StringBuilder();

        for (int q = 0; q < Q; q++) {
            StringTokenizer st = new StringTokenizer(br.readLine());

            int command = Integer.parseInt(st.nextToken());

            if (command == 100) {
                N = Integer.parseInt(st.nextToken());

                board = new int[N][N];
                for (int i = 0; i < N; i++) {
                    Arrays.fill(board[i], -1);
                }

                Arrays.fill(spare, 0);
                Arrays.fill(holes, 0);
                answer = 0;
            }

            else if (command == 200) {
                int r = Integer.parseInt(st.nextToken()) - 1;
                int c = Integer.parseInt(st.nextToken()) - 1;
                int shape = readShape(st);

                change(r, c, shape);
            }

            else if (command == 300) {
                int r = Integer.parseInt(st.nextToken()) - 1;
                int c = Integer.parseInt(st.nextToken()) - 1;

                change(r, c, -1);
            }

            else if (command == 400) {
                int shape = readShape(st);
                int k = kind[shape];

                spare[k]++;
                answer += holes[k];
            }

            else if (command == 500) {
                sb.append(answer).append('\n');
            }
        }

        System.out.print(sb);
    }

    // 퍼즐의 네 변을 하나의 숫자로 표현
    static int readShape(StringTokenizer st) {
        int shape = 0;

        for (int i = 0; i < 4; i++) {
            shape = shape * 3 + Integer.parseInt(st.nextToken());
        }

        return shape;
    }

    // 퍼즐을 90도 회전
    static int rotate(int shape) {
        return (shape % 3) * 27 + shape / 3;
    }

    // 특정 방향의 변 모양 가져오기
    static int getSide(int shape, int d) {
        for (int i = 0; i < 3 - d; i++) {
            shape /= 3;
        }

        return shape % 3;
    }

    // 회전해도 같은 퍼즐끼리 같은 종류로 분류
    static void initKind() {
        for (int shape = 0; shape < 81; shape++) {
            int min = shape;
            int rotated = shape;

            for (int i = 0; i < 3; i++) {
                rotated = rotate(rotated);
                min = Math.min(min, rotated);
            }

            kind[shape] = min;
        }
    }

    // 해당 위치에 구멍이 있다면 필요한 퍼즐 모양 반환
    static int getHole(int r, int c) {
        if (board[r][c] != -1) {
            return -1;
        }

        int shape = 0;

        for (int d = 0; d < 4; d++) {
            int nr = r + dr[d];
            int nc = c + dc[d];

            int side;

            // 보드 경계에 닿으면 직선 모양 필요
            if (nr < 0 || nr >= N || nc < 0 || nc >= N) {
                side = 1;
            }

            // 옆에 퍼즐이 있으면 반대쪽 변과 맞는 모양 필요
            else if (board[nr][nc] != -1) {
                int neighborSide = getSide(board[nr][nc], (d + 2) % 4);
                side = 2 - neighborSide;
            }

            // 옆에 빈칸이 있으면 구멍이 아님
            else {
                return -1;
            }

            shape = shape * 3 + side;
        }

        return shape;
    }

    // 특정 위치의 구멍 정보를 점수에 반영
    static void update(int r, int c, int sign) {
        int shape = getHole(r, c);

        if (shape == -1) {
            return;
        }

        int k = kind[shape];

        holes[k] += sign;
        answer += sign * spare[k];
    }

    // 퍼즐 놓기 또는 제거
    static void change(int r, int c, int value) {

        // 변경 전: 주변 구멍의 점수 제거
        update(r, c, -1);

        for (int d = 0; d < 4; d++) {
            int nr = r + dr[d];
            int nc = c + dc[d];

            if (nr < 0 || nr >= N || nc < 0 || nc >= N) {
                continue;
            }

            update(nr, nc, -1);
        }

        // 보드 변경
        board[r][c] = value;

        // 변경 후: 주변 구멍의 점수 추가
        update(r, c, 1);

        for (int d = 0; d < 4; d++) {
            int nr = r + dr[d];
            int nc = c + dc[d];

            if (nr < 0 || nr >= N || nc < 0 || nc >= N) {
                continue;
            }

            update(nr, nc, 1);
        }
    }
}