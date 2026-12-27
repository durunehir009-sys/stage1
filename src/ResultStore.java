import java.io.BufferedReader;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Arrays;

public class ResultStore {
    static boolean validName(String name) {
        return name != null && name.matches("[A-Za-z0-9_-]{1,20}");
    }

    private static boolean validOutcome(String outcome) {
        return "VICTORY".equals(outcome) || "DEFEAT".equals(outcome) || "ABANDONED".equals(outcome);
    }

    public static boolean appendResult(String path, String name, int score, String outcome) {
        if (path == null || path.isBlank() || !validName(name) || score < 0 || !validOutcome(outcome)) {
            return false;
        }

        try (RandomAccessFile file = new RandomAccessFile(path, "rw")) {
            long size = file.length();
            if (size > 0) {
                file.seek(size - 1);
                int last = file.read();
                if (last != '\n' && last != '\r') {
                    file.write('\n');
                }
            }
            String record = name + "|" + score + "|" + outcome + "\n";
            file.write(record.getBytes(StandardCharsets.UTF_8));
            return true;
        } catch (IOException | SecurityException e) {
            return false;
        }
    }

    public static String[][] loadRecords(String path) {
        if (path == null || path.isBlank()) return new String[0][3];

        String[][] records = new String[50][];
        int count = 0;
        try (BufferedReader input = Files.newBufferedReader(Path.of(path), StandardCharsets.UTF_8)) {
            String line;
            while (count < records.length && (line = input.readLine()) != null) {
                String[] fields = line.split("\\|", -1);
                if (fields.length != 3 || !validName(fields[0]) || !validOutcome(fields[2])) continue;
                if (!fields[1].matches("[0-9]+")) continue;
                try {
                    Integer.parseInt(fields[1]);
                } catch (NumberFormatException e) {
                    continue;
                }
                records[count++] = fields;
            }
        } catch (IOException | InvalidPathException | SecurityException e) {
            return new String[0][3];
        }
        return Arrays.copyOf(records, count);
    }

    public static int highestWinningScore(String[][] records) {
        int highest = -1;
        for (String[] record : records) {
            if (record[2].equals("VICTORY")) {
                int score = Integer.parseInt(record[1]);
                if (score > highest) highest = score;
            }
        }
        return highest;
    }
}
