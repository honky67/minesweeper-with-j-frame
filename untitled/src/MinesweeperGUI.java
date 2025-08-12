import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class MinesweeperGUI {
    private static final int EASY_SIZE = 9;
    private static final int EASY_MINES = 10;
    private static final int MEDIUM_SIZE = 16;
    private static final int MEDIUM_MINES = 40;
    private static final int HARD_SIZE = 20;
    private static final int HARD_MINES = 80;

    private int size;
    private int mines;
    private int[][] board;
    private boolean[][] revealed;
    private boolean[][] flagged;
    private boolean[][] mineLocations;
    private JButton[][] buttons;
    private JFrame frame;
    private JLabel statusLabel;
    private int flagsPlaced;
    private int correctFlags;
    private boolean gameOver;
    private boolean win;

    public MinesweeperGUI() {
        showDifficultyDialog();
        initializeGame();
        createGUI();
    }

    private void showDifficultyDialog() {
        String[] options = {"Easy", "Medium", "Hard"};
        int choice = JOptionPane.showOptionDialog(null,
                "Select difficulty level:",
                "Minesweeper",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]);

        switch (choice) {
            case 0:
                size = EASY_SIZE;
                mines = EASY_MINES;
                break;
            case 1:
                size = MEDIUM_SIZE;
                mines = MEDIUM_MINES;
                break;
            case 2:
                size = HARD_SIZE;
                mines = HARD_MINES;
                break;
            default:
                size = EASY_SIZE;
                mines = EASY_MINES;
        }
    }

    private void initializeGame() {
        board = new int[size][size];
        revealed = new boolean[size][size];
        flagged = new boolean[size][size];
        mineLocations = new boolean[size][size];
        buttons = new JButton[size][size];
        flagsPlaced = 0;
        correctFlags = 0;
        gameOver = false;
        win = false;

        placeMines();
        calculateNumbers();
    }

    private void placeMines() {
        Random random = new Random();
        int minesPlaced = 0;

        while (minesPlaced < mines) {
            int x = random.nextInt(size);
            int y = random.nextInt(size);

            if (!mineLocations[x][y]) {
                mineLocations[x][y] = true;
                minesPlaced++;
            }
        }
    }

    private void calculateNumbers() {
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (!mineLocations[i][j]) {
                    board[i][j] = countAdjacentMines(i, j);
                } else {
                    board[i][j] = -1;
                }
            }
        }
    }

    private int countAdjacentMines(int x, int y) {
        int mineCount = 0;
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                int nx = x + i;
                int ny = y + j;

                if (nx >= 0 && ny >= 0 && nx < size && ny < size && mineLocations[nx][ny]) {
                    mineCount++;
                }
            }
        }
        return mineCount;
    }

    private void createGUI() {
        frame = new JFrame("Minesweeper");
        frame.setLayout(new BorderLayout());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(500, 500);

        JPanel gridPanel = new JPanel();
        gridPanel.setLayout(new GridLayout(size, size));
        buttons = new JButton[size][size];

        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(40, 40));
                button.setFont(new Font("Arial", Font.BOLD, 14));
                button.addMouseListener(new ButtonClickListener(i, j));
                buttons[i][j] = button;
                gridPanel.add(button);
            }
        }

        statusLabel = new JLabel("Flags placed: " + flagsPlaced + "/" + mines);
        frame.add(statusLabel, BorderLayout.NORTH);
        frame.add(gridPanel, BorderLayout.CENTER);

        frame.setVisible(true);
    }

    private class ButtonClickListener extends MouseAdapter {
        private final int x;
        private final int y;

        public ButtonClickListener(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public void mousePressed(MouseEvent e) {
            if (gameOver || revealed[x][y]) {
                return;
            }

            if (SwingUtilities.isRightMouseButton(e)) {
                toggleFlag(x, y);
            } else {
                revealCell(x, y);
            }
            checkGameStatus();
        }
    }

    private void toggleFlag(int x, int y) {
        if (flagged[x][y]) {
            flagged[x][y] = false;
            flagsPlaced--;
        } else if (flagsPlaced < mines) {
            flagged[x][y] = true;
            flagsPlaced++;
        }

        statusLabel.setText("Flags placed: " + flagsPlaced + "/" + mines);
        buttons[x][y].setText(flagged[x][y] ? "F" : "");
    }

    private void revealCell(int x, int y) {
        if (revealed[x][y] || flagged[x][y]) {
            return;
        }

        revealed[x][y] = true;
        buttons[x][y].setEnabled(false);

        if (mineLocations[x][y]) {
            buttons[x][y].setText("M");
            gameOver = true;
            revealMines();

            // 💥 Show Game Over Dialog and Ask to Play Again
            int option = JOptionPane.showConfirmDialog(frame,
                    "You hit a mine! Game Over.\nDo you want to play again?",
                    "Game Over",
                    JOptionPane.YES_NO_OPTION);

            if (option == JOptionPane.YES_OPTION) {
                resetGame();
            } else {
                frame.dispose();
            }

        } else {
            int adjacentMines = board[x][y];
            buttons[x][y].setText(adjacentMines > 0 ? String.valueOf(adjacentMines) : "");
            if (adjacentMines == 0) {
                revealAdjacentCells(x, y);
            }
        }
    }

    private void revealAdjacentCells(int x, int y) {
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                int nx = x + i;
                int ny = y + j;

                if (nx >= 0 && ny >= 0 && nx < size && ny < size && !revealed[nx][ny]) {
                    revealCell(nx, ny);
                }
            }
        }
    }

    private void revealMines() {
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (mineLocations[i][j]) {
                    buttons[i][j].setText("M");
                    buttons[i][j].setEnabled(false);
                }
            }
        }
    }

    private void checkGameStatus() {
        int revealedCount = 0;
        int flaggedCount = 0;

        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                if (revealed[i][j]) {
                    revealedCount++;
                }
                if (flagged[i][j] && mineLocations[i][j]) {
                    flaggedCount++;
                }
            }
        }

        if (revealedCount == (size * size - mines) || (flaggedCount == mines && flagsPlaced == mines)) {
            win = true;
            gameOver = true;

            // 🏆 Show Win Dialog and Ask to Play Again
            int option = JOptionPane.showConfirmDialog(frame,
                    "You Win!\nDo you want to play again?",
                    "Victory",
                    JOptionPane.YES_NO_OPTION);

            if (option == JOptionPane.YES_OPTION) {
                resetGame();
            } else {
                frame.dispose();
            }
        }
    }

    // 🔁 Reset and restart the game
    private void resetGame() {
        frame.dispose();
        new MinesweeperGUI();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MinesweeperGUI::new);
    }
}
