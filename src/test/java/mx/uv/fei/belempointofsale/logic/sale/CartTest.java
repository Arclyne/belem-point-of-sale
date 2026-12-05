package mx.uv.fei.belempointofsale.logic.sale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.dto.SaleUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


class CartTest {

    private static final ProductDTO COLA = new ProductDTO(
            1, "Coca-Cola 600 ml", "", SaleUnit.PIECE, 1800, 1350, 10_000, 0, "", "", "", true);
    private static final ProductDTO CHEESE = new ProductDTO(
            2, "Queso Oaxaca", "", SaleUnit.KILOGRAM, 16_000, 12_500, 3_000, 0, "", "", "", true);

    private Cart cart;

    @BeforeEach
    void createCart() {
        cart = new Cart();
    }

    @Test
    void addPieces_SameProductTwice_MergesIntoOneLine() {
        cart.addPieces(COLA, 1);

        int lineIndex = cart.addPieces(COLA, 6);

        assertEquals(0, lineIndex);
        assertEquals(1, cart.size());
        assertEquals(7, cart.lines().getFirst().pieces());
    }

    @Test
    void totalCents_PiecesAndCheeseBoughtByMoney_AddsPriceAndFixedAmount() {
        cart.addPieces(COLA, 2);
        cart.add(CartLine.ofMoney(CHEESE, 1000));

        long totalCents = cart.totalCents();

        assertEquals(4600, totalCents);
    }

    @Test
    void changePieces_BelowOnePiece_KeepsOnePiece() {
        cart.addPieces(COLA, 1);

        cart.changePieces(0, -1);

        assertEquals(1, cart.lines().getFirst().pieces());
    }

    @Test
    void quantityOf_ProductInTwoWeighedLines_AddsBothWeights() {
        cart.add(CartLine.ofWeight(CHEESE, 250));
        cart.add(CartLine.ofWeight(CHEESE, 500));

        long quantityMilli = cart.quantityOf(CHEESE.id());

        assertEquals(750, quantityMilli);
    }

    @Test
    void remove_OnlyLine_LeavesCartEmpty() {
        cart.addPieces(COLA, 1);

        cart.remove(0);

        assertTrue(cart.isEmpty());
    }

    @Test
    void ofMoney_TenPesosOfCheese_KeepsTheMoneyAndTheGramsItBuys() {
        CartLine line = CartLine.ofMoney(CHEESE, 1000);

        assertEquals(63, line.quantityMilli());
        assertEquals(1000, line.totalCents());
    }

    @Test
    void costCents_QuarterKiloOfCheese_UsesTheProductCost() {
        cart.add(CartLine.ofWeight(CHEESE, 250));

        assertEquals(3125, cart.costCents());
    }

    @Test
    void insert_RemovedLineAtItsOldPlace_PutsItBackBeforeLaterLines() {
        cart.addPieces(COLA, 1);
        cart.add(CartLine.ofWeight(CHEESE, 250));
        CartLine removedLine = cart.lines().getFirst();
        cart.remove(0);

        cart.insert(0, removedLine);

        assertEquals(COLA.id(), cart.lines().getFirst().product().id());
        assertEquals(2, cart.size());
    }

    @Test
    void insert_IndexPastTheEnd_AddsTheLineLast() {
        cart.addPieces(COLA, 1);

        cart.insert(5, CartLine.ofWeight(CHEESE, 250));

        assertEquals(CHEESE.id(), cart.lines().getLast().product().id());
    }

    @Test
    void setPieces_SixPieces_ReplacesTheQuantity() {
        cart.addPieces(COLA, 2);

        cart.setPieces(0, 6);

        assertEquals(6, cart.lines().getFirst().pieces());
    }

    @Test
    void setPieces_ZeroPieces_KeepsOnePiece() {
        cart.addPieces(COLA, 2);

        cart.setPieces(0, 0);

        assertEquals(1, cart.lines().getFirst().pieces());
    }
}
