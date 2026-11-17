package mx.uv.fei.belempointofsale.presentation.credit;

import static mx.uv.fei.belempointofsale.presentation.control.Styles.AVATAR;

import java.time.LocalDate;
import java.util.Locale;

import javafx.scene.control.Label;
import mx.uv.fei.belempointofsale.dto.CustomerDTO;
import mx.uv.fei.belempointofsale.presentation.control.Nodes;
import mx.uv.fei.belempointofsale.presentation.format.DateLabels;


public final class CustomerTexts {

    private static final String LAST_CREDIT_SALE = "Última compra fiada: %s";
    private static final String NO_CREDIT_SALES = "Sin compras fiadas";
    private static final String UNKNOWN_INITIAL = "?";

    private CustomerTexts() {
    }

    public static String lastCreditSale(CustomerDTO customer, LocalDate today) {
        return customer.lastCreditSaleAt()
                .map(moment -> DateLabels.recent(moment, today).toLowerCase(Locale.ROOT))
                .map(when -> String.format(LAST_CREDIT_SALE, when))
                .orElse(NO_CREDIT_SALES);
    }

    public static Label avatar(String customerName, String... styleClasses) {
        String trimmedName = customerName.trim();
        String initial = trimmedName.isEmpty()
                ? UNKNOWN_INITIAL
                : trimmedName.substring(0, trimmedName.offsetByCodePoints(0, 1)).toUpperCase(Locale.ROOT);
        Label avatar = Nodes.label(initial, AVATAR);
        avatar.getStyleClass().addAll(styleClasses);
        return avatar;
    }
}
