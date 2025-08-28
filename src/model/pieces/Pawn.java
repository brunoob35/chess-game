package model.pieces;

import model.board.Board;
import model.board.Position;
import java.util.ArrayList;
import java.util.List;

public class Pawn extends Piece{
    public Pawn(Board board, boolean isWhite) {
        super(board, isWhite);
    }

    @Override
    public List getPossibleMoves() {
        List<Position> moves = new ArrayList<>();
        int dir = isWhite ? -1 : 1;

        // frente 1
        Position front = new Position(position.getRow()+dir, position.getColumn());
        if (front.isValid() && board.isPositionEmpty(front)) {
            moves.add(front);
            // frente 2
            if (!hasMoved) {
                Position dbl = new Position(position.getRow()+2*dir, position.getColumn());
                if (dbl.isValid() && board.isPositionEmpty(dbl)) {
                    moves.add(dbl);
                }
            }
        }

        // capturas diagonais
        Position dl = new Position(position.getRow()+dir, position.getColumn()-1);
        Position dr = new Position(position.getRow()+dir, position.getColumn()+1);
        if (dl.isValid()) {
            model.pieces.Piece p = board.getPieceAt(dl);
            if (p != null && p.isWhite() != isWhite) moves.add(dl);
        }
        if (dr.isValid()) {
            model.pieces.Piece p = board.getPieceAt(dr);
            if (p != null && p.isWhite() != isWhite) moves.add(dr);
        }


        // Verificar capturas en passant
        if (lastPawnDoubleMove != null &&
                lastPawnDoubleMove.getRow() == position.getRow()) {
            if (Math.abs(lastPawnDoubleMove.getColumn() -
                    position.getColumn()) == 1) {
                Position enPassantPos = new Position(
                        position.getRow() + direction,
                        lastPawnDoubleMove.getColumn()
                );
                moves.add(enPassantPos);
            }
        }
        return moves;
    }

    @Override
    public String getSymbol() {
        return "P";
    }
}
