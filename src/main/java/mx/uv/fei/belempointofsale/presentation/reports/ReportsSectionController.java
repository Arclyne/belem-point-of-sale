package mx.uv.fei.belempointofsale.presentation.reports;

import static mx.uv.fei.belempointofsale.presentation.control.Styles.ACCENT_ICON;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.BOLD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.CHART_BAR;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.CHART_BARS;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.CHART_BAR_HIGHEST;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.CHART_COLUMN;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.CHART_LABEL;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.CHIP;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.HEADER_NUMBER;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.HEADER_PHOTO;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.INK2;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.KEYCAP;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.KPI_ROW;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.LIST_CARD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.LIST_HEADER;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.LIST_ROW;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.LIST_ROW_CLICKABLE;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.LOW_STOCK;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.LOW_SUPPLIER;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MEDIUM;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.MONO;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.PLAIN_LIST;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.REPORT_CARD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.REPORT_CARD_HOUSE_USE;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.REPORT_NOTE;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.REPORT_NOTE_ROW;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ROW_DEBT;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ROW_MAIN;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ROW_MARKER;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.ROW_NUMBER;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.SALE_DAY;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.SALE_DETAIL;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.SALE_TIME;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.SALE_TOTAL;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.SEMIBOLD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.SHARE_BAR;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.SHARE_BAR_FILL;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T12;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T13;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T15;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T16;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T17;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T18;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T19;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.T20;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.TOP_PROFIT;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.TOP_QUANTITY;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.TOP_SOLD;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.WARNING_ICON;
import static mx.uv.fei.belempointofsale.presentation.control.Styles.WARNING_INK;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import mx.uv.fei.belempointofsale.dto.CustomerDTO;
import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.dto.SaleDTO;
import mx.uv.fei.belempointofsale.dto.SaleLineDTO;
import mx.uv.fei.belempointofsale.logic.OperationFailedException;
import mx.uv.fei.belempointofsale.logic.amount.Amounts;
import mx.uv.fei.belempointofsale.logic.customer.CustomerManager;
import mx.uv.fei.belempointofsale.logic.product.ProductFilter;
import mx.uv.fei.belempointofsale.logic.product.ProductSearch;
import mx.uv.fei.belempointofsale.logic.report.BucketSize;
import mx.uv.fei.belempointofsale.logic.report.RangeStep;
import mx.uv.fei.belempointofsale.logic.report.ReportRange;
import mx.uv.fei.belempointofsale.logic.report.SalesBucket;
import mx.uv.fei.belempointofsale.logic.report.SalesReport;
import mx.uv.fei.belempointofsale.logic.report.TopProduct;
import mx.uv.fei.belempointofsale.logic.sale.SaleFigures;
import mx.uv.fei.belempointofsale.logic.shortcut.ShortcutAction;
import mx.uv.fei.belempointofsale.presentation.Managers;
import mx.uv.fei.belempointofsale.presentation.SectionController;
import mx.uv.fei.belempointofsale.presentation.Workspace;
import mx.uv.fei.belempointofsale.presentation.control.ActionButton;
import mx.uv.fei.belempointofsale.presentation.control.ChoiceBar;
import mx.uv.fei.belempointofsale.presentation.control.Keycaps;
import mx.uv.fei.belempointofsale.presentation.control.ListViews;
import mx.uv.fei.belempointofsale.presentation.control.Nodes;
import mx.uv.fei.belempointofsale.presentation.control.PhotoView;
import mx.uv.fei.belempointofsale.presentation.control.QuickKeys;
import mx.uv.fei.belempointofsale.presentation.control.RowState;
import mx.uv.fei.belempointofsale.presentation.control.StatTile;
import mx.uv.fei.belempointofsale.presentation.credit.CustomerTexts;
import mx.uv.fei.belempointofsale.presentation.format.DateLabels;
import mx.uv.fei.belempointofsale.presentation.format.Formats;
import mx.uv.fei.belempointofsale.presentation.icon.Icon;


public final class ReportsSectionController implements SectionController {

    private static final List<String> TAB_TITLES =
            List.of("Resumen", "Más vendidos", "Ventas", "Por agotarse", "Deudores");
    private static final List<String> TAB_SHORTCUTS = List.of("1", "2", "3", "4", "5");
    private static final List<KeyCode> STEP_KEYS = List.of(KeyCode.D, KeyCode.S, KeyCode.M, KeyCode.R);
    private static final List<String> STEP_SHORTCUTS = List.of("D", "S", "M", "R");
    private static final List<String> STEP_TITLES = List.of("Día", "Semana", "Mes", "Rango…");
    private static final List<RangeStep> STEPS =
            List.of(RangeStep.DAY, RangeStep.WEEK, RangeStep.MONTH, RangeStep.SPAN);
    private static final int RANGE_CHOICE = STEPS.indexOf(RangeStep.SPAN);
    private static final long MAX_WEEKDAY_BARS = 7;
    private static final int SUMMARY_TAB = 0;
    private static final int TOP_PRODUCTS_TAB = 1;
    private static final int SALES_TAB = 2;
    private static final int LOW_STOCK_TAB = 3;
    private static final int NEXT = 1;
    private static final int PREVIOUS = -1;
    private static final int MAX_SHOWN_SALES = 200;
    private static final int MAX_NAMED_ARTICLES = 3;
    private static final int MAX_LABELED_BARS = 8;
    private static final double MAX_BAR_SHARE = 0.72;
    private static final double MIN_BAR_HEIGHT = 3;
    private static final double ROW_PHOTO_SIZE = 44;
    private static final double MARKER_SIZE = 22;
    private static final double NOTE_ICON_SIZE = 20;
    private static final double CHIP_ICON_SIZE = 14;
    private static final double SHARE_BAR_WIDTH = 320;
    private static final String NOTHING = "";
    private static final String NUMBER_HEADER = "#";
    private static final String PRODUCT_HEADER = "Producto";
    private static final String QUANTITY_HEADER = "Cantidad";
    private static final String SOLD_HEADER = "Vendido";
    private static final String PROFIT_HEADER = "Ganancia";
    private static final String DAY_AND_TIME_HEADER = "Día y hora";
    private static final String TIME_HEADER = "Hora";
    private static final String ARTICLES_HEADER = "Artículos";
    private static final String TOTAL_HEADER = "Total";
    private static final String SUPPLIER_HEADER = "Proveedor";
    private static final String STOCK_HEADER = "Hay";
    private static final String MINIMUM_HEADER = "Mínimo";
    private static final String CUSTOMER_HEADER = "Cliente";
    private static final String DEBT_HEADER = "Debe";
    private static final String NO_SALES = "No hay ventas en estas fechas.";
    private static final String SOLD = "Vendido";
    private static final String SALE_SINGULAR = "venta";
    private static final String SALE_PLURAL = "ventas";
    private static final String PROFIT = "Ganancia";
    private static final String PROFIT_SHARE = "%d %% de lo vendido";
    private static final String PROFIT_PARTIAL = "Ganancia (parcial)";
    private static final String PROFIT_WITHOUT_COST = "Faltan %s vendidos sin costo";
    private static final String PROFIT_UNKNOWN = "Sin costo";
    private static final String AVERAGE_SALE = "Venta promedio";
    private static final String NO_AVERAGE = "—";
    private static final String PER_CUSTOMER = "por cliente";
    private static final String CREDIT = "Fiado";
    private static final String OF_SOLD = "de lo vendido";
    private static final String SOLD_BY_HOUR = "Vendido por hora";
    private static final String SOLD_BY_DAY = "Vendido por día";
    private static final String SOLD_BY_MONTH = "Vendido por mes";
    private static final String HOUSE_USE = "Para la casa: ";
    private static final String HOUSE_USE_COST = "%s a costo, %s. No cuenta como venta ni como ganancia.";
    private static final String NO_HOUSE_USE = "nada en estas fechas.";
    private static final String TIME_SINGULAR = "vez";
    private static final String TIME_PLURAL = "veces";
    private static final String ARTICLE_SINGULAR = "artículo";
    private static final String ARTICLE_PLURAL = "artículos";
    private static final String NAME_SEPARATOR = ", ";
    private static final String MORE_ARTICLES = " y %d más";
    private static final String ON_CREDIT_TO = " · fiado a %s %s";
    private static final String RETURNED = " · devolvió %s";
    private static final String SEE_DETAIL = "ver el detalle de la venta elegida";
    private static final String ENTER = "Enter";
    private static final String NO_LOW_STOCK = "Ningún producto está por agotarse.";
    private static final String RESTOCK_NOTE = "Para surtir: Productos (%s) → Recibir pedido (%s).";
    private static final String NO_SUPPLIER = "—";
    private static final String CHIP_LOW = "Por agotarse";
    private static final String CHIP_OUT = "Sin existencias";
    private static final String NOBODY_OWES = "Nadie debe nada.";
    private static final String TOTAL_DEBT = "Entre todos deben";
    private static final String CUSTOMER_SINGULAR = "cliente";
    private static final String CUSTOMER_PLURAL = "clientes";
    private static final String BIGGEST_DEBTOR = "El que más debe";
    private static final String DEBTOR_NOTE = "Clic en un cliente para ir a su cuenta en Fiado.";
    private static final String LOAD_FAILED_MESSAGE = "Could not load the report";

    private final Managers managers;
    private final Workspace workspace;
    private Optional<ListView<SaleDTO>> salesListView = Optional.empty();
    private Optional<ReportRange> shownRange = Optional.empty();

    @FXML
    private ChoiceBar tabChoiceBar;
    @FXML
    private HBox periodHBox;
    @FXML
    private ChoiceBar periodChoiceBar;
    @FXML
    private ActionButton previousRangeButton;
    @FXML
    private ActionButton nextRangeButton;
    @FXML
    private Label rangeNameLabel;
    @FXML
    private Label rangeDetailLabel;
    @FXML
    private ActionButton todayButton;
    @FXML
    private Label currentStateLabel;
    @FXML
    private VBox contentVBox;

    public ReportsSectionController(Managers managers, Workspace workspace) {
        this.managers = managers;
        this.workspace = workspace;
    }

    @FXML
    private void initialize() {
        tabChoiceBar.setOptions(TAB_TITLES);
        tabChoiceBar.setShortcuts(TAB_SHORTCUTS);
        tabChoiceBar.setOnChoice(_ -> showReport());
        periodChoiceBar.setOptions(STEP_TITLES);
        periodChoiceBar.setShortcuts(STEP_SHORTCUTS);
        periodChoiceBar.setOnChoice(this::choosePeriod);
    }

    @Override
    public void activate() {
        showReport();
    }

    @Override
    public void handleKeyPressed(KeyEvent event) {
        KeyCode keyCode = event.getCode();
        boolean isPeriodReport = tabChoiceBar.selectedIndex() <= SALES_TAB;
        boolean isHandled = true;
        if (isPeriodReport && keyCode == KeyCode.RIGHT) {
            onNextRangeAction();
        } else if (isPeriodReport && keyCode == KeyCode.LEFT) {
            onPreviousRangeAction();
        } else if (isPeriodReport && keyCode == KeyCode.HOME) {
            onTodayAction();
        } else if (keyCode == KeyCode.DOWN) {
            salesListView.ifPresent(listView -> ListViews.move(listView, NEXT));
        } else if (keyCode == KeyCode.UP) {
            salesListView.ifPresent(listView -> ListViews.move(listView, PREVIOUS));
        } else if (keyCode == KeyCode.ENTER) {
            salesListView.map(listView -> listView.getSelectionModel().getSelectedItem()).ifPresent(this::showSale);
        } else {
            isHandled = false;
        }
        if (isHandled) {
            event.consume();
        }
    }

    @Override
    public void handleShortcutKey(KeyCode keyCode) {
        OptionalInt tabIndex = QuickKeys.indexOf(keyCode);
        boolean isPeriodReport = tabChoiceBar.selectedIndex() <= SALES_TAB;
        if (tabIndex.isPresent()) {
            tabChoiceBar.choose(tabIndex.getAsInt());
        } else if (isPeriodReport && STEP_KEYS.contains(keyCode)) {
            periodChoiceBar.choose(STEP_KEYS.indexOf(keyCode));
        } else if (isPeriodReport && keyCode == KeyCode.H) {
            onTodayAction();
        }
    }

    @FXML
    private void onPreviousRangeAction() {
        showRange(currentRange().previous());
    }

    @FXML
    private void onNextRangeAction() {
        showRange(currentRange().next(workspace.today()));
    }

    @FXML
    private void onTodayAction() {
        showRange(currentRange().movedToToday(workspace.today()));
    }

    private void choosePeriod(int choiceIndex) {
        if (choiceIndex == RANGE_CHOICE) {
            selectChoiceOf(currentRange());
            Optional<RangeDialogController> rangeDialog = workspace.openDialog(RangeDialogController.VIEW);
            rangeDialog.ifPresent(dialog -> dialog.open(currentRange(), this::showRange));
        } else {
            showRange(ReportRange.current(STEPS.get(choiceIndex), workspace.today()));
        }
    }

    private void showRange(ReportRange range) {
        shownRange = Optional.of(range);
        showReport();
    }

    private ReportRange currentRange() {
        return shownRange.orElseGet(() -> ReportRange.current(RangeStep.DAY, workspace.today()));
    }

    private void selectChoiceOf(ReportRange range) {
        periodChoiceBar.select(STEPS.indexOf(range.step()));
    }

    private void refreshRangeNavigation() {
        ReportRange range = currentRange();
        LocalDate today = workspace.today();
        selectChoiceOf(range);
        String rangeDetail = RangeTexts.detail(range, today);
        rangeNameLabel.setText(RangeTexts.name(range, today));
        rangeDetailLabel.setText(rangeDetail);
        Nodes.setShown(rangeDetailLabel, !rangeDetail.isEmpty());
        nextRangeButton.setDisable(!range.canMoveForward(today));
        Nodes.setShown(todayButton, !range.contains(today));
    }

    private void showReport() {
        int tab = tabChoiceBar.selectedIndex();
        boolean isPeriodReport = tab <= SALES_TAB;
        int selectedSaleRow = salesListView.map(listView -> listView.getSelectionModel().getSelectedIndex()).orElse(0);
        Nodes.setShown(periodHBox, isPeriodReport);
        refreshRangeNavigation();
        Nodes.setShown(currentStateLabel, !isPeriodReport);
        salesListView = Optional.empty();
        try {
            List<Node> content;
            if (isPeriodReport) {
                SalesReport report = managers.reports().buildSalesReport(currentRange());
                content = buildSalesContent(tab, report, selectedSaleRow);
            } else if (tab == LOW_STOCK_TAB) {
                content = buildLowStock(managers.products().listProducts());
            } else {
                content = buildDebtors(managers.customers().listCustomers());
            }
            contentVBox.getChildren().setAll(content);
        } catch (OperationFailedException e) {
            workspace.reportFailure(LOAD_FAILED_MESSAGE, e);
        }
    }

    private List<Node> buildSalesContent(int tab, SalesReport report, int selectedSaleRow) {
        List<Node> content;
        if (tab == SUMMARY_TAB) {
            content = buildSummary(report);
        } else if (report.sales().isEmpty()) {
            content = List.of(note(NO_SALES));
        } else if (tab == TOP_PRODUCTS_TAB) {
            content = buildTopProducts(report.topProducts());
        } else {
            content = buildSales(report, selectedSaleRow);
        }
        return content;
    }

    private Label note(String text) {
        return Nodes.wrapping(text, T16, MEDIUM, INK2, REPORT_NOTE);
    }

    private List<Node> buildSummary(SalesReport report) {
        List<Node> content = new ArrayList<>();
        long soldCents = report.soldCents();
        int saleCount = report.sales().size();
        content.add(Nodes.row(
                KPI_ROW,
                new StatTile(SOLD, Formats.money(soldCents), Formats.count(saleCount, SALE_SINGULAR, SALE_PLURAL)),
                buildProfitTile(report),
                new StatTile(
                        AVERAGE_SALE, saleCount > 0 ? Formats.money(report.averageSaleCents()) : NO_AVERAGE, PER_CUSTOMER),
                new StatTile(CREDIT, Formats.money(report.creditCents()), OF_SOLD)));
        content.add(buildChart(report));
        String houseUse = report.houseUse().useCount() > 0
                ? String.format(
                        HOUSE_USE_COST,
                        Formats.money(report.houseUse().costCents()),
                        Formats.count(report.houseUse().useCount(), TIME_SINGULAR, TIME_PLURAL))
                : NO_HOUSE_USE;
        content.add(Nodes.row(
                REPORT_CARD_HOUSE_USE,
                Nodes.icon(Icon.BOX, NOTE_ICON_SIZE),
                Nodes.label(HOUSE_USE, T16, BOLD),
                Nodes.growing(Nodes.wrapping(houseUse, T16, MEDIUM))));
        if (report.sales().isEmpty()) {
            content.add(note(NO_SALES));
        }
        return content;
    }

    private StatTile buildProfitTile(SalesReport report) {
        String note = NOTHING;
        if (report.isProfitPartial()) {
            note = String.format(PROFIT_WITHOUT_COST, Formats.money(report.uncostedCents()));
        } else if (report.costedCents() > 0) {
            note = String.format(PROFIT_SHARE, Amounts.percentOf(report.profitCents(), report.costedCents()));
        }
        return new StatTile(
                report.isProfitPartial() ? PROFIT_PARTIAL : PROFIT, Formats.money(report.profitCents()), note);
    }

    private Node buildChart(SalesReport report) {
        List<SalesBucket> buckets = report.buckets();
        long highestCents = buckets.stream().mapToLong(SalesBucket::cents).max().orElse(0);
        boolean hasLabelOnEveryBar = buckets.size() <= MAX_LABELED_BARS;
        BucketSize bucketSize = report.bucketSize();
        HBox bars = Nodes.row(CHART_BARS);
        for (SalesBucket bucket : buckets) {
            boolean isHighest = bucket.cents() == highestCents && highestCents > 0;
            Region bar = new Region();
            bar.getStyleClass().add(isHighest ? CHART_BAR_HIGHEST : CHART_BAR);
            double barShare = highestCents == 0 ? 0 : MAX_BAR_SHARE * bucket.cents() / highestCents;
            double minBarHeight = bucket.cents() > 0 ? MIN_BAR_HEIGHT : 0;
            bar.prefHeightProperty().bind(Bindings.max(minBarHeight, bars.heightProperty().multiply(barShare)));
            bar.setMinHeight(Region.USE_PREF_SIZE);
            bar.setMaxHeight(Region.USE_PREF_SIZE);
            String value = bucket.cents() > 0 && (hasLabelOnEveryBar || isHighest)
                    ? Formats.wholeMoney(bucket.cents())
                    : NOTHING;
            bars.getChildren().add(Nodes.growing(Nodes.column(
                    CHART_COLUMN,
                    Nodes.label(value, T12, MONO, SEMIBOLD, INK2),
                    bar,
                    Nodes.label(bucketLabel(bucket, report), T13, SEMIBOLD, INK2, CHART_LABEL))));
        }
        return Nodes.column(
                REPORT_CARD, Nodes.label(chartTitle(bucketSize), T15, BOLD, INK2), bars);
    }

    private String bucketLabel(SalesBucket bucket, SalesReport report) {
        String label;
        LocalDate day = bucket.start().toLocalDate();
        BucketSize bucketSize = report.bucketSize();
        if (bucketSize == BucketSize.HOUR) {
            label = String.valueOf(bucket.start().getHour());
        } else if (bucketSize == BucketSize.MONTH) {
            label = DateLabels.shortMonth(day);
        } else if (report.range().dayCount() <= MAX_WEEKDAY_BARS) {
            label = DateLabels.weekday(day);
        } else {
            label = String.valueOf(day.getDayOfMonth());
        }
        return label;
    }

    private String chartTitle(BucketSize bucketSize) {
        String title;
        switch (bucketSize) {
            case HOUR -> title = SOLD_BY_HOUR;
            case DAY -> title = SOLD_BY_DAY;
            default -> title = SOLD_BY_MONTH;
        }
        return title;
    }

    private List<Node> buildTopProducts(List<TopProduct> topProducts) {
        long highestCents = topProducts.getFirst().amountCents();
        ListView<TopProduct> listView = new ListView<>();
        ListViews.install(listView, (product, state) -> buildTopProductRow(product, state, highestCents));
        listView.getItems().setAll(topProducts);
        listView.getStyleClass().add(PLAIN_LIST);
        return List.of(listCard(
                Nodes.row(
                        LIST_HEADER,
                        Nodes.label(NUMBER_HEADER, HEADER_NUMBER),
                        Nodes.label(NOTHING, HEADER_PHOTO),
                        Nodes.growing(Nodes.label(PRODUCT_HEADER)),
                        Nodes.label(QUANTITY_HEADER, TOP_QUANTITY),
                        Nodes.label(SOLD_HEADER, TOP_SOLD),
                        Nodes.label(PROFIT_HEADER, TOP_PROFIT)),
                listView));
    }

    private Node buildTopProductRow(TopProduct product, RowState state, long highestCents) {
        Region share = new Region();
        share.getStyleClass().add(SHARE_BAR_FILL);
        share.setPrefWidth(highestCents == 0 ? 0 : SHARE_BAR_WIDTH * product.amountCents() / highestCents);
        share.setMaxWidth(Region.USE_PREF_SIZE);
        HBox shareBar = Nodes.row(SHARE_BAR, share);
        shareBar.setMaxWidth(SHARE_BAR_WIDTH);
        return Nodes.row(
                LIST_ROW,
                Nodes.row(ROW_MARKER, Nodes.label(String.valueOf(state.number()), ROW_NUMBER)),
                PhotoView.of(workspace.photos().find(product.imageFile()), ROW_PHOTO_SIZE),
                Nodes.growing(Nodes.column(ROW_MAIN, Nodes.label(product.name(), T18, BOLD), shareBar)),
                Nodes.label(Formats.quantity(product.saleUnit(), product.quantityMilli()), T17, MONO, BOLD, TOP_QUANTITY),
                Nodes.label(Formats.money(product.amountCents()), T18, MONO, BOLD, TOP_SOLD),
                Nodes.label(
                        product.hasKnownProfit() ? Formats.money(product.profitCents()) : PROFIT_UNKNOWN,
                        T16, MONO, SEMIBOLD, INK2, TOP_PROFIT));
    }

    private List<Node> buildSales(SalesReport report, int selectedRow) {
        boolean isMultiDay = !report.range().isSingleDay();
        ListView<SaleDTO> listView = new ListView<>();
        ListViews.install(listView, (sale, state) -> buildSaleRow(sale, state, isMultiDay));
        ListViews.show(listView, report.sales().stream().limit(MAX_SHOWN_SALES).toList(), selectedRow);
        salesListView = Optional.of(listView);
        return List.of(
                listCard(
                        Nodes.row(
                                LIST_HEADER,
                                Nodes.label(NUMBER_HEADER, HEADER_NUMBER),
                                Nodes.label(isMultiDay ? DAY_AND_TIME_HEADER : TIME_HEADER, isMultiDay ? SALE_DAY : SALE_TIME),
                                Nodes.growing(Nodes.label(ARTICLES_HEADER)),
                                Nodes.label(TOTAL_HEADER, SALE_TOTAL)),
                        listView),
                Nodes.row(REPORT_NOTE_ROW, Nodes.label(ENTER, KEYCAP), note(SEE_DETAIL)));
    }

    private Node buildSaleRow(SaleDTO sale, RowState state, boolean isMultiDay) {
        Node marker = state.isSelected()
                ? Nodes.icon(Icon.ARROW_RIGHT, MARKER_SIZE, ACCENT_ICON)
                : Nodes.label(String.valueOf(state.number()), ROW_NUMBER);
        List<String> names = sale.lines().stream().map(SaleLineDTO::productName).toList();
        String shownNames = String.join(NAME_SEPARATOR, names.stream().limit(MAX_NAMED_ARTICLES).toList())
                + (names.size() > MAX_NAMED_ARTICLES
                        ? String.format(MORE_ARTICLES, names.size() - MAX_NAMED_ARTICLES)
                        : NOTHING);
        long returnedCents = SaleFigures.returnedCents(sale);
        String detail = Formats.count(names.size(), ARTICLE_SINGULAR, ARTICLE_PLURAL)
                + (sale.hasCredit()
                        ? String.format(ON_CREDIT_TO, sale.customerName(), Formats.money(sale.creditCents()))
                        : NOTHING);
        HBox detailRow = Nodes.row(SALE_DETAIL, Nodes.label(detail, T15, MEDIUM, INK2));
        if (returnedCents > 0) {
            detailRow.getChildren().add(
                    Nodes.label(String.format(RETURNED, Formats.money(returnedCents)), T15, BOLD, WARNING_INK));
        }
        String when = isMultiDay
                ? DateLabels.dayAndTime(sale.soldAt(), workspace.today())
                : DateLabels.time(sale.soldAt());
        HBox row = Nodes.row(
                LIST_ROW,
                Nodes.row(ROW_MARKER, marker),
                Nodes.label(when, T16, MONO, SEMIBOLD, INK2, isMultiDay ? SALE_DAY : SALE_TIME),
                Nodes.growing(Nodes.column(ROW_MAIN, Nodes.label(shownNames, T17, BOLD), detailRow)),
                Nodes.label(Formats.money(sale.totalCents()), T19, MONO, BOLD, SALE_TOTAL));
        if (state.isSelected()) {
            row.setOnMouseClicked(_ -> showSale(sale));
        }
        return row;
    }

    private void showSale(SaleDTO sale) {
        Optional<SaleDetailDialogController> detailDialog = workspace.openDialog(SaleDetailDialogController.VIEW);
        detailDialog.ifPresent(dialog -> dialog.open(SaleDetailRequest.forReport(sale.id())));
    }

    private List<Node> buildLowStock(List<ProductDTO> products) {
        List<ProductDTO> lowProducts = ProductSearch.filter(products, ProductFilter.LOW_STOCK, NOTHING).stream()
                .sorted(Comparator.comparingLong(product -> product.stockMilli() - product.minimumStockMilli()))
                .toList();
        List<Node> content;
        if (lowProducts.isEmpty()) {
            content = List.of(note(NO_LOW_STOCK));
        } else {
            ListView<ProductDTO> listView = new ListView<>();
            ListViews.install(listView, (product, _) -> buildLowStockRow(product));
            listView.getItems().setAll(lowProducts);
            listView.getStyleClass().add(PLAIN_LIST);
            content = List.of(
                    listCard(
                            Nodes.row(
                                    LIST_HEADER,
                                    Nodes.label(NOTHING, HEADER_PHOTO),
                                    Nodes.growing(Nodes.label(PRODUCT_HEADER)),
                                    Nodes.label(SUPPLIER_HEADER, LOW_SUPPLIER),
                                    Nodes.label(STOCK_HEADER, LOW_STOCK),
                                    Nodes.label(MINIMUM_HEADER, LOW_STOCK)),
                            listView),
                    note(String.format(
                            RESTOCK_NOTE,
                            keycap(ShortcutAction.OPEN_PRODUCTS),
                            keycap(ShortcutAction.RECEIVE_PURCHASE))));
        }
        return content;
    }

    private Node buildLowStockRow(ProductDTO product) {
        Label chip = Nodes.label(product.isOutOfStock() ? CHIP_OUT : CHIP_LOW, CHIP);
        chip.setGraphic(Nodes.icon(Icon.WARNING, CHIP_ICON_SIZE, WARNING_ICON));
        return Nodes.row(
                LIST_ROW,
                PhotoView.of(workspace.photos().find(product.imageFile()), ROW_PHOTO_SIZE),
                Nodes.growing(Nodes.column(ROW_MAIN, Nodes.label(product.name(), T18, BOLD), chip)),
                Nodes.label(
                        product.supplierName().isEmpty() ? NO_SUPPLIER : product.supplierName(),
                        T15, MEDIUM, INK2, LOW_SUPPLIER),
                Nodes.label(
                        Formats.quantity(product.saleUnit(), product.stockMilli()),
                        T19, MONO, BOLD, WARNING_INK, LOW_STOCK),
                Nodes.label(
                        Formats.quantity(product.saleUnit(), product.minimumStockMilli()),
                        T17, MONO, SEMIBOLD, INK2, LOW_STOCK));
    }

    private List<Node> buildDebtors(List<CustomerDTO> customers) {
        List<CustomerDTO> debtors = CustomerManager.debtors(customers);
        List<Node> content;
        if (debtors.isEmpty()) {
            content = List.of(note(NOBODY_OWES));
        } else {
            CustomerDTO biggestDebtor = debtors.getFirst();
            ListView<CustomerDTO> listView = new ListView<>();
            ListViews.install(listView, (customer, _) -> buildDebtorRow(customer));
            listView.getItems().setAll(debtors);
            listView.getStyleClass().add(PLAIN_LIST);
            content = List.of(
                    Nodes.row(
                            KPI_ROW,
                            new StatTile(
                                    TOTAL_DEBT,
                                    Formats.money(debtors.stream().mapToLong(CustomerDTO::debtCents).sum()),
                                    Formats.count(debtors.size(), CUSTOMER_SINGULAR, CUSTOMER_PLURAL)),
                            new StatTile(BIGGEST_DEBTOR, biggestDebtor.name(), Formats.money(biggestDebtor.debtCents()))),
                    listCard(
                            Nodes.row(
                                    LIST_HEADER,
                                    Nodes.label(NOTHING, HEADER_PHOTO),
                                    Nodes.growing(Nodes.label(CUSTOMER_HEADER)),
                                    Nodes.label(DEBT_HEADER, ROW_DEBT)),
                            listView),
                    note(DEBTOR_NOTE));
        }
        return content;
    }

    private Node buildDebtorRow(CustomerDTO customer) {
        HBox row = Nodes.row(
                LIST_ROW_CLICKABLE,
                CustomerTexts.avatar(customer.name()),
                Nodes.growing(Nodes.column(
                        ROW_MAIN,
                        Nodes.label(customer.name(), T18, BOLD),
                        Nodes.label(CustomerTexts.lastCreditSale(customer, workspace.today()), T15, MEDIUM, INK2))),
                Nodes.label(Formats.money(customer.debtCents()), T20, MONO, BOLD, ROW_DEBT));
        row.setOnMouseClicked(_ -> workspace.openCustomerAccount(customer.id()));
        return row;
    }

    private Node listCard(Node header, ListView<?> listView) {
        return Nodes.growing(Nodes.column(LIST_CARD, header, Nodes.growing(listView)));
    }

    private String keycap(ShortcutAction action) {
        return Keycaps.of(managers.shortcuts().current().keyOf(action));
    }
}
