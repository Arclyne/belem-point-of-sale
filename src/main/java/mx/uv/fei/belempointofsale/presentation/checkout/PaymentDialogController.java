package mx.uv.fei.belempointofsale.presentation.checkout;

import static mx.uv.fei.belempointofsale.presentation.control.Styles.ACCENT_DARK;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.BOLD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.BOX_OK;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.BOX_WARNING;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.CHIP;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.CHIP_NEUTRAL;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.CHOSEN_CUSTOMER_HEAD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.GHOST;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.INK2;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.LINK;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MEDIUM;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MONO;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.OPTION_CONTENT;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.QUICK_BUTTON;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.SEMIBOLD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.SUMMARY_PART;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T16;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T17;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T18;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T19;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T20;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T30;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.VALUE_ROW_HUGE;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.VALUE_ROW_LARGE;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.WIDE;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Consumer;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import mx.uv.fei.belempointofsale.dataaccess.NameNormalizer;
import mx.uv.fei.belempointofsale.dto.CustomerDTO;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.logic.amount.DecimalInput;
import mx.uv.fei.belempointofsale.logic.customer.CustomerManager;
import mx.uv.fei.belempointofsale.logic.sale.Payment;
import mx.uv.fei.belempointofsale.logic.sale.PaymentSuggestions;
import mx.uv.fei.belempointofsale.presentation.Managers;
import mx.uv.fei.belempointofsale.presentation.OverlayDialog;
import mx.uv.fei.belempointofsale.presentation.Workspace;
import mx.uv.fei.belempointofsale.presentation.control.ActionButton;
import mx.uv.fei.belempointofsale.presentation.control.BannerKind;
import mx.uv.fei.belempointofsale.presentation.control.BannerView;
import mx.uv.fei.belempointofsale.presentation.control.DialogFrame;
import mx.uv.fei.belempointofsale.presentation.control.FormField;
import mx.uv.fei.belempointofsale.presentation.control.Nodes;
import mx.uv.fei.belempointofsale.presentation.control.OptionList;
import mx.uv.fei.belempointofsale.presentation.control.QuickKeys;
import mx.uv.fei.belempointofsale.presentation.control.TextFilters;
import mx.uv.fei.belempointofsale.presentation.control.ValueRow;
import mx.uv.fei.belempointofsale.presentation.format.Formats;
import mx.uv.fei.belempointofsale.presentation.icon.Icon;


public final class PaymentDialogController implements OverlayDialog {

    public static final String VIEW = "checkout/payment-dialog.fxml";
    private static final int MAX_MONEY_DIGITS = 7;
    private static final int MONEY_DECIMALS = 2;
    private static final int MAX_NAME_LENGTH = 40;
    private static final int MAX_MATCHES = 3;
    private static final int NEXT = 1;
    private static final int PREVIOUS = -1;
    private static final long SUSPICIOUS_CHANGE_CENTS = 100_000;
    private static final double BUTTON_ICON_SIZE = 22;
    private static final String NOTHING = "";
    private static final String CASH_TITLE = "Cobrar en efectivo";
    private static final String CREDIT_TITLE = "Dejar a deber (fiado)";
    private static final String EXACT = "Exacto";
    private static final String CREDIT_ALL = "Dejar todo a deber (fiado)";
    private static final String CREDIT_REST = "Dejar %s a deber (fiado)";
    private static final String CREDIT_KEY = "F";
    private static final String CHANGE = "Cambio";
    private static final String MISSING = "Faltan";
    private static final String SUSPICIOUS_TITLE = "¿Seguro? El cambio sería %s";
    private static final String SUSPICIOUS_TEXT = "Revisa el monto antes de cobrar.";
    private static final String TOTAL = "Total";
    private static final String PAYS = "Paga";
    private static final String OWES = "A deber";
    private static final String NEW_CUSTOMER_OPTION = "+ Nuevo cliente «%s»";
    private static final String OWES_NOW = "debe %s";
    private static final String OWES_NOTHING = "no debe nada";
    private static final String NEW_CUSTOMER_CHIP = "Cliente nuevo";
    private static final String CHANGE_LINK = "Cambiar";
    private static final String OWED_BEFORE = "Debía %s. Con esta venta debe en total:";
    private static final String OWED_NOTHING_BEFORE = "No debía nada. Con esta venta debe en total:";
    private static final String LOAD_FAILED_MESSAGE = "Could not load the customers for a sale on credit";

    private final Managers managers;
    private final Workspace workspace;
    private List<CustomerDTO> customers = List.of();
    private List<CustomerChoice> customerChoices = List.of();
    private List<Long> quickPayments = List.of();
    private Optional<CustomerChoice> chosenCustomer = Optional.empty();
    private Consumer<Payment> paymentListener;
    private long totalCents;
    private boolean isChoosingCustomer;

    @FXML
    private DialogFrame dialogFrame;
    @FXML
    private VBox cashStepVBox;
    @FXML
    private ValueRow totalValueRow;
    @FXML
    private FormField paidFormField;
    @FXML
    private HBox quickHBox;
    @FXML
    private VBox resultVBox;
    @FXML
    private VBox creditStepVBox;
    @FXML
    private HBox summaryHBox;
    @FXML
    private FormField customerFormField;
    @FXML
    private OptionList customerOptionList;
    @FXML
    private VBox chosenCustomerVBox;
    @FXML
    private ActionButton confirmActionButton;

    public PaymentDialogController(Managers managers, Workspace workspace) {
        this.managers = managers;
        this.workspace = workspace;
    }

    @FXML
    private void initialize() {
        paidFormField.getTextField().setTextFormatter(TextFilters.decimal(MAX_MONEY_DIGITS, MONEY_DECIMALS));
        paidFormField.getTextField().textProperty().addListener((_, _, _) -> refreshCashStep());
        customerFormField.getTextField().setTextFormatter(TextFilters.maxLength(MAX_NAME_LENGTH));
        customerFormField.getTextField().textProperty().addListener((_, _, _) -> showCustomerChoices());
        customerOptionList.setOnPick(this::chooseCustomer);
    }

    public void open(long saleTotalCents, Consumer<Payment> salePaymentListener) {
        this.totalCents = saleTotalCents;
        this.paymentListener = salePaymentListener;
        totalValueRow.setValue(Formats.money(saleTotalCents));
        quickPayments = PaymentSuggestions.forSale(saleTotalCents);
        for (int index = 0; index < quickPayments.size(); index++) {
            long quickPayment = quickPayments.get(index);
            ActionButton quickButton = ActionButton.of(
                    index == 0 ? EXACT : Formats.wholeMoney(quickPayment), QuickKeys.keycap(index));
            quickButton.getStyleClass().add(QUICK_BUTTON);
            quickButton.setOnAction(_ -> paidFormField.setText(DecimalInput.centsToText(quickPayment)));
            quickHBox.getChildren().add(quickButton);
        }
        showStep(false);
    }

    @Override
    public void handleKeyPressed(KeyEvent event) {
        if (isChoosingCustomer) {
            handleCreditKey(event);
        } else {
            handleCashKey(event);
        }
    }

    @Override
    public void handleShortcutKey(KeyCode keyCode) {
        if (keyCode == KeyCode.F && !isChoosingCustomer) {
            startCredit();
        }
    }

    @Override
    public void restoreFocus() {
        if (!isChoosingCustomer) {
            paidFormField.getTextField().requestFocus();
        } else if (chosenCustomer.isEmpty()) {
            customerFormField.getTextField().requestFocus();
        } else {
            dialogFrame.requestFocus();
        }
    }

    @FXML
    private void onBackAction() {
        goBack();
    }

    @FXML
    private void onConfirmAction() {
        confirm();
    }

    private long paidCents() {
        return DecimalInput.toCents(paidFormField.getText());
    }

    private boolean hasTypedPayment() {
        return !paidFormField.getText().isEmpty();
    }

    private void handleCashKey(KeyEvent event) {
        KeyCode keyCode = event.getCode();
        OptionalInt quickIndex = QuickKeys.indexOf(event);
        boolean isHandled = true;
        if (quickIndex.isPresent() && quickIndex.getAsInt() < quickPayments.size()) {
            paidFormField.setText(DecimalInput.centsToText(quickPayments.get(quickIndex.getAsInt())));
        } else if (keyCode == KeyCode.F && event.isShortcutDown()) {
            startCredit();
        } else if (keyCode == KeyCode.ESCAPE) {
            workspace.closeDialog();
        } else if (keyCode == KeyCode.ENTER) {
            confirm();
        } else {
            isHandled = false;
        }
        if (isHandled) {
            event.consume();
        }
    }

    private void handleCreditKey(KeyEvent event) {
        boolean isHandled = true;
        switch (event.getCode()) {
            case DOWN -> customerOptionList.move(NEXT);
            case UP -> customerOptionList.move(PREVIOUS);
            case ESCAPE -> goBack();
            case ENTER -> confirmOrChoose();
            default -> isHandled = false;
        }
        if (isHandled) {
            event.consume();
        }
    }

    private void confirmOrChoose() {
        if (chosenCustomer.isPresent()) {
            confirm();
        } else if (customerOptionList.size() > 0) {
            chooseCustomer(customerOptionList.selectedIndex());
        }
    }

    private void goBack() {
        if (!isChoosingCustomer) {
            workspace.closeDialog();
        } else if (chosenCustomer.isPresent()) {
            chosenCustomer = Optional.empty();
            showStep(true);
        } else {
            showStep(false);
        }
        restoreFocus();
    }

    private void startCredit() {
        if (paidCents() < totalCents) {
            try {
                customers = managers.customers().listCustomers();
                chosenCustomer = Optional.empty();
                customerFormField.setText(NOTHING);
                showStep(true);
                restoreFocus();
            } catch (OperationFailedException e) {
                workspace.reportFailure(LOAD_FAILED_MESSAGE, e);
            }
        }
    }

    private void showStep(boolean isCustomerStep) {
        isChoosingCustomer = isCustomerStep;
        dialogFrame.setTitle(isCustomerStep ? CREDIT_TITLE : CASH_TITLE);
        dialogFrame.setIcon(isCustomerStep ? Icon.USER : Icon.CASH);
        Nodes.setShown(cashStepVBox, !isCustomerStep);
        Nodes.setShown(creditStepVBox, isCustomerStep);
        if (isCustomerStep) {
            refreshCreditStep();
        } else {
            refreshCashStep();
        }
    }

    private void refreshCashStep() {
        long paidCents = paidCents();
        List<Node> result = new ArrayList<>();
        if (!hasTypedPayment()) {
            result.add(creditButton(CREDIT_ALL, GHOST));
        } else if (paidCents >= totalCents) {
            long changeCents = paidCents - totalCents;
            result.add(Nodes.column(BOX_OK, ValueRow.of(CHANGE, Formats.money(changeCents), VALUE_ROW_HUGE)));
            if (changeCents > SUSPICIOUS_CHANGE_CENTS) {
                BannerView suspiciousBanner = new BannerView();
                suspiciousBanner.show(
                        BannerKind.WARNING,
                        String.format(SUSPICIOUS_TITLE, Formats.money(changeCents)),
                        SUSPICIOUS_TEXT);
                result.add(suspiciousBanner);
            }
        } else {
            String missing = Formats.money(totalCents - paidCents);
            ActionButton restOnCreditButton = creditButton(String.format(CREDIT_REST, missing), WIDE);
            restOnCreditButton.setMaxWidth(Double.MAX_VALUE);
            result.add(Nodes.column(
                    BOX_WARNING, ValueRow.of(MISSING, missing, VALUE_ROW_LARGE), restOnCreditButton));
        }
        resultVBox.getChildren().setAll(result);
        dialogFrame.reveal(resultVBox);
        confirmActionButton.setDisable(!hasTypedPayment() || paidCents < totalCents);
    }

    private ActionButton creditButton(String label, String styleClass) {
        ActionButton button = ActionButton.of(label, CREDIT_KEY);
        button.setIcon(Icon.USER);
        button.setIconSize(BUTTON_ICON_SIZE);
        button.getStyleClass().add(styleClass);
        button.setOnAction(_ -> startCredit());
        return button;
    }

    private void refreshCreditStep() {
        Label changeLink = Nodes.label(CHANGE_LINK, LINK);
        changeLink.setOnMouseClicked(_ -> showStep(false));
        summaryHBox.getChildren().setAll(
                summaryPart(TOTAL, totalCents),
                summaryPart(PAYS, paidCents()),
                summaryPart(OWES, totalCents - paidCents()),
                Nodes.spacer(),
                changeLink);
        Nodes.setShown(customerFormField, chosenCustomer.isEmpty());
        Nodes.setShown(chosenCustomerVBox, chosenCustomer.isPresent());
        chosenCustomer.ifPresent(this::showChosenCustomer);
        showCustomerChoices();
        confirmActionButton.setDisable(chosenCustomer.isEmpty());
    }

    private Node summaryPart(String caption, long cents) {
        return Nodes.row(
                SUMMARY_PART,
                Nodes.label(caption, T16, MEDIUM, INK2),
                Nodes.label(Formats.money(cents), T19, MONO, BOLD));
    }

    private void showCustomerChoices() {
        String query = customerFormField.getText();
        List<CustomerChoice> choices = new ArrayList<>();
        if (!query.isBlank() && chosenCustomer.isEmpty()) {
            CustomerManager.filter(customers, false, query).stream()
                    .limit(MAX_MATCHES)
                    .map(customer -> new CustomerChoice(customer.name(), customer.debtCents(), false))
                    .forEach(choices::add);
            if (CustomerManager.findByName(customers, query).isEmpty()) {
                choices.add(new CustomerChoice(NameNormalizer.clean(query), 0, true));
            }
        }
        customerChoices = choices;
        customerOptionList.setOptions(choices.stream().map(this::buildCustomerOption).toList());
        customerOptionList.select(0);
        Nodes.setShown(customerOptionList, !choices.isEmpty());
    }

    private Node buildCustomerOption(CustomerChoice choice) {
        Node option;
        if (choice.isNew()) {
            option = Nodes.label(String.format(NEW_CUSTOMER_OPTION, choice.name()), T18, BOLD, ACCENT_DARK);
        } else {
            option = Nodes.row(
                    OPTION_CONTENT,
                    Nodes.label(choice.name(), T18, SEMIBOLD),
                    Nodes.spacer(),
                    Nodes.label(
                            choice.debtCents() > 0
                                    ? String.format(OWES_NOW, Formats.money(choice.debtCents()))
                                    : OWES_NOTHING,
                            T18, MEDIUM, INK2));
        }
        return option;
    }

    private void chooseCustomer(int choiceIndex) {
        chosenCustomer = Optional.of(customerChoices.get(choiceIndex));
        refreshCreditStep();
        restoreFocus();
    }

    private void showChosenCustomer(CustomerChoice customer) {
        Label changeLink = Nodes.label(CHANGE_LINK, LINK);
        changeLink.setOnMouseClicked(_ -> goBack());
        HBox head = Nodes.row(
                CHOSEN_CUSTOMER_HEAD,
                Nodes.icon(Icon.USER, BUTTON_ICON_SIZE),
                Nodes.label(customer.name(), T20, BOLD));
        if (customer.isNew()) {
            head.getChildren().add(Nodes.label(NEW_CUSTOMER_CHIP, CHIP, CHIP_NEUTRAL));
        }
        head.getChildren().addAll(Nodes.spacer(), changeLink);
        String before = customer.debtCents() > 0
                ? String.format(OWED_BEFORE, Formats.money(customer.debtCents()))
                : OWED_NOTHING_BEFORE;
        chosenCustomerVBox.getChildren().setAll(
                head,
                Nodes.wrapping(before, T17, MEDIUM, INK2),
                Nodes.label(Formats.money(customer.debtCents() + totalCents - paidCents()), T30, MONO, BOLD));
    }

    private void confirm() {
        boolean isPaidInFull = hasTypedPayment() && paidCents() >= totalCents;
        if (!isChoosingCustomer && isPaidInFull) {
            workspace.closeDialog();
            paymentListener.accept(Payment.inCash(paidCents()));
        } else if (isChoosingCustomer && chosenCustomer.isPresent()) {
            workspace.closeDialog();
            paymentListener.accept(new Payment(paidCents(), chosenCustomer.get().name()));
        }
    }

    private record CustomerChoice(String name, long debtCents, boolean isNew) {
    }
}
