import java.util.Random;

public class Game {
    private static final int MIN_NUMBER = 1;
    private static final int MAX_NUMBER = 100;

    private final ConsoleInput input;
    private final ScoreBoard scoreBoard;
    private final Random random = new Random();

    public Game(ConsoleInput input, ScoreBoard scoreBoard) {
        this.input = input;
        this.scoreBoard = scoreBoard;
    }

    public void start() {
        System.out.println("Welcome to the Number Guessing Game!");
        System.out.println("I'm thinking of a number between " + MIN_NUMBER + " and " + MAX_NUMBER + ".");
        System.out.println("Guess the number before your chances run out.");
        System.out.println("Tip: Type 'hint' during a round for one clue (does not cost a chance).");

        do {
            Difficulty difficulty = selectDifficulty();
            RoundResult result = playRound(difficulty);
            printRoundSummary(result);
        } while (input.readPlayAgain());

        printFinalHighScores();
        System.out.println("Thanks for playing!");
    }

    private Difficulty selectDifficulty() {
        System.out.println("\nPlease select the difficulty level:");
        Difficulty[] levels = Difficulty.values();
        for (int i = 0; i < levels.length; i++) {
            Integer best = scoreBoard.getBest(levels[i]);
            String bestText = (best == null) ? "" : " [Best: " + best + "]";
            System.out.printf("%d. %s (%d chances)%s%n",
                    i + 1, levels[i].getLabel(), levels[i].getChances(), bestText);
        }

        int choice = input.readMenuChoice(1, levels.length);
        return levels[choice - 1];
    }

    private RoundResult playRound(Difficulty difficulty) {
        int secretNumber = random.nextInt(MAX_NUMBER - MIN_NUMBER + 1) + MIN_NUMBER;
        int maxChances = difficulty.getChances();
        int attempts = 0;
        boolean hintUsed = false;

        System.out.println("\nGreat! You have selected the " + difficulty.getLabel() + " difficulty level.");
        System.out.println("You have " + maxChances + " chances to guess the correct number.");
        System.out.println("Let's start the game!");

        long startTimeNanos = System.nanoTime();

        while (attempts < maxChances) {
            String raw = input.readGuessOrHint();

            if (raw.equalsIgnoreCase("hint")) {
                if (hintUsed) {
                    System.out.println("You already used your hint for this round.");
                } else {
                    hintUsed = true;
                    System.out.println("Hint: " + buildHint(secretNumber));
                }
                continue;
            }

            Integer guess = parseGuess(raw);
            if (guess == null) {
                System.out.println("Please enter a whole number between "
                        + MIN_NUMBER + " and " + MAX_NUMBER + " (or 'hint').");
                continue;
            }

            attempts++;

            if (guess == secretNumber) {
                double elapsedSeconds = (System.nanoTime() - startTimeNanos) / 1_000_000_000.0;

                return new RoundResult(difficulty, true, attempts, secretNumber, elapsedSeconds);
            }

            if (secretNumber < guess) {
                System.out.println("Incorrect! The number is less than " + guess + ".");
            } else {
                System.out.println("Incorrect! The number is greater than " + guess + ".");
            }

            int remaining = maxChances - attempts;
            if (remaining > 0) {
                System.out.println("Chances left: " + remaining);
            }
        }

        double elapsedSeconds = (System.nanoTime() - startTimeNanos) / 1_000_000_000.0;
        return new RoundResult(difficulty, false, attempts, secretNumber, elapsedSeconds);
    }

    private void printRoundSummary(RoundResult result) {
        if (result.won()) {
            System.out.printf(
                    "Congratulations! You guessed the correct number in %d %s (%.1f seconds).%n",
                    result.attempts(),
                    result.attempts() == 1 ? "attempt" : "attempts",
                    result.elapsedSeconds()
            );
            if (scoreBoard.recordWin(result.difficulty(), result.attempts())) {
                System.out.println("New high score for " + result.difficulty().getLabel()
                        + ": " + result.attempts() + "!");
            }
        } else {
            System.out.printf(
                    "Game over! You ran out of chances after %.1f seconds. The number was %d.%n",
                    result.elapsedSeconds(),
                    result.secretNumber()
            );
        }
    }

    private Integer parseGuess(String raw) {
        try {
            int value = Integer.parseInt(raw);
            if (value >= MIN_NUMBER && value <= MAX_NUMBER) {
                return value;
            }
        } catch (NumberFormatException ignored) {
            // Invalid integer input
        }
        return null;
    }

    private String buildHint(int secretNumber) {
        String parity = (secretNumber % 2 == 0) ? "even" : "odd";

        int lowBound = Math.max(MIN_NUMBER, ((secretNumber - 1) / 10) * 10 + 1);
        int highBound = Math.min(MAX_NUMBER, lowBound + 9);

        return "The number is " + parity + " and lies between " + lowBound + " and " + highBound + ".";
    }

    private void printFinalHighScores() {
        if (scoreBoard.isEmpty()) {
            return;
        }

        System.out.println("\nSession High Scores (fewest attempts):");

        for (Difficulty difficulty : Difficulty.values()) {
            Integer best = scoreBoard.getBest(difficulty);
            if (best != null) {
                System.out.println("- " + difficulty.getLabel() + ": " + best);
            }
        }
    }
}
