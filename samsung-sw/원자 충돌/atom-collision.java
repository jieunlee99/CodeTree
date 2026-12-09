import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.StringTokenizer;

public class Main {

    static int N, M, K;

    static ArrayList<Atom> atoms; // 모든 원자 관리
    static ArrayList<Atom>[][] board; // 위치별 원자 관리

    static int[] dx = { -1, -1, 0, 1, 1, 1, 0, -1 };
    static int[] dy = { 0, 1, 1, 1, 0, -1, -1, -1 };

    static class Atom {
        int x, y, m, s, d;

        public Atom(int x, int y, int m, int s, int d) {
            this.x = x;
            this.y = y;
            this.m = m;
            this.s = s;
            this.d = d;
        }
    }

    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        StringTokenizer st = new StringTokenizer(br.readLine());
        N = Integer.parseInt(st.nextToken()); // 격자 크기
        M = Integer.parseInt(st.nextToken()); // 원자 개수
        K = Integer.parseInt(st.nextToken()); // 실험 시간

        atoms = new ArrayList<>();

        for (int i = 0; i < M; i++) {
            st = new StringTokenizer(br.readLine());

            int x = Integer.parseInt(st.nextToken()) - 1; // 행
            int y = Integer.parseInt(st.nextToken()) - 1; // 열

            int m = Integer.parseInt(st.nextToken()); // 질량
            int s = Integer.parseInt(st.nextToken()); // 속력

            int d = Integer.parseInt(st.nextToken()); // 방향

            atoms.add(new Atom(x, y, m, s, d));
        }

        while (K-- > 0) {
            initBoard();
            move();
            collision();
        }

        // K초 이후 남아있는 원자들의 질량 합 출력
        int answer = 0;
        for (Atom atom : atoms) {
            answer += atom.m;
        }
        System.out.println(answer);
    }

    private static void initBoard() {
        board = new ArrayList[N][N];

        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                board[i][j] = new ArrayList<>();
            }
        }
    }

    // 모든 원자는 1초가 지날 때마다 자신의 방향으로 자신의 속력만큼 이동
    private static void move() {
        for (Atom atom : atoms) {
            int s = atom.s % N;

            atom.x = (atom.x + dx[atom.d] * s + N) % N;
            atom.y = (atom.y + dy[atom.d] * s + N) % N;

            board[atom.x][atom.y].add(atom);

        }
    }

    // 하나의 칸에 2개 이상의 원자가 있는 경우 -> 합성
    private static void collision() {

        ArrayList<Atom> nextAtoms = new ArrayList<>();

        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                ArrayList<Atom> list = board[i][j];

                if (list.size() == 0) {
                    continue;
                }

                if (list.size() == 1) {
                    nextAtoms.add(list.get(0));
                    continue;
                }

                int m = 0;
                int s = 0;

                boolean allStraight = true;
                boolean allDiagonal = true;

                for (Atom atom : list) {
                    m += atom.m;
                    s += atom.s;

                    if (atom.d % 2 == 0) {
                        allDiagonal = false;
                    } else {
                        allStraight = false;
                    }
                }

                m /= 5;
                s /= list.size();

                if (m == 0) {
                    continue;
                }

                int start = (allStraight || allDiagonal) ? 0 : 1;
                for (int d = start; d < 8; d += 2) {
                    nextAtoms.add(new Atom(i, j, m, s, d));
                }
            }
        }

        atoms = nextAtoms;
    }
}