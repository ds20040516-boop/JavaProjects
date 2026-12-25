public enum Difficulty {
    EASY("Easy", 10),
    MEDIUM("Medium", 5),
    HARD("Hard", 3);

    private final String label;
    private final int chances;

    Difficulty(String label, int chances) {
        this.label = label;
        this.chances = chances;
    }

    public String getLabel() {
        return label;
    }

    public int getChances() {
        return chances;
    }
}
