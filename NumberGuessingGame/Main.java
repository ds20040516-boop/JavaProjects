import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try(Scanner scanner = new Scanner(System.in)) {
            ConsoleInput input = new ConsoleInput(scanner);
            ScoreBoard scoreBoard = new ScoreBoard();
            Game game = new Game(input, scoreBoard);
            game.start();
        }
    }
}
