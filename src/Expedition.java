import java.util.Locale;
import java.util.Random;

public class Expedition {
    private char[][] map = new char[0][0];
    private int row = -1;
    private int column = -1;
    private int energy = 0;
    private int maxEnergy = 0;
    private int collectedRelics = 0;
    private int requiredRelics = 0;
    private int moves = 0;
    private String status = "NOT_STARTED";

    public boolean startNewGame(int rows, int cols) {
        if (rows < 5 || rows > 12 || cols < 5 || cols > 12) {
            return false;
        }

        map = new char[rows][cols];
        for (char[] line : map) {
            java.util.Arrays.fill(line, '.');
        }
        map[0][0] = 'S';
        Random random = new Random(System.currentTimeMillis());
        for (char tile : "XRRRHHHC".toCharArray()) {
            int r, c;
            do {
                r = random.nextInt(rows);
                c = random.nextInt(cols);
            } while (map[r][c] != '.');
            map[r][c] = tile;
        }

        row = 0;
        column = 0;
        maxEnergy = 4 * rows * cols;
        energy = maxEnergy;
        collectedRelics = 0;
        requiredRelics = 3;
        moves = 0;
        status = "ACTIVE";
        return true;
    }

    public char[][] getMap() {
        char[][] copy = new char[map.length][];
        for (int i = 0; i < map.length; i++) {
            copy[i] = map[i].clone();
        }
        return copy;
    }

    public String execute(String command) {
        if (command == null) return "INVALID_COMMAND";

        String choice = command.strip().toUpperCase(Locale.ROOT);
        switch (choice) {
            case "U", "D", "L", "R":
                return move(choice);
            case "STATUS":
                return getStatus();
            case "MAP":
                return renderMap();
            case "HELP":
                return "U D L R status map help quit";
            case "QUIT":
                if (!status.equals("ACTIVE")) return "NOT_ACTIVE";
                status = "ABANDONED";
                return "QUIT";
            default:
                return "INVALID_COMMAND";
        }
    }

    public String move(String direction) {
        if (!status.equals("ACTIVE")) {
            return "NOT_ACTIVE";
        }

        int nextRow = row;
        int nextColumn = column;
        if ("U".equals(direction)) {
            nextRow--;
        } else if ("D".equals(direction)) {
            nextRow++;
        } else if ("L".equals(direction)) {
            nextColumn--;
        } else if ("R".equals(direction)) {
            nextColumn++;
        } else {
            return "INVALID_COMMAND";
        }

        if (nextRow < 0 || nextRow >= map.length || nextColumn < 0 || nextColumn >= map[0].length) {
            return "BLOCKED";
        }

        row = nextRow;
        column = nextColumn;
        moves++;
        energy--;
        if (energy > 0) {
            applyTile();
        }
        if (energy == 0) {
            status = "DEFEAT";
        }
        return status.equals("ACTIVE") ? "MOVED" : status;
    }

    private void applyTile() {
        switch (map[row][column]) {
            case 'R':
                collectedRelics++;
                map[row][column] = '.';
                break;
            case 'C':
                energy = Math.min(maxEnergy, energy + 5);
                map[row][column] = '.';
                break;
            case 'H':
                energy = Math.max(0, energy - 2);
                break;
            case 'X':
                status = collectedRelics == requiredRelics ? "VICTORY" : "ABANDONED";
                break;
        }
    }

    public String renderMap() {
        StringBuilder result = new StringBuilder();
        for (int r = 0; r < map.length; r++) {
            if (r > 0) result.append('\n');
            for (int c = 0; c < map[r].length; c++) {
                if (c > 0) result.append(' ');
                result.append(r == row && c == column ? '@' : map[r][c]);
            }
        }
        return result.toString();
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
}
