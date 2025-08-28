package controller;
import model.board.Board;
import model.board.Move;
import model.board.Position;
import model.pieces.*;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class Game {
    private Board board;
    private boolean isWhiteTurn;
    private boolean isGameOver;
    private Piece selectedPiece;
    private Position lastPawnDoubleMove;
    private List<Move> moveHistory;

    public Game() {
        moveHistory = new ArrayList<>();
        board = new Board();
        isWhiteTurn = true;
        isGameOver = false;
        setupPieces();

    }

    private void setupPieces() {
        // Colocar peças na posição inicial
        // Pretas
        board.placePiece(new Rook(board, false), new Position(0, 0));
        board.placePiece(new Knight(board, false), new Position(0, 1));
        board.placePiece(new Bishop(board, false), new Position(0, 2));
        board.placePiece(new Queen(board, false), new Position(0, 3));
        board.placePiece(new King(board, false), new Position(0, 4));
        board.placePiece(new Bishop(board, false), new Position(0, 5));
        board.placePiece(new Knight(board, false), new Position(0, 6));
        board.placePiece(new Rook(board, false), new Position(0, 7));
        for (int c = 0; c < 8; c++) board.placePiece(new Pawn(board, false), new Position(1, c));

        // Brancas
        board.placePiece(new Rook(board, true), new Position(7, 0));
        board.placePiece(new Knight(board, true), new Position(7, 1));
        board.placePiece(new Bishop(board, true), new Position(7, 2));
        board.placePiece(new Queen(board, true), new Position(7, 3));
        board.placePiece(new King(board, true), new Position(7, 4));
        board.placePiece(new Bishop(board, true), new Position(7, 5));
        board.placePiece(new Knight(board, true), new Position(7, 6));
        board.placePiece(new Rook(board, true), new Position(7, 7));
        for (int c = 0; c < 8; c++) board.placePiece(new Pawn(board, true), new Position(6, c));
    }

    public Board getBoard() {
        return board;
    }

    public boolean isWhiteTurn() {
        return isWhiteTurn;
    }

    public boolean isGameOver() {
        return isGameOver;
    }

    // Métodos para selecionar peça e fazer movimento PG 2 Class Game:
    public Piece getSelectedPiece() {
        return selectedPiece;
    }

    public void selectPiece(Position position) {
        Piece piece = board.getPieceAt(position);
        // Só pode selecionar peça da cor do jogador atual
        if (piece != null && piece.isWhite() == isWhiteTurn) {
            selectedPiece = piece;
        }
    }

    public boolean movePiece(Position destination) {
        if (selectedPiece == null || isGameOver) {
            return false;
        }
        // Verificar se o movimento é válido
        if (!selectedPiece.canMoveTo(destination)) {
            return false;
        }
        // Verificar se o movimento deixa o rei em xeque
        if (moveCausesCheck(selectedPiece, destination)) {
            return false;
        }
        // Capturar peça, se necessário
        Piece capturedPiece = board.getPieceAt(destination);
        // Guardar posição original para desfazer o movimento, se necessário
        Position originalPosition = selectedPiece.getPosition();
        // Fazer o movimento
        board.removePiece(originalPosition);
        board.placePiece(selectedPiece, destination);

        Move move = new Move(originalPosition, destination, selectedPiece, capturedPiece);

        // Verificar condições especiais (promoção de peão, etc.)
        checkSpecialConditions(selectedPiece, destination);
        moveHistory.add(move);

        //Roque do Rei
        // No méthodo movePiece() da classe Game
        if (selectedPiece instanceof King && Math.abs(destination.getColumn() - originalPosition.getColumn()) == 2) {
            // É um movimento de roque
            int rookColumn = destination.getColumn() >
                    originalPosition.getColumn() ? 7 : 0;
            int newRookColumn = destination.getColumn() >
                    originalPosition.getColumn() ?
                    destination.getColumn() - 1 :
                    destination.getColumn() + 1;
            Position rookPosition = new Position(
                    originalPosition.getRow(), rookColumn);
            Position newRookPosition = new Position(
                    originalPosition.getRow(), newRookColumn);
            Piece rook = board.getPieceAt(rookPosition);
            board.removePiece(rookPosition);
            board.placePiece(rook, newRookPosition);
        }

        // Captura Enpasant
        if (selectedPiece instanceof Pawn) {
            // Verificar movimento duplo
            if (Math.abs(destination.getRow() -
                    originalPosition.getRow()) == 2) {
                lastPawnDoubleMove = destination;
            } else {
                // Verificar captura en passant
                if (Math.abs(destination.getColumn() - originalPosition.getColumn()) == 1 && board.getPieceAt(destination) == null) {
                    // É uma captura en passant
                    Position capturedPawnPos = new Position(
                            originalPosition.getRow(),
                            destination.getColumn()
                    );
                    board.removePiece(capturedPawnPos);
                }
            }
        } else {
            lastPawnDoubleMove = null;
        }

        // Verificar se o oponente está em xeque ou xeque-mate
        checkGameStatus();
        // Passar o turno
        isWhiteTurn = !isWhiteTurn;
        selectedPiece = null;
        return true;


    }

    public boolean undoLastMove() {
        if (moveHistory.isEmpty()) {
            return false;
        }
        Move lastMove = moveHistory.remove(moveHistory.size() - 1);
        // Mover a peça de volta
        board.removePiece(lastMove.getTo());
        board.placePiece(lastMove.getPiece(), lastMove.getFrom());
        // Restaurar peça capturada, se houver
        if (lastMove.getCapturedPiece() != null) {
            board.placePiece(lastMove.getCapturedPiece(),
                    lastMove.getTo());
        }
        // todo: Lidar com casos especiais (roque, en passant, promoção)
        // ...
        // Restaurar o turno
        isWhiteTurn = !isWhiteTurn;
        return true;
    }

    private boolean moveCausesCheck(Piece piece, Position destination) {
        // Implementação para verificar se um movimento deixa o próprio rei em xeque
        return false;
    }

    private void checkGameStatus() {
        // Implementação para verificar xeque, xeque-mate e empate
        boolean whiteKingInCheck = isInCheck(true);
        boolean blackKingInCheck = isInCheck(false);
        if (whiteKingInCheck && isCheckmate(true)) {
            isGameOver = true;
            // Pretas vencem
        } else if (blackKingInCheck && isCheckmate(false)) {
            isGameOver = true;
            // Brancas vencem
        }

        // Verificar empate (stalemate, repetição, etc.)
    }

    private boolean isInCheck(boolean whiteKing) {
// Encontrar a posição do rei
        Position kingPosition = null;
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Position pos = new Position(row, col);
                Piece piece = board.getPieceAt(pos);
                if (piece instanceof King &&
                        piece.isWhite() == whiteKing) {
                    kingPosition = pos;
                    break;
                }
            }
            if (kingPosition != null) break;
        }

        // Verificar se alguma peça adversária pode capturar o rei
        return board.isUnderAttack(kingPosition, !whiteKing);
    }

    private boolean isCheckmate(boolean whiteKing) {
        if (!isInCheck(whiteKing)) {
            return false;
        }

        // Verificar se há algum movimento legal para sair do xeque
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Position pos = new Position(row, col);
                Piece piece = board.getPieceAt(pos);
                if (piece != null && piece.isWhite() == whiteKing) {
                    for (Position movePos : piece.getPossibleMoves()) {
                        // Testar se o movimento tira o rei do xeque
                        if (!moveCausesCheck(piece, movePos)) {
                            return false;
                        }
                    }
                }
            }
        }

        return true;
    };





    // No méthodo checkSpecialConditions() da classe Game
    private void checkSpecialConditions(Piece piece, Position destination) {
        // Verificar promoção de peão
        if (piece instanceof Pawn) {
            if ((piece.isWhite() && destination.getRow() == 0) ||
                    (!piece.isWhite() && destination.getRow() == 7)) {
                // Perguntar ao jogador para qual peça deseja promover
                String[] options = {"Rainha", "Torre", "Bispo", "Cavalo"};
                int choice = JOptionPane.showOptionDialog(null,
                        "Escolha uma peça para promoção:",
                        "Promoção de Peão",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.QUESTION_MESSAGE,
                        null, options, options[0]);
                // Criar a nova peça
                Piece newPiece;
                switch (choice) {
                    case 0:
                        newPiece = new Queen(board, piece.isWhite());
                        break;
                    case 1:
                        newPiece = new Rook(board, piece.isWhite());
                        break;
                    case 2:
                        newPiece = new Bishop(board, piece.isWhite());
                        break;
                    case 3:
                        newPiece = new Knight(board, piece.isWhite());
                        break;
                    default:
                        newPiece = new Queen(board, piece.isWhite());
                }
                // Substituir o peão pela nova peça
                board.removePiece(destination);
                board.placePiece(newPiece, destination);
            }
        }
        // Verificar outras condições especiais (en passant, etc.)


    }

}
