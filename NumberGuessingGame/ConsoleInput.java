import java.util.Scanner;

public class ConsoleInput {
    private final Scanner scanner;

    public ConsoleInput(Scanner scanner) {
        this.scanner = scanner;
    }

    public int readMenuChoice(int min, int max) {
        while (true) {
            System.out.print("Enter your choice: ");
            String raw = scanner.nextLine().trim();
            try {
                int choice = Integer.parseInt(raw);
                if (choice >= min && choice <= max) {
                    return choice;
                }
            } catch (NumberFormatException ignored) {
                // Handled by the prompt below
            }
            System.out.println("Invalid choice. Enter a number from " + min + " to " + max + ".");
        }
    }

    public String readGuessOrHint() {
        System.out.print("Enter your guess: ");
        return scanner.nextLine().trim();
    }

    public boolean readPlayAgain() {
        while (true) {
            System.out.print("\nPlay another round? (yes/no): ");
            String answer = scanner.nextLine().trim().toLowerCase();
            if (answer.equals("yes") || answer.equals("y")) {
                return true;
            }
            if (answer.equals("no") || answer.equals("n")) {
                return false;
            }
            System.out.println("Please type yes or no.");
        }
    }
}
