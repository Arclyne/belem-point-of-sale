package mx.uv.fei.belempointofsale.logic.sale;

import java.time.Clock;
import java.time.LocalDateTime;

import mx.uv.fei.belempointofsale.dataaccess.DataAccessException;
import mx.uv.fei.belempointofsale.dataaccess.sale.HouseUseDAO;
import mx.uv.fei.belempointofsale.dto.HouseUseDraft;
import mx.uv.fei.belempointofsale.dto.HouseUseLineDraft;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;


public final class HouseUseManager {

    private static final String REGISTER_FAILED_MESSAGE = "Could not save the products taken for the house";
    private static final String EMPTY_CART_MESSAGE = "Nothing was taken for the house";

    private final HouseUseDAO houseUseDAO;
    private final Clock clock;

    public HouseUseManager(HouseUseDAO houseUseDAO, Clock clock) {
        this.houseUseDAO = houseUseDAO;
        this.clock = clock;
    }

    public long register(Cart cart) throws OperationFailedException {
        if (cart.isEmpty()) {
            throw new IllegalArgumentException(EMPTY_CART_MESSAGE);
        }
        HouseUseDraft draft = new HouseUseDraft(LocalDateTime.now(clock), cart.lines().stream()
                .map(line -> new HouseUseLineDraft(line.product().id(), line.quantityMilli(), line.product().costCents()))
                .toList());
        try {
            houseUseDAO.insert(draft);
        } catch (DataAccessException e) {
            throw new OperationFailedException(REGISTER_FAILED_MESSAGE, e);
        }
        return cart.costCents();
    }
}
