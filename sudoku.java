import java.io.*;
import java.util.*;

public class sudoku {
    private static final int SIZE = 9;

    public static void main(String[] args) {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(System.in))) {
            int[][] grid = readGridFromUser(br);

            System.out.println("\nInput Sudoku:");
            printGrid(grid);

            if (!isGridValid(grid)) {
                System.out.println("\nThe provided grid is invalid (rule violation in initial grid).");
                return;
            }

            if (solveSudoku(grid)) {
                System.out.println("\nSolved Sudoku:");
                printGrid(grid);
            } else {
                System.out.println("\nNo solution exists for the given puzzle.");
            }
        } catch (IOException e) {
            System.out.println("I/O Error: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Input Error: " + e.getMessage());
        }
    }

    /**
     * Reads the Sudoku grid from the user (stdin).
     * Accepts 9 lines (each with digits or '.'/0 for empties), or an 81-character paste.
     * Ignores whitespace and separators; only digits 1-9 and '.'/0 are used.
     */
    private static int[][] readGridFromUser(BufferedReader br) throws IOException {
        System.out.println("Enter the Sudoku puzzle (use 0 or . for empty cells).");
        System.out.println("You may enter 9 lines of 9 numbers each, or paste all 81 characters at once.");
        System.out.println("Example line: 5 3 . . 7 . . . .\n");

        StringBuilder inputBuilder = new StringBuilder();
        // Read lines until we've collected at least 81 "tokens" (digits or '.'/'0')
        while (true) {
            String line = br.readLine();
            if (line == null) break;
            line = line.trim();
            if (line.isEmpty()) continue; // skip blank lines

            inputBuilder.append(line).append("\n");

            // check if we've gathered 81 usable characters
            int count = countUsableChars(inputBuilder.toString());
            if (count >= 81) break;

            // if user already entered 9 non-empty lines, stop and try to parse whatever we have
            long nonEmptyLines = inputBuilder.toString().lines().filter(l -> !l.trim().isEmpty()).count();
            if (nonEmptyLines >= 9 && count > 0) break;
            // else continue reading until we get enough
        }

        List<Integer> tokens = extractTokens(inputBuilder.toString());

        if (tokens.size() < 81) {
            throw new IllegalArgumentException("Not enough data: expected 81 digits (or 9 rows of 9 values). Found " + tokens.size());
        }

        // Use the first 81 tokens
        int[][] grid = new int[SIZE][SIZE];
        for (int i = 0; i < 81; i++) {
            grid[i / 9][i % 9] = tokens.get(i);
        }
        return grid;
    }

    // Count digits and '.'/'0' placeholders present in input
    private static int countUsableChars(String s) {
        int cnt = 0;
        for (char c : s.toCharArray()) {
            if ((c >= '1' && c <= '9') || c == '0' || c == '.') cnt++;
        }
        return cnt;
    }

    // Extract tokens (0..9) from the input text: digits 1-9 -> number, '0' or '.' -> 0
    private static List<Integer> extractTokens(String s) {
        List<Integer> tokens = new ArrayList<>();
        for (char c : s.toCharArray()) {
            if (c >= '1' && c <= '9') tokens.add(c - '0');
            else if (c == '0' || c == '.') tokens.add(0);
            // ignore everything else (spaces, commas, pipes, newlines)
        }
        return tokens;
    }

    // Validate initial grid - no duplicate non-zero in any row, column or 3x3 box
    private static boolean isGridValid(int[][] grid) {
        // rows
        for (int r = 0; r < SIZE; r++) {
            boolean[] seen = new boolean[SIZE + 1];
            for (int c = 0; c < SIZE; c++) {
                int v = grid[r][c];
                if (v == 0) continue;
                if (v < 0 || v > 9) return false;
                if (seen[v]) return false;
                seen[v] = true;
            }
        }
        // cols
        for (int c = 0; c < SIZE; c++) {
            boolean[] seen = new boolean[SIZE + 1];
            for (int r = 0; r < SIZE; r++) {
                int v = grid[r][c];
                if (v == 0) continue;
                if (seen[v]) return false;
                seen[v] = true;
            }
        }
        // boxes
        for (int br = 0; br < SIZE; br += 3) {
            for (int bc = 0; bc < SIZE; bc += 3) {
                boolean[] seen = new boolean[SIZE + 1];
                for (int r = br; r < br + 3; r++) {
                    for (int c = bc; c < bc + 3; c++) {
                        int v = grid[r][c];
                        if (v == 0) continue;
                        if (seen[v]) return false;
                        seen[v] = true;
                    }
                }
            }
        }
        return true;
    }

    // Solve using backtracking
    private static boolean solveSudoku(int[][] grid) {
        int[] pos = findUnassigned(grid);
        if (pos == null) return true; // no empty cell -> solved

        int row = pos[0], col = pos[1];
        for (int num = 1; num <= 9; num++) {
            if (isSafe(grid, row, col, num)) {
                grid[row][col] = num;
                if (solveSudoku(grid)) return true;
                grid[row][col] = 0; // backtrack
            }
        }
        return false; // trigger backtracking
    }

    // Find an unassigned (empty) cell; return null if none
    private static int[] findUnassigned(int[][] grid) {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (grid[r][c] == 0) return new int[]{r, c};
            }
        }
        return null;
    }

    // Check row, column and 3x3 box for validity of placing 'num'
    private static boolean isSafe(int[][] grid, int row, int col, int num) {
        // row
        for (int c = 0; c < SIZE; c++) if (grid[row][c] == num) return false;
        // column
        for (int r = 0; r < SIZE; r++) if (grid[r][col] == num) return false;
        // box
        int startRow = row - row % 3;
        int startCol = col - col % 3;
        for (int r = startRow; r < startRow + 3; r++) {
            for (int c = startCol; c < startCol + 3; c++) {
                if (grid[r][c] == num) return false;
            }
        }
        return true;
    }

    // Nicely print 9x9 grid with separators
    private static void printGrid(int[][] grid) {
        for (int r = 0; r < SIZE; r++) {
            if (r % 3 == 0 && r != 0) System.out.println("------+-------+------");
            for (int c = 0; c < SIZE; c++) {
                if (c % 3 == 0 && c != 0) System.out.print("| ");
                System.out.print(grid[r][c] == 0 ? ". " : (grid[r][c] + " "));
            }
            System.out.println();
        }
    }
}
