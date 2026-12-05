package mx.uv.fei.belempointofsale.presentation.credit;

import static mx.uv.fei.belempointofsale.presentation.control.Styles.ACCENT_DARK;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ACCENT_ICON;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.AVATAR_LARGE;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.BOLD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.DETAIL_HEAD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.DETAIL_NAMES;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.INK;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.INK2;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.KEYCAP;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.LINK;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.LIST_ROW;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MEDIUM;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MONO;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MOVEMENT;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MOVEMENTS_HEAD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MOVEMENT_ACTION;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MOVEMENT_AMOUNT;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MOVEMENT_ROW;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MOVEMENT_SCROLL;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MOVEMENT_TILE;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MOVEMENT_TILE_OK;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MOVEMENT_TILE_WARNING;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.NOWRAP;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.PANEL_EMPTY;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.PRIMARY;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ROW_DEBT;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ROW_MAIN;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ROW_MARKER;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ROW_NUMBER;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.SEMIBOLD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.SMALL;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.STAT_ROW;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.STAT_VALUE_HUGE;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.STRIP_SUMMARY;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T12;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T13;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T14;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T15;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T16;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T17;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T18;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T20;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T21;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T24;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.TALL;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import mx.uv.fei.belempointofsale.dto.CustomerDTO;
import mx.uv.fei.belempointofsale.dto.CustomerMovementDTO;
import mx.uv.fei.belempointofsale.dto.CustomerMovementKind;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.logic.customer.CustomerManager;
import mx.uv.fei.belempointofsale.logic.shortcut.ShortcutAction;
import mx.uv.fei.belempointofsale.presentation.Managers;
import mx.uv.fei.belempointofsale.presentation.SectionController;
import mx.uv.fei.belempointofsale.presentation.Workspace;
import mx.uv.fei.belempointofsale.presentation.control.ActionButton;
import mx.uv.fei.belempointofsale.presentation.control.BannerKind;
import mx.uv.fei.belempointofsale.presentation.control.BannerView;
import mx.uv.fei.belempointofsale.presentation.control.ChoiceBar;
import mx.uv.fei.belempointofsale.presentation.control.Keycaps;
import mx.uv.fei.belempointofsale.presentation.control.ListViews;
import mx.uv.fei.belempointofsale.presentation.control.Nodes;
import mx.uv.fei.belempointofsale.presentation.control.RowState;
import mx.uv.fei.belempointofsale.presentation.control.StatTile;
import mx.uv.fei.belempointofsale.presentation.format.DateLabels;
import mx.uv.fei.belempointofsale.presentation.format.Formats;
import mx.uv.fei.belempointofsale.presentation.icon.Icon;
import mx.uv.fei.belempointofsale.presentation.icon.IconView;
import mx.uv.fei.belempointofsale.presentation.reports.SaleDetailDialogController;
import mx.uv.fei.belempointofsale.presentation.reports.SaleDetailRequest;


public final class CreditSectionController implements SectionController {

    private static final List<String> FILTER_TITLES = List.of("Deben", "Todos");
    private static final int DEBTORS_FILTER = 0;
    private static final int EVERYONE_FILTER = 1;
    private static final long NO_CUSTOMER = 0;
    private static final int FIRST_ROW = 0;
    private static final int NEXT = 1;
    private static final int PREVIOUS = -1;
    private static final double MARKER_SIZE = 22;
    private static final double EMPTY_ICON_SIZE = 44;
    private static final double MOVEMENT_ICON_SIZE = 18;
    private static final double PAY_ICON_SIZE = 24;
    private static final String NOTHING = "";
    private static final String LIST_TITLE = "Cliente · %s";
    private static final String CUSTOMER_SINGULAR = "cliente";
    private static final String CUSTOMER_PLURAL = "clientes";
    private static final String TOTAL_DEBT = "Entre todos deben %s";
    private static final String NO_DEBT = "No debe";
    private static final String NOBODY_NAMED = "Nadie se llama «%s»";
    private static final String NOBODY_NAMED_TEXT = "Revisa el nombre o dalo de alta con %s";
    private static final String NOBODY_OWES = "Nadie debe nada";
    private static final String NO_CUSTOMERS = "Todavía no hay clientes";
    private static final String NO_CUSTOMERS_TEXT = "Se dan de alta solos al fiar desde Cobrar, o con %s";
    private static final String NO_SELECTION = "Elige un cliente para ver su cuenta.";
    private static final String RENAME = "Renombrar";
    private static final String OWES = "Debe";
    private static final String NO_LIMIT = "sin límite de crédito";
    private static final String OWES_NOTHING = "no debe nada";
    private static final String PAY = "Abonar";
    private static final String PURCHASES = "Compras";
    private static final String MOVEMENTS = "Movimientos";
    private static final String LAST_PURCHASE = "última compra";
    private static final String NO_MOVEMENTS = "Todavía no tiene movimientos.";
    private static final String CREDIT_SALE = "Compra fiada";
    private static final String PAYMENT = "Abono";
    private static final String RETURN = "Devolución";
    private static final String SALE_TOTAL = " · total %s";
    private static final String SALE_PAID = ", pagó %s";
    private static final String PLUS = "+";
    private static final String MINUS = "−";
    private static final String BALANCE_AFTER = "quedó en %s";
    private static final String SEE_ITEMS = "Ver qué se llevó";
    private static final String STRIP_OWES = "%s debe";
    private static final String PAID_NOTE = "%s abonó %s";
    private static final String NO_DEBT_NOTE = "%s no debe nada";
    private static final String NO_DEBT_TEXT = "No hay nada que abonar.";
    private static final String PAID_STILL_OWES = "Ahora debe %s. El dinero entra a la caja.";
    private static final String PAID_ALL = "Ya no debe nada. El dinero entra a la caja.";
    private static final String RENAMED_NOTE = "«%s» ahora se llama «%s»";
    private static final String RENAMED_TEXT = "Su cuenta no cambia.";
    private static final String CREATED_NOTE = "Se dio de alta a «%s»";
    private static final String CREATED_TEXT = "Ya se le puede fiar desde Cobrar.";
    private static final String ENTER = "Enter";
    private static final String LOAD_FAILED_MESSAGE = "Could not load the customers";

    private final Managers managers;
    private final Workspace workspace;
    private List<CustomerDTO> customers = List.of();
    private List<CustomerMovementDTO> movements = List.of();

    @FXML
    private TextField searchTextField;
    @FXML
    private ChoiceBar filterChoiceBar;
    @FXML
    private Label totalDebtLabel;
    @FXML
    private BannerView noteBannerView;
    @FXML
    private Label listTitleLabel;
    @FXML
    private ListView<CustomerDTO> customersListView;
    @FXML
    private VBox emptyStateVBox;
    @FXML
    private IconView emptyIconView;
    @FXML
    private Label emptyTitleLabel;
    @FXML
    private Label emptyTextLabel;
    @FXML
    private HBox stripHBox;
    @FXML
    private VBox detailPanelVBox;

    @FXML
    private ActionButton newCustomerActionButton;

    public CreditSectionController(Managers managers, Workspace workspace) {
        this.managers = managers;
        this.workspace = workspace;
    }

    @FXML
    private void initialize() {
        filterChoiceBar.setOptions(FILTER_TITLES);
        filterChoiceBar.setOnChoice(_ -> refresh(NO_CUSTOMER));
        ListViews.install(customersListView, this::buildRow);
        customersListView.getSelectionModel().selectedItemProperty().addListener((_, _, _) -> showSelection());
        searchTextField.textProperty().addListener((_, _, _) -> onSearchEdited());
    }

    @Override
    public void activate() {
        newCustomerActionButton.setShortcut(keycap(ShortcutAction.NEW_CUSTOMER));
        long requestedCustomerId = workspace.takeRequestedCustomerId();
        long customerIdToSelect = selectedCustomer().map(CustomerDTO::id).orElse(NO_CUSTOMER);
        loadCustomers();
        if (requestedCustomerId != NO_CUSTOMER) {
            searchTextField.clear();
            filterChoiceBar.select(DEBTORS_FILTER);
            customerIdToSelect = requestedCustomerId;
        }
        refresh(customerIdToSelect);
    }

    @Override
    public void restoreFocus() {
        searchTextField.requestFocus();
    }

    @Override
    public void handleKeyPressed(KeyEvent event) {
        boolean isHandled = true;
        switch (event.getCode()) {
            case F6 -> onNewCustomerAction();
            case F7 -> renameSelected();
            case F8 -> showLastCreditSale();
            case TAB -> filterChoiceBar.chooseNext(NEXT);
            case DOWN -> ListViews.move(customersListView, NEXT);
            case UP -> ListViews.move(customersListView, PREVIOUS);
            case ESCAPE -> clearSearch();
            case ENTER -> onEnter();
            default -> isHandled = false;
        }
        if (isHandled) {
            event.consume();
        }
    }

    @FXML
    private void onNewCustomerAction() {
        Optional<CustomerNameDialogController> nameDialog = workspace.openDialog(CustomerNameDialogController.VIEW);
        nameDialog.ifPresent(dialog -> dialog.openForNew(searchTextField.getText().trim(), this::onNameSaved));
    }

    private void loadCustomers() {
        try {
            customers = managers.customers().listCustomers();
        } catch (OperationFailedException e) {
            workspace.reportFailure(LOAD_FAILED_MESSAGE, e);
        }
    }

    private Optional<CustomerDTO> selectedCustomer() {
        return Optional.ofNullable(customersListView.getSelectionModel().getSelectedItem());
    }

    private boolean isShowingOnlyDebtors() {
        return filterChoiceBar.selectedIndex() == DEBTORS_FILTER;
    }

    private void refresh(long customerIdToSelect) {
        List<CustomerDTO> shownCustomers =
                CustomerManager.filter(customers, isShowingOnlyDebtors(), searchTextField.getText());
        List<CustomerDTO> debtors = CustomerManager.debtors(customers);
        int rowToSelect = FIRST_ROW;
        for (int index = 0; index < shownCustomers.size(); index++) {
            if (shownCustomers.get(index).id() == customerIdToSelect) {
                rowToSelect = index;
            }
        }
        filterChoiceBar.setCounts(List.of(debtors.size(), customers.size()));
        totalDebtLabel.setText(String.format(
                TOTAL_DEBT, Formats.money(debtors.stream().mapToLong(CustomerDTO::debtCents).sum())));
        ListViews.show(customersListView, shownCustomers, rowToSelect);
        listTitleLabel.setText(String.format(
                LIST_TITLE, Formats.count(shownCustomers.size(), CUSTOMER_SINGULAR, CUSTOMER_PLURAL)));
        showEmptyState(shownCustomers.isEmpty());
        showSelection();
    }

    private void showEmptyState(boolean isEmpty) {
        String query = searchTextField.getText().trim();
        Nodes.setShown(emptyStateVBox, isEmpty);
        Nodes.setShown(customersListView, !isEmpty);
        emptyIconView.setIcon(query.isEmpty() ? Icon.CHECK : Icon.SEARCH);
        emptyIconView.setSize(EMPTY_ICON_SIZE);
        if (!query.isEmpty()) {
            emptyTitleLabel.setText(String.format(NOBODY_NAMED, query));
            emptyTextLabel.setText(String.format(NOBODY_NAMED_TEXT, keycap(ShortcutAction.NEW_CUSTOMER)));
        } else if (isShowingOnlyDebtors()) {
            emptyTitleLabel.setText(NOBODY_OWES);
            emptyTextLabel.setText(NOTHING);
        } else {
            emptyTitleLabel.setText(NO_CUSTOMERS);
            emptyTextLabel.setText(String.format(NO_CUSTOMERS_TEXT, keycap(ShortcutAction.NEW_CUSTOMER)));
        }
        Nodes.setShown(emptyTextLabel, !emptyTextLabel.getText().isEmpty());
    }

    private void onSearchEdited() {
        if (!searchTextField.getText().isEmpty()) {
            noteBannerView.hide();
        }
        refresh(NO_CUSTOMER);
    }

    private void clearSearch() {
        searchTextField.clear();
        noteBannerView.hide();
    }

    private void onEnter() {
        Optional<CustomerDTO> customer = selectedCustomer();
        if (customer.isPresent()) {
            payFor(customer.get());
        } else if (!searchTextField.getText().isBlank()) {
            onNewCustomerAction();
        }
    }

    private void payFor(CustomerDTO customer) {
        if (customer.hasDebt()) {
            Optional<CustomerPaymentDialogController> paymentDialog =
                    workspace.openDialog(CustomerPaymentDialogController.VIEW);
            paymentDialog.ifPresent(dialog -> dialog.open(customer, this::onPaymentSaved));
        } else {
            workspace.showNotice(BannerKind.INFO, String.format(NO_DEBT_NOTE, customer.name()), NO_DEBT_TEXT);
        }
    }

    private void onPaymentSaved(CustomerDTO customer, long amountCents) {
        long remainingCents = customer.debtCents() - amountCents;
        refresh(customer.id());
        workspace.showNotice(
                BannerKind.OK,
                String.format(PAID_NOTE, customer.name(), Formats.money(amountCents)),
                remainingCents > 0 ? String.format(PAID_STILL_OWES, Formats.money(remainingCents)) : PAID_ALL);
    }

    private void renameSelected() {
        Optional<CustomerDTO> customer = selectedCustomer();
        Optional<CustomerNameDialogController> nameDialog =
                customer.flatMap(_ -> workspace.openDialog(CustomerNameDialogController.VIEW));
        nameDialog.ifPresent(dialog -> dialog.openForRenaming(customer.orElseThrow(), this::onNameSaved));
    }

    private void onNameSaved(CustomerNameOutcome outcome) {
        if (outcome.isNewCustomer()) {
            searchTextField.clear();
            filterChoiceBar.select(EVERYONE_FILTER);
            refresh(outcome.customerId());
            workspace.showNotice(BannerKind.OK, String.format(CREATED_NOTE, outcome.name()), CREATED_TEXT);
        } else {
            refresh(outcome.customerId());
            workspace.showNotice(
                    BannerKind.OK, String.format(RENAMED_NOTE, outcome.previousName(), outcome.name()), RENAMED_TEXT);
        }
    }

    private List<Long> creditSaleIds() {
        return movements.stream()
                .filter(movement -> movement.kind() == CustomerMovementKind.CREDIT_SALE)
                .map(CustomerMovementDTO::saleId)
                .toList();
    }

    private void showLastCreditSale() {
        creditSaleIds().stream().findFirst().ifPresent(this::showCreditSale);
    }

    private void showCreditSale(long saleId) {
        Optional<SaleDetailDialogController> detailDialog = workspace.openDialog(SaleDetailDialogController.VIEW);
        detailDialog.ifPresent(dialog -> dialog.open(SaleDetailRequest.forCreditSale(saleId, creditSaleIds())));
    }

    private Node buildRow(CustomerDTO customer, RowState state) {
        Node marker = state.isSelected()
                ? Nodes.icon(Icon.ARROW_RIGHT, MARKER_SIZE, ACCENT_ICON)
                : Nodes.label(String.valueOf(state.number()), ROW_NUMBER);
        Label debtLabel = customer.hasDebt()
                ? Nodes.label(Formats.money(customer.debtCents()), T20, MONO, BOLD, ROW_DEBT)
                : Nodes.label(NO_DEBT, T16, SEMIBOLD, INK2, ROW_DEBT);
        HBox row = Nodes.row(
                LIST_ROW,
                Nodes.row(ROW_MARKER, marker),
                CustomerTexts.avatar(customer.name()),
                Nodes.growing(Nodes.column(
                        ROW_MAIN,
                        Nodes.label(customer.name(), T18, BOLD),
                        Nodes.label(CustomerTexts.lastCreditSale(customer, workspace.today()), T15, MEDIUM, INK2))),
                debtLabel);
        if (state.isSelected()) {
            row.setOnMouseClicked(_ -> payFor(customer));
        }
        return row;
    }

    private void showSelection() {
        Optional<CustomerDTO> customer = selectedCustomer();
        movements = customer.map(this::loadMovements).orElseGet(List::of);
        detailPanelVBox.getChildren().setAll(customer.map(this::buildDetail).orElseGet(this::buildNoSelection));
        stripHBox.getChildren().setAll(customer.map(this::buildStrip).orElseGet(List::of));
    }

    private List<CustomerMovementDTO> loadMovements(CustomerDTO customer) {
        List<CustomerMovementDTO> customerMovements = List.of();
        try {
            customerMovements = managers.customers().listMovements(customer.id());
        } catch (OperationFailedException e) {
            workspace.reportFailure(LOAD_FAILED_MESSAGE, e);
        }
        return customerMovements;
    }

    private List<Node> buildNoSelection() {
        return List.of(Nodes.growing(Nodes.column(PANEL_EMPTY, Nodes.wrapping(NO_SELECTION, T17, SEMIBOLD, INK2))));
    }

    private List<Node> buildDetail(CustomerDTO customer) {
        List<Node> nodes = new ArrayList<>();
        Label renameLink = Nodes.label(RENAME, LINK);
        renameLink.setOnMouseClicked(_ -> renameSelected());
        nodes.add(Nodes.row(
                DETAIL_HEAD,
                CustomerTexts.avatar(customer.name(), AVATAR_LARGE),
                Nodes.growing(Nodes.column(DETAIL_NAMES, Nodes.wrapping(customer.name(), T21, BOLD), renameLink))));
        nodes.add(Nodes.row(
                STAT_ROW,
                new StatTile(OWES, Formats.money(customer.debtCents()), customer.hasDebt() ? NO_LIMIT : OWES_NOTHING)
                        .withValueStyle(STAT_VALUE_HUGE, customer.hasDebt() ? INK : INK2)));
        ActionButton payButton = payButton(customer);
        payButton.setIcon(Icon.CASH);
        payButton.setIconSize(PAY_ICON_SIZE);
        payButton.getStyleClass().add(TALL);
        nodes.add(payButton);
        HBox movementsHead = Nodes.row(MOVEMENTS_HEAD, Nodes.label(MOVEMENTS, T15, BOLD, INK2), Nodes.spacer());
        if (!creditSaleIds().isEmpty()) {
            movementsHead.getChildren().addAll(
                    Nodes.label(keycap(ShortcutAction.SHOW_LAST_CREDIT_SALE), KEYCAP), Nodes.label(LAST_PURCHASE, T15, MEDIUM, INK2));
        }
        nodes.add(movementsHead);
        nodes.add(movements.isEmpty()
                ? Nodes.growing(Nodes.column(PANEL_EMPTY, Nodes.wrapping(NO_MOVEMENTS, T16, SEMIBOLD, INK2)))
                : buildMovementList(customer));
        return nodes;
    }

    private ActionButton payButton(CustomerDTO customer) {
        ActionButton payButton = ActionButton.of(PAY, ENTER);
        payButton.getStyleClass().add(PRIMARY);
        payButton.setMaxWidth(Double.MAX_VALUE);
        payButton.setDisable(!customer.hasDebt());
        payButton.setOnAction(_ -> payFor(customer));
        return payButton;
    }

    private Node buildMovementList(CustomerDTO customer) {
        VBox movementRows = new VBox();
        long balanceCents = customer.debtCents();
        for (CustomerMovementDTO movement : movements) {
            movementRows.getChildren().add(buildMovement(movement, balanceCents));
            balanceCents += movement.isDebtIncrease() ? -movement.amountCents() : movement.amountCents();
        }
        ScrollPane scrollPane = new ScrollPane(movementRows);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.getStyleClass().add(MOVEMENT_SCROLL);
        return Nodes.growing(scrollPane);
    }

    private Node buildMovement(CustomerMovementDTO movement, long balanceAfterCents) {
        boolean isCreditSale = movement.kind() == CustomerMovementKind.CREDIT_SALE;
        boolean isReturn = movement.kind() == CustomerMovementKind.RETURN;
        Icon icon = Icon.CASH;
        String title = PAYMENT;
        String tileStyle = MOVEMENT_TILE_OK;
        if (isCreditSale) {
            icon = Icon.CART;
            title = CREDIT_SALE;
            tileStyle = MOVEMENT_TILE;
        } else if (isReturn) {
            icon = Icon.ARROW_LEFT;
            title = RETURN;
            tileStyle = MOVEMENT_TILE_WARNING;
        }
        String when = DateLabels.recent(movement.occurredAt(), workspace.today());
        if (isCreditSale) {
            long paidCents = movement.saleTotalCents() - movement.amountCents();
            when += String.format(SALE_TOTAL, Formats.money(movement.saleTotalCents()))
                    + (paidCents > 0 ? String.format(SALE_PAID, Formats.money(paidCents)) : NOTHING);
        }
        VBox block = Nodes.column(
                MOVEMENT,
                Nodes.row(
                        MOVEMENT_ROW,
                        Nodes.row(tileStyle, Nodes.icon(icon, MOVEMENT_ICON_SIZE)),
                        Nodes.growing(Nodes.column(
                                ROW_MAIN,
                                Nodes.label(title, T16, BOLD),
                                Nodes.wrapping(when, T13, MEDIUM, INK2))),
                        Nodes.column(
                                MOVEMENT_AMOUNT,
                                Nodes.label(
                                        (isCreditSale ? PLUS : MINUS) + Formats.money(movement.amountCents()),
                                        T17, MONO, BOLD, isCreditSale ? INK : ACCENT_DARK),
                                Nodes.label(
                                        String.format(BALANCE_AFTER, Formats.money(balanceAfterCents)),
                                        T12, MEDIUM, INK2, NOWRAP))));
        if (isCreditSale) {
            ActionButton seeItemsButton = ActionButton.of(SEE_ITEMS, NOTHING);
            seeItemsButton.getStyleClass().add(SMALL);
            seeItemsButton.setOnAction(_ -> showCreditSale(movement.saleId()));
            block.getChildren().add(Nodes.row(MOVEMENT_ACTION, seeItemsButton));
        }
        return block;
    }

    private List<Node> buildStrip(CustomerDTO customer) {
        List<Node> nodes = new ArrayList<>();
        nodes.add(Nodes.column(
                STRIP_SUMMARY,
                Nodes.label(String.format(STRIP_OWES, customer.name()), T14, SEMIBOLD, INK2),
                Nodes.label(Formats.money(customer.debtCents()), T24, MONO, BOLD)));
        nodes.add(Nodes.growing(payButton(customer)));
        ActionButton renameButton = ActionButton.of(RENAME, keycap(ShortcutAction.RENAME_CUSTOMER));
        renameButton.setMaxWidth(Double.MAX_VALUE);
        renameButton.setOnAction(_ -> renameSelected());
        nodes.add(Nodes.growing(renameButton));
        if (!creditSaleIds().isEmpty()) {
            ActionButton purchasesButton = ActionButton.of(PURCHASES, keycap(ShortcutAction.SHOW_LAST_CREDIT_SALE));
            purchasesButton.setMaxWidth(Double.MAX_VALUE);
            purchasesButton.setOnAction(_ -> showLastCreditSale());
            nodes.add(Nodes.growing(purchasesButton));
        }
        return nodes;
    }

    private String keycap(ShortcutAction action) {
        return Keycaps.of(managers.shortcuts().current().keyOf(action));
    }
}
