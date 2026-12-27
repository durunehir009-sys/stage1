import java.io.File;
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
        System.out.println("Her adım 1 enerji harcar. U yukarı, D aşağı, L sol, R sağ.");
        System.out.println("Komutlar: " + game.execute("help"));
        displayGame(game);

        while (game.getStatus().equals("ACTIVE")) {
            System.out.print("Komut: ");
            if (!input.hasNextLine()) return;
            String direction = input.nextLine();
            String result = game.execute(direction);
            switch (result) {
                case "BLOCKED" -> System.out.println("Haritanın dışına çıkamazsın.");
                case "INVALID_COMMAND" -> System.out.println("Geçersiz komut. Komutları görmek için help yaz.");
                case "MOVED", "VICTORY", "DEFEAT", "ABANDONED", "QUIT" -> displayGame(game);
                default -> System.out.println(result);
            }
        }
        System.out.println(game.getStatus() + " | Puan: " + game.getScore());
        saveResult(input, game);
    }

    private static void displayGame(Expedition game) {
        System.out.println(game.renderMap());
        System.out.println("Enerji: " + game.getEnergy() + "/" + game.getMaxEnergy()
                + " | Eser: " + game.getCollectedRelics() + "/" + game.getRequiredRelics()
                + " | Adım: " + game.getMoves());
    }

    private static void saveResult(Scanner input, Expedition game) {
        String name;
        do {
            System.out.print("Oyuncu adı (1-20 karakter, A-Z, a-z, 0-9, _ veya -): ");
            if (!input.hasNextLine()) {
                System.out.println("İsim girilmedi, sonuç kaydedilemedi.");
                return;
            }
            name = input.nextLine();
        } while (!ResultStore.validName(name));

        String path = "data/results.txt";
        new File("data").mkdirs();
        if (!ResultStore.appendResult(path, name, game.getScore(), game.getStatus())) {
            System.out.println("Sonuç kaydedilemedi.");
        }

        int highest = ResultStore.highestWinningScore(ResultStore.loadRecords(path));
        if (highest == -1) {
            System.out.println("Kayıtlı galibiyet yok.");
        } else {
            System.out.println("En yüksek galibiyet puanı: " + highest);
        }
    }
}
