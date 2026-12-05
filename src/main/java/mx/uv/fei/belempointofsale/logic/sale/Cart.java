package mx.uv.fei.belempointofsale.logic.sale;

import java.util.ArrayList;
import java.util.List;

import mx.uv.fei.belempointofsale.dto.ProductDTO;


public final class Cart {

    private static final int NOT_FOUND = -1;
    private static final long MIN_PIECES = 1;

    private final List<CartLine> lines = new ArrayList<>();

    public List<CartLine> lines() {
        return List.copyOf(lines);
    }

    public boolean isEmpty() {
        return lines.isEmpty();
    }

    public int size() {
        return lines.size();
    }

    public long totalCents() {
        return lines.stream().mapToLong(CartLine::totalCents).sum();
    }

    public long costCents() {
        return lines.stream().mapToLong(CartLine::costCents).sum();
    }

    public long quantityOf(long productId) {
        return lines.stream()
                .filter(line -> line.product().id() == productId)
                .mapToLong(CartLine::quantityMilli)
                .sum();
    }

    public int addPieces(ProductDTO product, long pieces) {
        int lineIndex = indexOf(product.id());
        if (lineIndex == NOT_FOUND) {
            lines.add(CartLine.ofPieces(product, pieces));
            lineIndex = lines.size() - 1;
        } else {
            lines.set(lineIndex, CartLine.ofPieces(product, lines.get(lineIndex).pieces() + pieces));
        }
        return lineIndex;
    }

    public int add(CartLine line) {
        lines.add(line);
        return lines.size() - 1;
    }

    public void replace(int lineIndex, CartLine line) {
        lines.set(lineIndex, line);
    }

    public void changePieces(int lineIndex, long piecesDelta) {
        CartLine line = lines.get(lineIndex);
        lines.set(lineIndex, CartLine.ofPieces(line.product(), Math.max(MIN_PIECES, line.pieces() + piecesDelta)));
    }

    public void insert(int lineIndex, CartLine line) {
        lines.add(Math.min(lineIndex, lines.size()), line);
    }

    public void setPieces(int lineIndex, long pieces) {
        lines.set(lineIndex, CartLine.ofPieces(lines.get(lineIndex).product(), Math.max(MIN_PIECES, pieces)));
    }

    public void remove(int lineIndex) {
        lines.remove(lineIndex);
    }

    public void clear() {
        lines.clear();
    }

    private int indexOf(long productId) {
        int lineIndex = NOT_FOUND;
        for (int index = 0; index < lines.size(); index++) {
            if (lines.get(index).product().id() == productId) {
                lineIndex = index;
            }
        }
        return lineIndex;
    }
}
