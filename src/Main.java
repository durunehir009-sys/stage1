import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        Expedition game = new Expedition();
        while (true) {
            System.out.println("Relic Expedition | 1 - Yeni oyun | 0 - Çıkış");
            if (!input.hasNextLine()) return;
             String choice = input.nextLine().trim();
            if (choice.equals("0")) return;
            if (!choice.equals("1")) {
                System.out.println("1 veya 0 gir.");
                continue;
            }

            int rows = readSize(input, "Satır");
            if (rows == 0) return;
            int cols = readSize(input, "Sütun");
            if (cols == 0) return;
            game.startNewGame(rows, cols);
            play(input, game);
        }
    }

    private static int readSize(Scanner input, String text) {
        while (true) {
            System.out.print(text + " (5-12): ");
            if (!input.hasNextLine()) return 0;
            String size = input.nextLine().trim();
            if (size.matches("[5-9]|1[0-2]")) {
                return Integer.parseInt(size);
            }
            System.out.println("5 ile 12 arasında bir sayı gir.");
        }
    }

    private static void play(Scanner input, Expedition game) {
        System.out.println("Üç eseri (R) topla, enerjin bitmeden çıkışa (X) ulaş.");
        System.out.println("@ Oyuncu | S Başlangıç | . Boş | H Tuzak (-2) | C Erzak (+5)");
        System.out.println("Her adım 1 enerji harcar.");

        while (true) {
            System.out.println(game.renderMap());
            System.out.println("Enerji: " + game.getEnergy() + "/" + game.getMaxEnergy()
                    + " | Eser: " + game.getCollectedRelics() + "/" + game.getRequiredRelics()
                    + " | Adım: " + game.getMoves());
            if (!game.getStatus().equals("ACTIVE")) {
                System.out.println(game.getStatus() + " | Puan: " + game.getScore());
                return;
            }

            System.out.print("U yukarı, D aşağı, L sol, R sağ, 0 menü: ");
            if (!input.hasNextLine()) return;
            String direction = input.nextLine();
            if (direction.equals("0")) return;
            String result = game.move(direction);
            if (result.equals("BLOCKED")) {
                System.out.println("Haritanın dışına çıkamazsın.");
            } else if (result.equals("INVALID_COMMAND")) {
                System.out.println("Geçersiz yön.");
            }
        }
    }
}
