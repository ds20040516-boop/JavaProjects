
import java.util.EnumMap;
import java.util.Map;

public class ScoreBoard {
    private final Map<Difficulty, Integer> bestScores = new EnumMap<>(Difficulty.class);

    public Integer getBest(Difficulty difficulty) {
        return bestScores.get(difficulty);
    }

    public boolean recordWin(Difficulty difficulty, int attempts) {
        Integer currentBest = bestScores.get(difficulty);

        if (currentBest == null || attempts < currentBest) {
            bestScores.put(difficulty, attempts);
            return true;
        }

        return false;
    }

    public boolean isEmpty() {
        return bestScores.isEmpty();
    }
}