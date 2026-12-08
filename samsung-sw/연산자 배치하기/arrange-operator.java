import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.StringTokenizer;

public class Main {

    static int N;

    static int[] nums;
    static int[] op; // + - *

    static int minValue = Integer.MAX_VALUE;
    static int maxValue = Integer.MIN_VALUE;

    public static void main(String[] args) throws NumberFormatException, IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        N = Integer.parseInt(br.readLine());

        nums = new int[N];
        op = new int[3];

        StringTokenizer st = new StringTokenizer(br.readLine());
        for (int i = 0; i < N; i++) {
            nums[i] = Integer.parseInt(st.nextToken());
        }

        st = new StringTokenizer(br.readLine());
        for (int i = 0; i < 3; i++) {
            op[i] = Integer.parseInt(st.nextToken());
        }

        dfs(nums[0], 1);

        System.out.println(minValue + " " + maxValue);
    }

    static void dfs(int result, int depth) {
        if (depth == N) {
            minValue = Math.min(minValue, result);
            maxValue = Math.max(maxValue, result);
            return;
        }

        if (op[0] > 0) {
            op[0]--;
            dfs(result + nums[depth], depth + 1);
            op[0]++;
        }

        if (op[1] > 0) {
            op[1]--;
            dfs(result - nums[depth], depth + 1);
            op[1]++;
        }

        if (op[2] > 0) {
            op[2]--;
            dfs(result * nums[depth], depth + 1);
            op[2]++;
        }
    }
}