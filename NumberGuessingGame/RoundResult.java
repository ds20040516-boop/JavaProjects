public record RoundResult(
        Difficulty difficulty,
        boolean won,
        int attempts,
        int secretNumber,
        double elapsedSeconds) {
}