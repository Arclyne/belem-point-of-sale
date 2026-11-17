package mx.uv.fei.belempointofsale.logic.sale;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.sale.OpenSaleDAO;
import mx.uv.fei.belempointofsale.dataaccess.sale.SaleDAO;
import mx.uv.fei.belempointofsale.dto.OpenSaleLineDTO;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.dto.SaleDTO;
import mx.uv.fei.belempointofsale.dto.SaleDraft;
import mx.uv.fei.belempointofsale.dto.SaleLineDraft;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.logic.product.ProductSearch;


public final class SaleManager {

    private static final String CHARGE_FAILED_MESSAGE = "Could not save the sale";
    private static final String OPEN_SALE_SAVE_FAILED_MESSAGE = "Could not save the sale in progress";
    private static final String OPEN_SALE_LOAD_FAILED_MESSAGE = "Could not recover the sale in progress";
    private static final String FIND_FAILED_MESSAGE = "Could not read the sale ";
    private static final String EMPTY_CART_MESSAGE = "An empty sale cannot be charged";
    private static final String UNDERPAID_MESSAGE = "A cash sale cannot be charged for less than its total";

    private final SaleDAO saleDAO;
    private final OpenSaleDAO openSaleDAO;
    private final Clock clock;

    public SaleManager(SaleDAO saleDAO, OpenSaleDAO openSaleDAO, Clock clock) {
        this.saleDAO = saleDAO;
        this.openSaleDAO = openSaleDAO;
        this.clock = clock;
    }

    public SaleReceipt charge(Cart cart, Payment payment) throws OperationFailedException {
        long totalCents = cart.totalCents();
        rejectUnchargeable(cart, payment);
        long creditCents = payment.isOnCredit() ? Math.max(0, totalCents - payment.cashReceivedCents()) : 0;
        long changeCents = Math.max(0, payment.cashReceivedCents() - totalCents);
        SaleDraft draft = new SaleDraft(
                LocalDateTime.now(clock),
                totalCents,
                payment.cashReceivedCents(),
                changeCents,
                creditCents,
                payment.creditCustomerName(),
                cart.lines().stream().map(this::toLineDraft).toList());
        SaleReceipt receipt;
        try {
            long saleId = saleDAO.insert(draft);
            receipt = new SaleReceipt(
                    saleId,
                    totalCents,
                    payment.cashReceivedCents(),
                    changeCents,
                    creditCents,
                    payment.creditCustomerName());
        } catch (DataAccessException e) {
            throw new OperationFailedException(CHARGE_FAILED_MESSAGE, e);
        }
        return receipt;
    }

    public void saveOpenSale(Cart cart) throws OperationFailedException {
        List<OpenSaleLineDTO> openLines = cart.lines().stream()
                .map(line -> new OpenSaleLineDTO(line.product().id(), line.quantityMilli(), line.fixedTotalCents()))
                .toList();
        try {
            openSaleDAO.replaceLines(openLines);
        } catch (DataAccessException e) {
            throw new OperationFailedException(OPEN_SALE_SAVE_FAILED_MESSAGE, e);
        }
    }

    public Cart recoverOpenSale(List<ProductDTO> products) throws OperationFailedException {
        Cart cart = new Cart();
        try {
            for (OpenSaleLineDTO openLine : openSaleDAO.findLines()) {
                ProductSearch.findById(products, openLine.productId())
                        .filter(ProductDTO::isActive)
                        .map(product -> new CartLine(product, openLine.quantityMilli(), openLine.fixedTotalCents()))
                        .ifPresent(cart::add);
            }
        } catch (DataAccessException e) {
            throw new OperationFailedException(OPEN_SALE_LOAD_FAILED_MESSAGE, e);
        }
        return cart;
    }

    public Optional<SaleDTO> findSale(long saleId) throws OperationFailedException {
        Optional<SaleDTO> sale;
        try {
            sale = saleDAO.findById(saleId);
        } catch (DataAccessException e) {
            throw new OperationFailedException(FIND_FAILED_MESSAGE + saleId, e);
        }
        return sale;
    }

    private void rejectUnchargeable(Cart cart, Payment payment) {
        if (cart.isEmpty()) {
            throw new IllegalArgumentException(EMPTY_CART_MESSAGE);
        }
        if (!payment.isOnCredit() && payment.cashReceivedCents() < cart.totalCents()) {
            throw new IllegalArgumentException(UNDERPAID_MESSAGE);
        }
    }

    private SaleLineDraft toLineDraft(CartLine line) {
        return new SaleLineDraft(
                line.product().id(),
                line.quantityMilli(),
                line.product().salePriceCents(),
                line.product().costCents(),
                line.totalCents());
    }
}
