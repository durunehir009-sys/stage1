import java.util.Locale;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Expedition expedition = new Expedition();
        while (true) {
            System.out.println("=== Relic Expedition ===");
            System.out.println("1. New Game");
            System.out.println("2. Exit");
            System.out.print("Choose an option: ");

            if (!sc.hasNextLine()) {
                sc.close();
                return;
            }

            String option = sc.nextLine().trim();
            switch (option) {
                case "1" -> play(sc, expedition);
                case "2" -> {
                    System.out.println("Goodbye!");
                    sc.close();
                    return;
                }
                default -> System.out.println("Invalid choice. Enter 1 or 2.");
            }
            System.out.println();
        }
    }

    private static void play(Scanner sc, Expedition expedition) {
        int rows = readDimension(sc, "Rows");
        if (rows == 0) {
            return;
        }
        int columns = readDimension(sc, "Columns");
        if (columns == 0) {
            return;
        }
        expedition.startNewGame(rows, columns);

        System.out.println("Collect all relics before reaching the exit.");
        System.out.println("@ Player   S Start   X Exit   R Relic   H Hazard   C Supply   . Empty");
        System.out.println("Every move costs 1 energy. Hazards cost 2 more. Supplies restore up to 5.");
        while (expedition.getStatus().equals("ACTIVE")) {
            showState(expedition);
            System.out.print("Move (U/D/L/R): ");
            if (!sc.hasNextLine()) {
                return;
            }
            String direction = sc.nextLine().trim().toUpperCase();
            switch (expedition.move(direction)) {
                case "BLOCKED" -> System.out.println("You cannot move outside the map.");
                case "INVALID_COMMAND" -> System.out.println("Enter U, D, L or R.");
            }
        }

        showState(expedition);
        System.out.println("Outcome: " + expedition.getStatus());
        System.out.println("Score: " + expedition.getScore());
    }

    private static int readDimension(Scanner sc, String label) {
        while (true) {
            System.out.print(label + " (5–12): ");
            if (!sc.hasNextLine()) {
                return 0;
            }
            Scanner line = new Scanner(sc.nextLine().trim());
            int dimension = line.hasNextInt() ? line.nextInt() : 0;
            boolean valid = dimension >= 5 && dimension <= 12 && !line.hasNext();
            line.close();
            if (valid) {
                return dimension;
            }
            System.out.println("Enter a whole number from 5 to 12.");
        }
    }

    private static void showState(Expedition expedition) {
        System.out.println(expedition.renderMap());
        System.out.printf("Energy: %d/%d | Relics: %d/%d | Moves: %d%n",
                expedition.getEnergy(), expedition.getMaxEnergy(),
                expedition.getCollectedRelics(), expedition.getRequiredRelics(),
                expedition.getMoves());
    }
}
