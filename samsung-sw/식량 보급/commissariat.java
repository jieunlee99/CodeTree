import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.StringTokenizer;

public class Main {

    static int Q;
    static List<Long> list;

    static long offset = 0;
    static long[] prefix;

    public static void main(String[] args) throws NumberFormatException, IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(System.out));

        StringBuilder sb = new StringBuilder();

        StringTokenizer st;

        Q = Integer.parseInt(br.readLine());

        list = new ArrayList<>();
        prefix = new long[21001]; // 영지 내 집의 최대 개수는 20,000 + 1,000

        for (int tc = 1; tc <= Q; tc++) {
            st = new StringTokenizer(br.readLine());

            int cmd = Integer.parseInt(st.nextToken());

            if (cmd == 100) {

                // 1. 게임 시작
                int n = Integer.parseInt(st.nextToken());
                for (int i = 0; i < n; i++) {
                    list.add(Long.parseLong(st.nextToken()));
                }

                Collections.sort(list); // 비축량 오름차순 정렬
                updatePrefix(); // 누적합 생성

            } else if (cmd == 200) {

                // 2. 이주
                long x = Long.parseLong(st.nextToken());

                long food = x - offset;

                int idx = Collections.binarySearch(list, food);
                if (idx < 0) {
                    idx = -idx - 1;
                }

                list.add(idx, food);
                updatePrefix();

            } else if (cmd == 300) {

                // 3. 영지 강화
                long p = Long.parseLong(st.nextToken());
                offset += p;

            } else if (cmd == 400) {

                // 4. 겨울나기
                long p = Long.parseLong(st.nextToken());
                sb.append(getAnswer(p)).append("\n");
            }

        }

        bw.write(sb.toString().trim());
        bw.flush();

        br.close();
        bw.close();
    }

    private static long getAnswer(long p) {
        int left = 0, right = list.size() - 1;

        // 보급 가능한 가장 오른쪽 인덱스
        int idx = 0;

        // 기존 비축량 중 어디까지 올릴 수 있는지 이분 탐색
        while (left <= right) {
            int mid = (left + right) / 2;

            long target = list.get(mid); // 목표 비축량
            long count = mid + 1; // 보급 대상으로 계산할 집의 객수 
            long sum = prefix[mid + 1]; // 해당 집들의 기존 비축량 합
            
            long cost = target * count - sum; // 모든 대상 집을 target까지 올리는 데 필요한 식량

            // 가능하다면 더 높은 목표 탐색
            if (cost <= p) {
                idx = mid;
                left = mid + 1;
            } 
            
            // 불가능하다면 더 낮은 목표 탐색
            else {
                right = mid - 1;
            }
        }

        // 이분 탐색으로 찾은 결과값 계산
        long target = list.get(idx);
        long count = idx + 1;
        long sum = prefix[idx + 1];
        long cost = target * count - sum;
        long remain = p - cost;
        long answer = target + remain / count;

        return answer + offset;
    }

    // 누적합 갱신
    private static void updatePrefix() {
        prefix[0] = 0;

        for (int i = 0; i < list.size(); i++) {
            prefix[i + 1] = prefix[i] + list.get(i);
        }
    }
}