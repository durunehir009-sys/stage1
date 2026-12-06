import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            while (true) {
                System.out.println("=== Relic Expedition ===");
                System.out.println("1. New Game");
                System.out.println("2. Exit");
                System.out.print("Choose an option: ");

                if (!sc.hasNextLine()) {
                    return;
                }

                String option = sc.nextLine().trim();
                switch (option) {
                    case "1" -> System.out.println("New game selected.");
                    case "2" -> {
                        System.out.println("Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid choice. Enter 1 or 2.");
                }
                System.out.println();
            }
        }
    }
}
