import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.StringTokenizer;

public class Main {

    static int N;

    static int[] time, price, dp;

    public static void main(String[] args) throws NumberFormatException, IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        N = Integer.parseInt(br.readLine());

        time = new int[N + 1];
        price = new int[N + 1];

        dp = new int[N + 1]; // dp[i] = i일까지 외주를 완료하여 얻을 수 있는 최대 수익

        for (int i = 1; i <= N; i++) {
            StringTokenizer st = new StringTokenizer(br.readLine());
            time[i] = Integer.parseInt(st.nextToken());
            price[i] = Integer.parseInt(st.nextToken());
        }

        for (int i = 1; i <= N; i++) {
            // 이전까지의 최대 수익 유지
            dp[i] = Math.max(dp[i], dp[i - 1]);

            // 현재 업무를 수행할 때 업무 완료 날짜 계산
            int end = i + time[i] - 1;

            // 완료 날짜에 최대 수익 계산
            if (end <= N) {
                dp[end] = Math.max(dp[end], dp[i - 1] + price[i]); 
            }
        }
        
        System.out.println(dp[N]); 
    }
}