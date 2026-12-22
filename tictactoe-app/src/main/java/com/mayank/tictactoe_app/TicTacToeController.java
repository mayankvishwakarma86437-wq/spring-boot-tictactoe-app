package com.mayank.tictactoe_app;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/game")
public class TicTacToeController {

    // Stores a separate game board for every unique gameId!
    private final Map<String, GameSession> games = new ConcurrentHashMap<>();
    private final Random random = new Random();

    private static class GameSession {
        char[][] board = new char[3][3];
        char currentPlayer = 'X';
        String status = "Your turn (X)";
        boolean gameOver = false;
        String mode = "EASY";

        GameSession(String mode) {
            reset(mode);
        }

        void reset(String mode) {
            this.mode = mode.toUpperCase();
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    board[r][c] = '-';
                }
            }
            currentPlayer = 'X';
            status = this.mode.equals("2P") ? "Player X's turn" : "Your turn (X)";
            gameOver = false;
        }
    }

    private GameSession getOrCreateGame(String gameId) {
        return games.computeIfAbsent(gameId, id -> new GameSession("EASY"));
    }

    @GetMapping("/state")
    public Map<String, Object> getState(@RequestParam String gameId) {
        GameSession game = getOrCreateGame(gameId);
        return toResponse(game);
    }

    @PostMapping("/move")
    public Map<String, Object> makeMove(
            @RequestParam String gameId,
            @RequestParam int row,
            @RequestParam int col) {
        GameSession game = getOrCreateGame(gameId);

        if (game.gameOver || row < 0 || row > 2 || col < 0 || col > 2 || game.board[row][col] != '-') {
            return toResponse(game);
        }

        game.board[row][col] = game.currentPlayer;
        if (updateGameStatus(game)) {
            return toResponse(game);
        }

        if (!game.mode.equals("2P") && !game.gameOver && game.currentPlayer == 'O') {
            int[] aiMove = chooseComputerMove(game);
            if (aiMove[0] != -1) {
                game.board[aiMove[0]][aiMove[1]] = 'O';
                updateGameStatus(game);
            }
        }

        return toResponse(game);
    }

    @PostMapping("/reset")
    public Map<String, Object> resetBoard(
            @RequestParam String gameId,
            @RequestParam(defaultValue = "EASY") String mode) {
        GameSession game = getOrCreateGame(gameId);
        game.reset(mode);
        return toResponse(game);
    }

    private Map<String, Object> toResponse(GameSession game) {
        return Map.of(
            "board", game.board,
            "currentPlayer", game.currentPlayer,
            "status", game.status,
            "gameOver", game.gameOver,
            "mode", game.mode
        );
    }

    private int[] chooseComputerMove(GameSession game) {
        if (game.mode.equals("EASY")) {
            return getRandomMove(game.board);
        } else if (game.mode.equals("INTERMEDIATE")) {
            int[] winMove = findImmediateWinOrBlock(game.board, 'O');
            if (winMove != null) return winMove;
            int[] blockMove = findImmediateWinOrBlock(game.board, 'X');
            if (blockMove != null) return blockMove;
            return (random.nextInt(100) < 40) ? findBestMove(game.board) : getRandomMove(game.board);
        } else {
            return findBestMove(game.board);
        }
    }

    private int[] findImmediateWinOrBlock(char[][] board, char player) {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (board[r][c] == '-') {
                    board[r][c] = player;
                    boolean wins = checkWin(board, player);
                    board[r][c] = '-';
                    if (wins) return new int[]{r, c};
                }
            }
        }
        return null;
    }

    private int[] getRandomMove(char[][] board) {
        List<int[]> emptyCells = new ArrayList<>();
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (board[r][c] == '-') emptyCells.add(new int[]{r, c});
            }
        }
        if (emptyCells.isEmpty()) return new int[]{-1, -1};
        return emptyCells.get(random.nextInt(emptyCells.size()));
    }

    private boolean updateGameStatus(GameSession game) {
        if (checkWin(game.board, game.currentPlayer)) {
            if (!game.mode.equals("2P")) {
                game.status = (game.currentPlayer == 'X') ? "You win!" : "Computer wins!";
            } else {
                game.status = "Player " + game.currentPlayer + " wins!";
            }
            game.gameOver = true;
            return true;
        }
        if (isBoardFull(game.board)) {
            game.status = "It's a draw!";
            game.gameOver = true;
            return true;
        }
        game.currentPlayer = (game.currentPlayer == 'X') ? 'O' : 'X';
        if (!game.mode.equals("2P")) {
            game.status = (game.currentPlayer == 'X') ? "Your turn (X)" : "Computer's turn...";
        } else {
            game.status = "Player " + game.currentPlayer + "'s turn";
        }
        return false;
    }

    private int[] findBestMove(char[][] board) {
        int bestScore = Integer.MIN_VALUE;
        int[] move = {-1, -1};
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (board[r][c] == '-') {
                    board[r][c] = 'O';
                    int score = minimax(board, 0, false);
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

    private int minimax(char[][] board, int depth, boolean isMaximizing) {
        if (checkWin(board, 'O')) return 10 - depth;
        if (checkWin(board, 'X')) return depth - 10;
        if (isBoardFull(board)) return 0;

        if (isMaximizing) {
            int best = Integer.MIN_VALUE;
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    if (board[r][c] == '-') {
                        board[r][c] = 'O';
                        best = Math.max(best, minimax(board, depth + 1, false));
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
                        best = Math.min(best, minimax(board, depth + 1, true));
                        board[r][c] = '-';
                    }
                }
            }
            return best;
        }
    }

    private boolean checkWin(char[][] board, char p) {
        for (int i = 0; i < 3; i++) {
            if ((board[i][0] == p && board[i][1] == p && board[i][2] == p) ||
                (board[0][i] == p && board[1][i] == p && board[2][i] == p)) {
                return true;
            }
        }
        return (board[0][0] == p && board[1][1] == p && board[2][2] == p) ||
               (board[0][2] == p && board[1][1] == p && board[2][0] == p);
    }

    private boolean isBoardFull(char[][] board) {
        for (char[] row : board) {
            for (char cell : row) {
                if (cell == '-') return false;
            }
        }
        return true;
    }
}
