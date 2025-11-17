package problem3;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * HW5 - Problem 3
 * Longest alternating increasing sequence between two integer sequences A and B.
 *
 * Definition:
 *  Given A = {a1..an} and B = {b1..bm}, we place them in two rows:
 *    Col 1: A1, B1
 *    Col 2: A2, B2
 *    ...
 *  (Some columns may only have A or only have B.)
 *
 *  We want the longest sequence X = {x1..xk} such that:
 *    1) Values are strictly increasing: x(i) < x(i+1)
 *    2) Elements alternate between A-row and B-row (A,B,A,B,... or B,A,B,A,...)
 *    3) We move strictly left-to-right in columns:
 *       if we pick an element in column c, the next element must be from a column > c.
 *
 *  This "global left-to-right" rule is what you described as
 *  “整体的相对顺序要保证”.
 *
 * Input file format (each longest_seqX file):
 *    line 1: n1                      (length of A)
 *    line 2: n2                      (length of B)
 *    next tokens: n1 integers for A  (can span multiple lines)
 *    next tokens: n2 integers for B  (can span multiple lines)
 *
 * Output:
 *    File Input: longest_seqX.txt
 *    Longest Sequence: <length>
 */
public class HW5Problem3LongestSequence {

    public static void main(String[] args) {
        // If no args: default to 6 HW input files longest_seq1..longest_seq6
        List<String> targets = new ArrayList<>();
        if (args.length == 0) {
            for (int i = 1; i <= 6; i++) {
                targets.add("longest_seq" + i);   // 文件本身可以没有 .txt
            }
        } else {
            targets.addAll(Arrays.asList(args));
        }

        for (String base : targets) {
            // 打印时按要求带 .txt
            String printName = base.endsWith(".txt") ? base : base + ".txt";

            try {
                String content = readFileFlexible(base);
                TwoSeq ts = parseTwoSequences(content);
                int answer = longestAlternatingIncreasing(ts.A, ts.B);

                System.out.println("File Input: " + printName);
                System.out.println("Longest Sequence: " + answer);
            } catch (Exception e) {
                // 出错时给个明显提示，方便调试文件路径
                System.out.println("File Input: " + printName);
                System.out.println("Longest Sequence: 0  (ERROR: cannot read " + base + ")");
            }
        }
    }

    // --------- 存放 A 和 B ----------
    private static class TwoSeq {
        int[] A;
        int[] B;
    }

    /**
     * 在常见路径中尝试读取：
     *   - src/problem3/<base>
     *   - src/problem3/<base>.txt
     *   - <base>
     *   - <base>.txt
     *
     * 所以你的文件既可以叫 longest_seq1，也可以叫 longest_seq1.txt。
     */
    private static String readFileFlexible(String base) throws IOException {
        String noTxt   = base.endsWith(".txt") ? base.substring(0, base.length() - 4) : base;
        String withTxt = noTxt + ".txt";

        String[] candidates = new String[] {
                "src/problem3/" + noTxt,
                "src/problem3/" + withTxt,
                noTxt,
                withTxt
        };

        for (String s : candidates) {
            Path p = Paths.get(s);
            if (Files.exists(p)) {
                return Files.readString(p, StandardCharsets.UTF_8);
            }
        }

        throw new NoSuchFileException("Tried: " + String.join(", ", candidates));
    }

    /**
     * 解析为两个序列 A、B：
     *   tokens = [n1, n2, A(0..n1-1), B(0..n2-1)]
     */
    private static TwoSeq parseTwoSequences(String content) throws IOException {
        BufferedReader br = new BufferedReader(
                new InputStreamReader(
                        new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8)),
                        StandardCharsets.UTF_8));

        List<Integer> tokens = new ArrayList<>();
        String line;
        while ((line = br.readLine()) != null) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) continue; // 支持注释行
            String[] parts = trimmed.split("\\s+");
            for (String part : parts) {
                try {
                    tokens.add(Integer.parseInt(part));
                } catch (NumberFormatException ignore) {
                    // 忽略非整数 token
                }
            }
        }

        if (tokens.size() < 2) {
            throw new IllegalArgumentException("Not enough numbers for n1 and n2");
        }

        int idx = 0;
        int n1 = tokens.get(idx++);
        int n2 = tokens.get(idx++);

        if (tokens.size() < 2 + n1 + n2) {
            throw new IllegalArgumentException("Not enough numbers for A and B");
        }

        TwoSeq ts = new TwoSeq();
        ts.A = new int[n1];
        ts.B = new int[n2];

        for (int i = 0; i < n1; i++) {
            ts.A[i] = tokens.get(idx++);
        }
        for (int j = 0; j < n2; j++) {
            ts.B[j] = tokens.get(idx++);
        }
        return ts;
    }

    // --------- 核心 DP：整体列顺序 + 交替 + 严格递增 ----------

    /**
     * 计算 A、B 之间最长“整体列顺序 + 交替 + 严格递增”的序列长度。
     *
     * 关键区别（根据你的说明）：
     *  - 上一步如果选的是 A[i]，那么当前列号就是 i（1-based）。
     *    下一步必须选 B[j]，并且 j > i，且 B[j] > A[i]。
     *  - 上一步如果选的是 B[j]，那么列号就是 j。
     *    下一步必须选 A[i]，并且 i > j，且 A[i] > B[j]。
     *
     * 这样保证了“整体相对顺序”的列号从左往右严格递增，
     * 而不是仅仅在 A 内、B 内分别保证顺序。
     */
    private static int longestAlternatingIncreasing(int[] A, int[] B) {
        int nA = A.length;
        int nB = B.length;

        // memoA[i] = 最长长度，从选中 A[i] 开始（下一步必须选 B）.
        int[] memoA = new int[nA];
        // memoB[j] = 最长长度，从选中 B[j] 开始（下一步必须选 A）.
        int[] memoB = new int[nB];

        int best = 0;

        // 情况 1：奇数位来自 A（整体序列形如 A,B,A,B,...），可以从任意 A[i] 开始
        for (int i = 0; i < nA; i++) {
            best = Math.max(best, FA(i, A, B, memoA, memoB));
        }

        // 情况 2：奇数位来自 B（B,A,B,A,...），可以从任意 B[j] 开始
        for (int j = 0; j < nB; j++) {
            best = Math.max(best, FB(j, A, B, memoA, memoB));
        }

        return best;
    }

    /**
     * FA(i):
     *   当前最后选的是 A[i]（这一位计入长度），
     *   下一步必须从 B 中选，且：
     *     - 列号 j > i （整体从左往右）
     *     - 值 B[j] > A[i] （严格递增）
     */
    private static int FA(int i, int[] A, int[] B,
                          int[] memoA, int[] memoB) {
        if (memoA[i] != 0) return memoA[i];

        int nB = B.length;
        int best = 1; // 至少包括 A[i]

        // 从后面列号更大的 B[j] 里找所有 B[j] > A[i] 的，尝试接上
        for (int j = i + 1; j < nB; j++) {
            if (B[j] > A[i]) {
                best = Math.max(best, 1 + FB(j, A, B, memoA, memoB));
            }
        }

        memoA[i] = best;
        return best;
    }

    /**
     * FB(j):
     *   当前最后选的是 B[j]（这一位计入长度），
     *   下一步必须从 A 中选，且：
     *     - 列号 i > j
     *     - 值 A[i] > B[j]
     */
    private static int FB(int j, int[] A, int[] B,
                          int[] memoA, int[] memoB) {
        if (memoB[j] != 0) return memoB[j];

        int nA = A.length;
        int best = 1; // 至少包括 B[j]

        // 从后面列号更大的 A[i] 里找所有 A[i] > B[j] 的，尝试接上
        for (int i = j + 1; i < nA; i++) {
            if (A[i] > B[j]) {
                best = Math.max(best, 1 + FA(i, A, B, memoA, memoB));
            }
        }

        memoB[j] = best;
        return best;
    }
}
