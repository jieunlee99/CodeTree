
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.PriorityQueue;
import java.util.StringTokenizer;

public class Main {

    static int N;
    static int[] order;
    static int[][] arr, likeFriend;

    static int[] dr = { 1, -1, 0, 0 };
    static int[] dc = { 0, 0, 1, -1 };

    static class Seat implements Comparable<Seat> {
        int r, c;
        int likeCnt;
        int emptyCnt;

        public Seat(int r, int c, int likeCnt, int emptyCnt) {
            this.r = r;
            this.c = c;
            this.likeCnt = likeCnt;
            this.emptyCnt = emptyCnt;
        }

        @Override
        public int compareTo(Seat s) {
            // 1. 좋아하는 친구가 많은 순
            if (this.likeCnt != s.likeCnt) {
                return s.likeCnt - this.likeCnt;
            }

            // 2. 인접한 빈칸이 많은 순
            if (this.emptyCnt != s.emptyCnt) {
                return s.emptyCnt - this.emptyCnt;
            }

            // 3. 행 번호가 작은 순
            if (this.r != s.r) {
                return this.r - s.r;
            }

            // 4. 열 번호가 작은 순
            return this.c - s.c;
        }
    }

    public static void main(String[] args) throws IOException {

        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        N = Integer.parseInt(br.readLine());

        order = new int[N * N];
        likeFriend = new int[N * N + 1][4];
        arr = new int[N][N];

        // 학생은 총 N * N명
        for (int i = 0; i < N * N; i++) { 
            StringTokenizer st = new StringTokenizer(br.readLine());

            int student = Integer.parseInt(st.nextToken());
            order[i] = student;

            for (int j = 0; j < 4; j++) {
                likeFriend[student][j] = Integer.parseInt(st.nextToken()); 
            }
        }

        // 입력 순서대로 학생 배치
        for (int student : order) {
            setSeat(student);
        }

        System.out.println(calcScore());
    }

    static void setSeat(int student) {

        PriorityQueue<Seat> pq = new PriorityQueue<>();

        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {

                // 이미 학생이 배치된 자리
                if (arr[r][c] != 0) {
                    continue;
                }

                int likeCnt = 0;
                int emptyCnt = 0;

                // 인접한 네 방향 확인
                for (int d = 0; d < 4; d++) {
                    int nr = r + dr[d];
                    int nc = c + dc[d];

                    if (!inRange(nr, nc)) {
                        continue;
                    }

                    if (arr[nr][nc] == 0) {
                        emptyCnt++;
                    } else if (isLike(student, arr[nr][nc])) {
                        likeCnt++;
                    }
                }

                pq.offer(new Seat(r, c, likeCnt, emptyCnt));
            }
        }

        // 우선순위가 가장 높은 자리에 배치
        Seat best = pq.poll();
        arr[best.r][best.c] = student;
    }

    static int calcScore() {

        int sum = 0;
        int[] score = { 0, 1, 10, 100, 1000 };

        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {

                int student = arr[r][c];
                int cnt = 0;

                for (int d = 0; d < 4; d++) {
                    int nr = r + dr[d];
                    int nc = c + dc[d];

                    if (!inRange(nr, nc)) {
                        continue;
                    }

                    if (isLike(student, arr[nr][nc])) {
                        cnt++;
                    }
                }

                sum += score[cnt];
            }
        }

        return sum;
    }

    static boolean inRange(int r, int c) {
        return 0 <= r && r < N && 0 <= c && c < N;
    }

    static boolean isLike(int student, int target) {

        for (int i = 0; i < 4; i++) {
            if (likeFriend[student][i] == target) {
                return true;
            }
        }

        return false;
    }
}
