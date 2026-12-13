import java.util.Arrays;

public class CoinChange {

    static int fewestCoins(int[] coins, int amount) {
        int[] dp = new int[amount + 1];
        Arrays.fill(dp, amount + 1);       // "infinity"
        dp[0] = 0;
        for (int a = 1; a <= amount; a++) {
            for (int coin : coins) {
                if (coin <= a) dp[a] = Math.min(dp[a], dp[a - coin] + 1);
            }
        }
        return dp[amount] > amount ? -1 : dp[amount];
    }

    static int countWays(int[] coins, int amount) {
        int[] dp = new int[amount + 1];
        dp[0] = 1;
        for (int coin : coins) {           // coins OUTSIDE => combinations, not permutations
            for (int a = coin; a <= amount; a++) dp[a] += dp[a - coin];
        }
        return dp[amount];
    }

    public static void main(String[] args) {
        int[] coins = {1, 2, 5};
        int amount = 11;
        System.out.println("Fewest coins for " + amount + ": " + fewestCoins(coins, amount));
        System.out.println("Ways to make " + amount + ": " + countWays(coins, amount));
    }
}
