package problem2;

import java.io.*;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Arrays;

public class HW5Problem2MorseVowels {

    // Morse codes for vowels A, E, I, O, U
    private static final String[] VOWEL_CODES = {
            ".-",   // A
            ".",    // E
            "..",   // I
            "---",  // O
            "..-"   // U
    };

    public static void main(String[] args) {
        for (int i = 1; i <= 4; i++) {
            String logicName = "vowel_input" + i;   // your actual file name (no extension)
            String printName = logicName + ".txt";  // required print format
            try {
                String raw = readNoExtension(logicName);
                // Keep only '.' and '-' (ignore digits like '13', spaces, etc.)
                String s = raw.replaceAll("[^.-]", "");
                // Optional: if empty, treat as 0 combinations per assignment wording
                BigInteger ways = s.isEmpty() ? BigInteger.ZERO : countVowelCombinations(s);

                System.out.println("File Input: " + printName);
                System.out.println("The Number of Vowel combinations is: " + ways);
            } catch (IOException e) {
                System.out.println("File Input: " + printName);
                System.out.println("The Number of Vowel combinations is: 0");
            }
        }
    }

    /** Read file located under src/problem2 (no .txt extension needed). */
    private static String readNoExtension(String baseName) throws IOException {
        Path srcPath = Paths.get("src/problem2/" + baseName);
        if (Files.exists(srcPath)) return Files.readString(srcPath, StandardCharsets.UTF_8);

        Path binPath = Paths.get("bin/problem2/" + baseName);
        if (Files.exists(binPath)) return Files.readString(binPath, StandardCharsets.UTF_8);

        InputStream is = HW5Problem2MorseVowels.class.getResourceAsStream(baseName);
        if (is != null) try (is) { return new String(is.readAllBytes(), StandardCharsets.UTF_8); }

        Path rootPath = Paths.get(baseName);
        if (Files.exists(rootPath)) return Files.readString(rootPath, StandardCharsets.UTF_8);

        throw new NoSuchFileException(baseName);
    }

    /** DP: number of ways to segment s using only vowel Morse codes. */
    private static BigInteger countVowelCombinations(String s) {
        int n = s.length();
        BigInteger[] dp = new BigInteger[n + 1];
        Arrays.fill(dp, BigInteger.ZERO);
        dp[0] = BigInteger.ONE;

        for (int i = 1; i <= n; i++) {
            for (String code : VOWEL_CODES) {
                int len = code.length();
                if (i >= len && s.regionMatches(i - len, code, 0, len)) {
                    dp[i] = dp[i].add(dp[i - len]);
                }
            }
        }
        return dp[n];
    }
}
