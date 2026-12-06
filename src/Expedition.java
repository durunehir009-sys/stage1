import java.util.Arrays;
import java.util.Random;

public class Expedition {
    private static final int RELIC_COUNT = 3;

    private char[][] map = new char[0][0];
    private int row = -1;
    private int column = -1;
    private int energy = 0;
    private int maxEnergy = 0;
    private int collectedRelics = 0;
    private int requiredRelics = 0;
    private int moves = 0;
    private String status = "NOT STARTED";

    public boolean startNewGame (int rows, int cols) {
        if (rows < 5 || rows > 12 || cols < 5 || cols > 12) {
            return false;
        }

        map = new char[rows][cols];
        for (char[] mapRow : map) {
            Arrays.fill(mapRow, '.');
        }
        map[0][0] = 'S';

        Random random = new Random(System.currentTimeMillis());
        placeTiles(random, 'X', 1);
        placeTiles(random, 'R', RELIC_COUNT);
        placeTiles(random, 'H', 3);
        placeTiles(random, 'C', 1);

        row = 0;
        column = 0;
        maxEnergy = 4 * rows * cols;
        energy = maxEnergy;
        collectedRelics = 0;
        requiredRelics = RELIC_COUNT;
        moves = 0;
        status = "ACTIVE";
        return true;
    }

    private void placeTiles(Random random, char tile, int count) {
        while (count > 0) {
            int tileRow = random.nextInt(map.length);
            int tileColumn = random.nextInt(map[tileRow].length);
            if (map[tileRow][tileColumn] == '.') {
                map[tileRow][tileColumn] = tile;
                count--;
            }
        }
    }

    public char[][] getMap() {
        char[][] copy = new char[map.length][];
        for (int i = 0; i < map.length; i++) {
            copy[i] = map[i].clone();
        }
        return copy;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    public int getEnergy() {
        return energy;
    }

    public int getMaxEnergy() {
        return maxEnergy;
    }

    public int getCollectedRelics() {
        return collectedRelics;
    }

    public int getRequiredRelics() {
        return requiredRelics;
    }

    public int getMoves() {
        return moves;
    }

    public String getStatus() {
        return status;
    }

    public int getScore() {
        return 100 * collectedRelics + 5 * energy;
    }

    public String move(String direction) {
        if (!status.equals("ACTIVE")) {
            return "NOT ACTIVE";
        }

        int nextRow = row;
        int nextColumn = column;
        switch (direction) {
            case "U" -> nextRow--;
            case "D" -> nextRow++;
            case "L" -> nextColumn--;
            case "R" -> nextColumn++;
            case null, default -> {
                return "INVALID COMMAND";
            }
        }
        if (nextRow < 0 || nextRow >= map.length
                || nextColumn < 0 || nextColumn >= map[nextRow].length) {
            return "BLOCKED";
        }

        row = nextRow;
        column = nextColumn;
        moves++;
        energy--;
        if (energy == 0) {
            status = "DEFEAT";
            return status;
        }

        char tile = map[row][column];
        switch (tile) {
            case 'R' -> {
                collectedRelics++;
                map[row][column] = '.';
            }
            case 'H' -> energy = Math.max(0, energy - 2);
            case 'C' -> {
                energy = Math.min(maxEnergy, energy + 5);
                map[row][column] = '.';
            }
        }

        if (energy == 0) {
            status = "DEFEAT";
            return status;
        }
        if (tile == 'X') {
            status = collectedRelics == requiredRelics ? "VICTORY" : "ABANDONED";
            return status;
        }
        return "MOVED";
    }

    public String renderMap() {
        StringBuilder display = new StringBuilder();
        for (int i = 0; i < map.length; i++) {
            if (i > 0) {
                display.append('\n');
            }
            for (int j = 0; j < map[i].length; j++) {
                if (j > 0) {
                    display.append(' ');
                }
                display.append(i == row && j == column ? '@' : map[i][j]);
            }
        }
        return display.toString();
    }
}
