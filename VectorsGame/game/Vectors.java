package game;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Random;
import java.util.Scanner;

public class Vectors {
    private int row;
    private int column;
    private String[][] board = new String[8][8];
    Scanner scanner = new Scanner(System.in);
    private Random random = new Random();
    private int HScore = 0;
    private int CScore = 0;
    private int LHS = 0;
    private int LRS = 0;
    private int rounds = 20;
    private int turn = 1;
    private int highScore = 0;
    private String highScoreName = "NONE";

    public static void main(String[] args) {
        Vectors game = new Vectors();
        game.run();
    }

    public void run() {
        loadHighScore();
        setRounds();
        setBoard();

        HScore = 0;
        CScore = 0;
        LHS = 0;
        LRS = 0;

        System.out.println();
        System.out.println("Starting a game with " + rounds + " rounds.");
        System.out.println("Each round has one X move and one C move.");
        showBoard();

        for (turn = 1; turn <= rounds; turn++) {
            System.out.println();
            System.out.println("Starting round " + turn + " of " + rounds + ".");

            int previousHScore = HScore;
            int previousCScore = CScore;

            move();
            computerMove();
            score();

            System.out.println();
            info();
            showBoard();
            System.out.println("Completed " + turn + " of " + rounds + " rounds.");

            LHS = HScore - previousHScore;
            LRS = CScore - previousCScore;
        }

        System.out.println();
        System.out.println("Game over. All " + rounds + " rounds are complete.");

        int finalScore = HScore - CScore;
        System.out.println("Final Score (Player - Computer): " + finalScore);

        if (finalScore > 0) {
            System.out.println("Player wins!");
        } else if (finalScore < 0) {
            System.out.println("Computer wins!");
        } else {
            System.out.println("It's a tie!");
        }

        saveHighScore(finalScore);
    }

    public void setRounds() {
        boolean check = false;
        System.out.println("Please enter the amount of rounds you want to play between 9-20.");
        System.out.print("Press Enter for the default of 20: ");

        while (check == false) {
            String input = scanner.nextLine();

            if (input.equals("")) {
                rounds = 20;
                check = true;
            } else {
                Scanner numberScanner = new Scanner(input);

                if (numberScanner.hasNextInt()) {
                    int selectedRounds = numberScanner.nextInt();

                    if (numberScanner.hasNext() == false) {
                        if (selectedRounds >= 9 && selectedRounds <= 20) {
                            rounds = selectedRounds;
                            check = true;
                        }
                    }
                }
                numberScanner.close();
            }

            if (check == false) {
                System.out.print("Please enter a whole number between 9-20, or press Enter for 20: ");
            }
        }
    }

    public void setBoard() {
        for (row = 0; row < 8; row++) {
            for (column = 0; column < 8; column++) {
                board[row][column] = " ";
            }
        }
        row = 0;
        column = 0;
    }

    public void info() {
        System.out.println("**************************************");
        System.out.println("- V E C T O R S                      *");
        System.out.println("**************************************");
        System.out.printf("- %-35s*%n", "High Score: " + highScoreName + " – " + highScore);
        System.out.println("**************************************");
        System.out.printf("- Player Score: %5d Last Round %3d *%n", HScore, LHS);
        System.out.printf("- Computer Score: %3d Last Round %3d *%n", CScore, LRS);
        System.out.println("**************************************");
        System.out.printf("- %-35s*%n", "Turn " + turn + " of " + rounds);
        System.out.println("**************************************");
    }

    public void showBoard() {
        System.out.println("  0   1   2   3   4   5   6   7");

        for (int tr = 0; tr < 8; tr++) {
            System.out.println("---------------------------------");

            for (int tc = 0; tc < 8; tc++) {
                String mark = " ";

                if (board[tr][tc].equals(" h")) {
                    mark = "X";
                } else if (board[tr][tc].equals(" r")) {
                    mark = "C";
                }

                System.out.print("| " + mark + " ");
            }
            System.out.println("| " + tr);
        }
        System.out.println("---------------------------------");
    }

    public void move() {
        boolean validMove = false;

        while (validMove == false) {
            System.out.print("Player(X) Turn (Row Col): ");
            String input = scanner.nextLine();
            Scanner coordinates = new Scanner(input);

            int newRow = -1;
            int newColumn = -1;
            boolean validInput = false;

            if (coordinates.hasNextInt()) {
                newRow = coordinates.nextInt();

                if (coordinates.hasNextInt()) {
                    newColumn = coordinates.nextInt();

                    if (coordinates.hasNext() == false) {
                        validInput = true;
                    }
                }
            }
            coordinates.close();

            if (validInput == false) {
                System.out.println("Invalid move. Enter two whole numbers, such as 3 6.");
            } else if (newRow < 0 || newRow > 7 || newColumn < 0 || newColumn > 7) {
                System.out.println("Invalid move. Row and column must be between 0 and 7.");
            } else if (board[newRow][newColumn].equals(" ") == false) {
                System.out.println("That square is occupied. Please try again.");
            } else {
                setRow(newRow);
                setCol(newColumn);
                board[getRow()][getCol()] = " h";
                validMove = true;
            }
        }
    }

    public void computerMove() {
        boolean validMove = false;

        while (validMove == false) {
            int computerRow = random.nextInt(8);
            int computerColumn = random.nextInt(8);

            if (board[computerRow][computerColumn].equals(" ")) {
                setRow(computerRow);
                setCol(computerColumn);
                board[getRow()][getCol()] = " r";
                System.out.println("Computer(C) played: " + getRow() + " " + getCol());
                validMove = true;
            }
        }
    }

    public void setRow(int row) {
        this.row = row;
    }

    public int getRow() {
        return row;
    }

    public void setCol(int col) {
        this.column = col;
    }

    public int getCol() {
        return column;
    }

    public void score() {
        HScore = 0;
        CScore = 0;

        for (row = 0; row < 8; row++) {
            scoreLine(row, 0, 0, 1);
        }

        for (column = 0; column < 8; column++) {
            scoreLine(0, column, 1, 0);
        }

        for (column = 0; column < 8; column++) {
            scoreLine(0, column, 1, 1);
        }
        for (row = 1; row < 8; row++) {
            scoreLine(row, 0, 1, 1);
        }

        for (column = 0; column < 8; column++) {
            scoreLine(0, column, 1, -1);
        }
        for (row = 1; row < 8; row++) {
            scoreLine(row, 7, 1, -1);
        }

    }

    private void scoreLine(int startRow, int startCol, int rowChange, int colChange) {
        int HPointCounter = 0;
        int CPointCounter = 0;
        int r = startRow;
        int c = startCol;

        while (r >= 0 && r < 8 && c >= 0 && c < 8) {
            if (board[r][c].equals(" h")) {
                CScore = CScore + pointsForLength(CPointCounter);
                CPointCounter = 0;
                HPointCounter++;
            } else if (board[r][c].equals(" r")) {
                HScore = HScore + pointsForLength(HPointCounter);
                HPointCounter = 0;
                CPointCounter++;
            } else {
                HScore = HScore + pointsForLength(HPointCounter);
                CScore = CScore + pointsForLength(CPointCounter);
                HPointCounter = 0;
                CPointCounter = 0;
            }

            r = r + rowChange;
            c = c + colChange;
        }

        HScore = HScore + pointsForLength(HPointCounter);
        CScore = CScore + pointsForLength(CPointCounter);
    }

    private int pointsForLength(int count) {
        int points = 0;

        while (count >= 5) {
            points = points + 10;
            count = count - 5;
        }

        if (count == 4) {
            points = points + 6;
        } else if (count == 3) {
            points = points + 4;
        }

        return points;
    }

    public void loadHighScore() {
        File file = new File("vectors_highscore.txt");
        highScore = 0;
        highScoreName = "NONE";

        if (file.exists()) {
            try {
                Scanner saveScanner = new Scanner(file);

                if (saveScanner.hasNextLine()) {
                    highScoreName = saveScanner.nextLine();
                }
                if (saveScanner.hasNextInt()) {
                    highScore = saveScanner.nextInt();
                }
                saveScanner.close();
            } catch (FileNotFoundException e) {
                System.out.println("No saved high score was found.");
            }
        }
    }

    public void saveHighScore(int finalScore) {
        if (finalScore > highScore) {
            System.out.println("New high score! Enter your name (1-12 characters): ");
            boolean validName = false;

            while (validName == false) {
                highScoreName = scanner.nextLine();
                if (highScoreName.length() >= 1 && highScoreName.length() <= 12) {
                    validName = true;
                } else {
                    System.out.print("Please enter a name with 1-12 characters: ");
                }
            }

            highScore = finalScore;

            try {
                PrintWriter saveFile = new PrintWriter("vectors_highscore.txt");
                saveFile.println(highScoreName);
                saveFile.println(highScore);
                saveFile.close();
                System.out.println("High score saved.");
            } catch (FileNotFoundException e) {
                System.out.println("Could not save the high score.");
            }
        }
    }
}