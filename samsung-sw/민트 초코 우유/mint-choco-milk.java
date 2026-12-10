import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Queue;
import java.util.StringTokenizer;

public class Main {

    static int N, T;

    static Student[][] board;
    static boolean[][] visited;

    static ArrayList<Student> representatives;

    static final int MINT = 1;
    static final int CHOCO = 2;
    static final int MILK = 4;

    // 위, 아래, 왼쪽, 오른쪽
    static final int[] dr = { -1, 1, 0, 0 };
    static final int[] dc = { 0, 0, -1, 1 };

    static StringBuilder sb = new StringBuilder();

    static class Student {
        int r, c;
        int food;
        int faith;
        boolean defended;

        public Student(int r, int c, int food, int faith) {
            this.r = r;
            this.c = c;
            this.food = food;
            this.faith = faith;
            this.defended = false;
        }
    }

    public static void main(String[] args) throws IOException {

        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(System.out));

        StringTokenizer st = new StringTokenizer(br.readLine());

        N = Integer.parseInt(st.nextToken());
        T = Integer.parseInt(st.nextToken());

        board = new Student[N][N];

        // 음식 정보 입력
        for (int i = 0; i < N; i++) {
            String str = br.readLine();

            for (int j = 0; j < N; j++) {
                int food = getFood(str.charAt(j));

                board[i][j] = new Student(i, j, food, 0);
            }
        }

        // 신앙심 입력
        for (int i = 0; i < N; i++) {
            st = new StringTokenizer(br.readLine());

            for (int j = 0; j < N; j++) {
                board[i][j].faith = Integer.parseInt(st.nextToken());
            }
        }

        // T일 동안 시뮬레이션
        for (int t = 0; t < T; t++) {
            getFaith(); // 아침
            makeGroup(); // 점심
            spreadFaith(); // 저녁
            saveResult(); // 결과 출력
        }

        bw.write(sb.toString().trim());
        bw.flush();

        br.close();
        bw.close();
    }

    // 음식 문자 -> 비트마스킹 값
    private static int getFood(char food) {
        switch (food) {
        case 'T':
            return MINT; // 1
        case 'C':
            return CHOCO; // 2
        case 'M':
            return MILK; // 4
        }

        return 0;
    }

    // 격자 범위 검사
    private static boolean isInRange(int r, int c) {
        return 0 <= r && r < N && 0 <= c && c < N;
    }

    // ========================================
    // 1. 아침
    // ========================================
    private static void getFaith() {

        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {

                board[i][j].faith++;

                // 전날의 방어 상태 초기화
                board[i][j].defended = false;
            }
        }
    }

    // ========================================
    // 2. 점심
    // ========================================
    private static void makeGroup() {

        visited = new boolean[N][N];
        representatives = new ArrayList<>();

        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {

                if (!visited[i][j]) {
                    bfs(i, j);
                }
            }
        }
    }

    // 같은 음식을 신봉하는 그룹 탐색
    private static void bfs(int r, int c) {

        Queue<Student> queue = new ArrayDeque<>();
        ArrayList<Student> members = new ArrayList<>();

        Student start = board[r][c];

        queue.offer(start);
        visited[r][c] = true;

        // 초기 대표자
        Student leader = start;

        while (!queue.isEmpty()) {

            Student cur = queue.poll();

            members.add(cur);

            // 현재 학생이 대표자보다 우선순위가 높다면 갱신
            if (compareStudent(cur, leader) < 0) {
                leader = cur;
            }

            // 상하좌우 탐색
            for (int d = 0; d < 4; d++) {

                int nr = cur.r + dr[d];
                int nc = cur.c + dc[d];

                if (!isInRange(nr, nc)) {
                    continue;
                }

                if (visited[nr][nc]) {
                    continue;
                }

                // 신봉 음식이 다르면 같은 그룹이 아님
                if (board[nr][nc].food != start.food) {
                    continue;
                }

                visited[nr][nc] = true;
                queue.offer(board[nr][nc]);
            }
        }

        // 대표자를 제외한 그룹원 신앙심 감소
        for (Student member : members) {

            if (member == leader) {
                continue;
            }

            member.faith--;
        }

        // 대표자 신앙심 증가
        leader.faith += members.size() - 1;

        // 대표자 저장
        representatives.add(leader);
    }

    // 학생의 우선순위 비교
    // 신앙심 내림차순 -> 행 오름차순 -> 열 오름차순
    private static int compareStudent(Student a, Student b) {

        if (a.faith != b.faith) {
            return Integer.compare(b.faith, a.faith);
        }

        if (a.r != b.r) {
            return Integer.compare(a.r, b.r);
        }

        return Integer.compare(a.c, b.c);
    }

    // ========================================
    // 3. 저녁
    // ========================================
    private static void spreadFaith() {

        // 대표자들의 전파 순서 결정
        representatives.sort((a, b) -> {

            int aCount = Integer.bitCount(a.food);
            int bCount = Integer.bitCount(b.food);

            // 음식 종류 수 오름차순
            if (aCount != bCount) {
                return Integer.compare(aCount, bCount);
            }

            // 신앙심, 행, 열 비교
            return compareStudent(a, b);
        });

        // 정렬된 순서대로 전파
        for (Student leader : representatives) {

            // 전파를 당한 대표자는 건너뜀
            if (leader.defended) {
                continue;
            }

            spread(leader);
        }
    }

    // 대표자 한 명의 신앙 전파
    private static void spread(Student leader) {

        // 방향과 간절함 계산
        int d = leader.faith % 4;
        int x = leader.faith - 1;

        // 대표자의 신앙심은 1만 남김
        leader.faith = 1;

        int nr = leader.r;
        int nc = leader.c;

        while (x > 0) {

            // 정해진 방향으로 이동
            nr += dr[d];
            nc += dc[d];

            if (!isInRange(nr, nc)) {
                break;
            }

            Student target = board[nr][nc];

            // 같은 음식을 신봉하면 건너뜀
            if (target.food == leader.food) {
                continue;
            }

            // 전파 대상은 방어 상태가 됨
            target.defended = true;

            int y = target.faith;

            if (x > y) {

                // 강한 전파
                target.food = leader.food;
                target.faith++;

                x -= y + 1;

            } else {

                // 약한 전파
                target.food |= leader.food;
                target.faith += x;

                x = 0;
            }
        }
    }

    // ========================================
    // 4. 결과 출력
    // ========================================
    private static void saveResult() {

        int[] sum = new int[8];

        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {

                Student student = board[i][j];

                sum[student.food] += student.faith;
            }
        }

        // 민트초코우유(111), 민트초코(011), 민트우유(101), 초코우유(110), 우유(100), 초코(010), 민트(001) 순
        int[] order = { 7, 3, 5, 6, 4, 2, 1 };

        for (int food : order) {
            sb.append(sum[food]).append(" ");
        }
        sb.append("\n");

    }
}