package com.mayank.tictactoe_app;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/game")
public class TicTacToeController {

    private char[][] board = new char[3][3];
    private char currentPlayer = 'X';
    private String status = "Your turn (X)";
    private boolean gameOver = false;
    private String mode = "EASY"; // Modes: EASY, INTERMEDIATE, HARD, 2P
    private final Random random = new Random();

    public TicTacToeController() {
        resetBoard("EASY");
    }

    @GetMapping("/state")
    public Map<String, Object> getState() {
        return Map.of(
            "board", board,
            "currentPlayer", currentPlayer,
            "status", status,
            "gameOver", gameOver,
            "mode", mode
        );
    }

    @PostMapping("/move")
    public Map<String, Object> makeMove(@RequestParam int row, @RequestParam int col) {
        if (gameOver || row < 0 || row > 2 || col < 0 || col > 2 || board[row][col] != '-') {
            return getState();
        }

        // Human move
        board[row][col] = currentPlayer;
        if (updateGameStatus()) {
            return getState();
        }

        // Computer move (plays as 'O')
        if (!mode.equals("2P") && !gameOver && currentPlayer == 'O') {
            int[] aiMove = chooseComputerMove();
            if (aiMove[0] != -1) {
                board[aiMove[0]][aiMove[1]] = 'O';
                updateGameStatus();
            }
        }

        return getState();
    }

    @PostMapping("/reset")
    public Map<String, Object> resetBoard(@RequestParam(defaultValue = "EASY") String mode) {
        this.mode = mode.toUpperCase();
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                board[r][c] = '-';
            }
        }
        currentPlayer = 'X';
        status = this.mode.equals("2P") ? "Player X's turn" : "Your turn (X)";
        gameOver = false;
        return getState();
    }

    private int[] chooseComputerMove() {
        if (mode.equals("EASY")) {
            return getRandomMove();
        } else if (mode.equals("INTERMEDIATE")) {
            // 1. Always take an immediate winning move if available
            int[] winMove = findImmediateWinOrBlock('O');
            if (winMove != null) return winMove;

            // 2. Always block the player from winning on their next turn
            int[] blockMove = findImmediateWinOrBlock('X');
            if (blockMove != null) return blockMove;

            // 3. Otherwise, 40% smart Minimax, 60% random positional move (beatable if you set up a fork!)
            return (random.nextInt(100) < 40) ? findBestMove() : getRandomMove();
        } else {
            // HARD: 100% optimal Minimax
            return findBestMove();
        }
    }

    private int[] findImmediateWinOrBlock(char player) {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (board[r][c] == '-') {
                    board[r][c] = player;
                    boolean wins = checkWin(player);
                    board[r][c] = '-';
                    if (wins) return new int[]{r, c};
                }
            }
        }
        return null;
    }


    private int[] getRandomMove() {
        List<int[]> emptyCells = new ArrayList<>();
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (board[r][c] == '-') {
                    emptyCells.add(new int[]{r, c});
                }
            }
        }
        if (emptyCells.isEmpty()) return new int[]{-1, -1};
        return emptyCells.get(random.nextInt(emptyCells.size()));
    }

    private boolean updateGameStatus() {
        if (checkWin(currentPlayer)) {
            if (!mode.equals("2P")) {
                status = (currentPlayer == 'X') ? "You win!" : "Computer wins!";
            } else {
                status = "Player " + currentPlayer + " wins!";
            }
            gameOver = true;
            return true;
        }
        if (isBoardFull()) {
            status = "It's a draw!";
            gameOver = true;
            return true;
        }
        currentPlayer = (currentPlayer == 'X') ? 'O' : 'X';
        if (!mode.equals("2P")) {
            status = (currentPlayer == 'X') ? "Your turn (X)" : "Computer's turn...";
        } else {
            status = "Player " + currentPlayer + "'s turn";
        }
        return false;
    }

    private int[] findBestMove() {
        int bestScore = Integer.MIN_VALUE;
        int[] move = {-1, -1};
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (board[r][c] == '-') {
                    board[r][c] = 'O';
                    int score = minimax(0, false);
                    board[r][c] = '-';
                    if (score > bestScore) {
                        bestScore = score;
                        move[0] = r;
                        move[1] = c;
                    }
                }
            }
        }
        return move;
    }

    private int minimax(int depth, boolean isMaximizing) {
        if (checkWin('O')) return 10 - depth;
        if (checkWin('X')) return depth - 10;
        if (isBoardFull()) return 0;

        if (isMaximizing) {
            int best = Integer.MIN_VALUE;
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    if (board[r][c] == '-') {
                        board[r][c] = 'O';
                        best = Math.max(best, minimax(depth + 1, false));
                        board[r][c] = '-';
                    }
                }
            }
            return best;
        } else {
            int best = Integer.MAX_VALUE;
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    if (board[r][c] == '-') {
                        board[r][c] = 'X';
                        best = Math.min(best, minimax(depth + 1, true));
                        board[r][c] = '-';
                    }
                }
            }
            return best;
        }
    }

    private boolean checkWin(char p) {
        for (int i = 0; i < 3; i++) {
            if ((board[i][0] == p && board[i][1] == p && board[i][2] == p) ||
                (board[0][i] == p && board[1][i] == p && board[2][i] == p)) {
                return true;
            }
        }
        return (board[0][0] == p && board[1][1] == p && board[2][2] == p) ||
               (board[0][2] == p && board[1][1] == p && board[2][0] == p);
    }

    private boolean isBoardFull() {
        for (char[] row : board) {
            for (char cell : row) {
                if (cell == '-') return false;
            }
        }
        return true;
    }
}
