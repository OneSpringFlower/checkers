package com.yarovyi.checkers.engine;

import com.yarovyi.checkers.dto.GameResponse;
import com.yarovyi.checkers.dto.MoveRequest;

public class GameEngine {
    int[][] board = {{0, 2, 0, 2, 0, 2, 0, 2},
                    {2, 0, 2, 0, 2, 0, 2, 0},
                    {0, 2, 0, 2, 0, 2, 0, 2},
                    {0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0},
                    {1, 0, 1, 0, 1, 0, 1, 0},
                    {0, 1, 0, 1, 0, 1, 0, 1},
                    {1, 0, 1, 0, 1, 0, 1, 0},};
    /*int[][] board = {{0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 2, 0, 0},
                    {0, 0, 0, 0, 0, 0, 1, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0},
                    {0, 0, 0, 0, 0, 0, 0, 0},}; */                

    int move = 1;


    private Winner checkWinner(){
        boolean whiteExists = false;
        boolean blackExists = false;

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                int piece = board[row][col];

                if (piece == 2 || piece == 4){
                    blackExists = true;
                } else if (piece == 1 || piece == 3){
                    whiteExists = true;
                }

                if (whiteExists && blackExists){
                    return Winner.none;
                }
            }
        }


        if (whiteExists) return Winner.white;
        if (blackExists) return Winner.black;

        return Winner.none;
    }

    private boolean belongsToPlayer(int piece, int player) {
        if (player == 1) {
            return piece == 1 || piece == 3;
        }

        if (player == 2) {
            return piece == 2 || piece == 4;
        }

        return false;
    }
    
    private boolean possibleCapture(int player) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                if (belongsToPlayer(board[row][col], player) && pieceHasCapture(row, col)) {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean pieceHasCapture(int row, int col) {
        int piece = board[row][col];

        if (piece == 0) {
            return false;
        }

        if (piece == 1) {
            return canCapture(row, col, -1, -1)
                || canCapture(row, col, -1, 1);
        }

        if (piece == 2) {
            return canCapture(row, col, 1, -1)
                || canCapture(row, col, 1, 1);
        }

        // White king
        if (piece == 3) {
            return canCapture(row, col, -1, -1)
                || canCapture(row, col, -1, 1)
                || canCapture(row, col, 1, -1)
                || canCapture(row, col, 1, 1);
        }

        // Black king
        return canCapture(row, col, -1, -1)
            || canCapture(row, col, -1, 1)
            || canCapture(row, col, 1, -1)
            || canCapture(row, col, 1, 1);
    }

    private boolean canCapture(int row, int col, int rowDir, int colDir) {
        int enemyRow = row + rowDir;
        int enemyCol = col + colDir;

        int landingRow = row + 2 * rowDir;
        int landingCol = col + 2 * colDir;

        if (enemyRow < 0 || enemyRow > 7 ||
            enemyCol < 0 || enemyCol > 7 ||
            landingRow < 0 || landingRow > 7 ||
            landingCol < 0 || landingCol > 7) {
            return false;
        }

        int piece = board[row][col];
        int enemy = board[enemyRow][enemyCol];

        // Landing square must be empty
        if (board[landingRow][landingCol] != 0) {
            return false;
        }

        // White piece
        if (piece == 1 || piece == 3) {
            return enemy == 2 || enemy == 4;
        }

        // Black piece
        return enemy == 1 || enemy == 3;
    }

    public GameResponse move(MoveRequest request) {
        int fromRow = request.fromRow;
        int fromCol = request.fromCol;
        int toRow = request.toRow;
        int toCol = request.toCol;

        // If sent by black, the coordinates are "flipped"
        if (2 == request.playerSide) {
            fromRow = 7 - fromRow;
            fromCol = 7 - fromCol;
            toRow = 7 - toRow;
            toCol = 7 - toCol;
        }

        if (!isInsideBoard(fromRow, fromCol) || !isInsideBoard(toRow, toCol)) {
            return new GameResponse(false, "Out of bounds", board, null);
        }

        int piece = board[fromRow][fromCol];

        if (piece % 2 != move % 2) {
            return new GameResponse(false, "Not your piece / Not your move", board, null);
        }

        if (board[toRow][toCol] != 0) {
            return new GameResponse(false, "Destination is occupied", board, null);
        }

        int rowDiff = toRow - fromRow;
        int colDiff = toCol - fromCol;

        int currentPlayer = move;  // 1 = white, 2 = black
        int opponent = currentPlayer == 1 ? 2 : 1;

        boolean isWhite = currentPlayer == 1;
        boolean isKing = piece == 3 || piece == 4;

        int forwardDirection = isWhite ? -1 : 1;

        boolean isSimpleMove = Math.abs(rowDiff) == 1 && Math.abs(colDiff) == 1;
        boolean isCapture = Math.abs(rowDiff) == 2 && Math.abs(colDiff) == 2;

        boolean validDirection =
                (rowDiff * forwardDirection) > 0 ||
                (isKing && (rowDiff * forwardDirection) < 0);

        if (isSimpleMove && validDirection && !possibleCapture(currentPlayer)) {
            makeMove(fromRow, fromCol, toRow, toCol);
            move = opponent;
            return new GameResponse(true, "Move accepted", board, checkWinner());
        }

        if (isCapture && validDirection) {
            int midRow = (fromRow + toRow) / 2;
            int midCol = (fromCol + toCol) / 2;

            if (belongsToPlayer(board[midRow][midCol], opponent)) {
                board[midRow][midCol] = 0;
                makeMove(fromRow, fromCol, toRow, toCol);
                if (!pieceHasCapture(toRow, toCol)) move = opponent; 

                return new GameResponse(true, "Capture accepted", board, checkWinner());
            }
        }

        return new GameResponse(false, "Illegal move", board, null);
    }

    private boolean isInsideBoard(int row, int col) {
        return row >= 0 && row < 8 && col >= 0 && col < 8;
    }

    public int[][] getBoard(){
        return board;
    }
    
    private void makeMove(int fromRow, int fromCol, int toRow, int toCol) {
        int movePiece = board[fromRow][fromCol];

        if (toRow == 0 && movePiece == 1) board[toRow][toCol] = 3;
        else if (toRow == 7 && movePiece == 2) board[toRow][toCol] = 4;
        else board[toRow][toCol] = movePiece;
        
        board[fromRow][fromCol] = 0;
    }
}