import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.StringTokenizer;

public class Main {

    static int N, K;

    static int[] stability;
    static boolean[] occupied;

    static int instability = 0;

    public static void main(String[] args) throws NumberFormatException, IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        StringTokenizer st = new StringTokenizer(br.readLine());
        N = Integer.parseInt(st.nextToken());
        K = Integer.parseInt(st.nextToken());

        stability = new int[2 * N];
        occupied = new boolean[N];

        st = new StringTokenizer(br.readLine());
        for (int i = 0; i < 2 * N; i++) {
            stability[i] = Integer.parseInt(st.nextToken());
        }

        int cnt = 0; // 실험 카운트

        while (true) {

            cnt++;

            rotate(); // 1. 무빙워크 회전
            move(); // 2. 사람 이동
            ride(); // 3. 새로운 사람 탑승

            // 4. 안정성이 0인 칸이 K개 이상일 때 종료
            if (instability >= K) {
                break;
            }

        }

        System.out.println(cnt);
    }

    private static void ride() {
        if (!occupied[0] && stability[0] > 0) {
            occupied[0] = true;
            decreaseStability(0);
        }

    }

    private static void move() {
        for (int i = N - 2; i >= 0; i--) {
            if (occupied[i] && !occupied[i + 1] && stability[i + 1] > 0) {
                occupied[i] = false;
                occupied[i + 1] = true;
                decreaseStability(i + 1);
            }
        }
        occupied[N - 1] = false;
    }

    private static void decreaseStability(int idx) {
        stability[idx]--;

        if (stability[idx] == 0) {
            instability++;
        }
    }

    private static void rotate() {
        int last = stability[2 * N - 1];

        // 무빙워크 회전
        for (int i = 2 * N - 1; i > 0; i--) {
            stability[i] = stability[i - 1];
        }
        
        // 사람도 회전
        for (int i = N - 1; i > 0; i--) {
            occupied[i] = occupied[i - 1];
        }


        stability[0] = last;

        occupied[0] = false;
        occupied[N - 1] = false;
    }
}