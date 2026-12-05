package mx.uv.fei.belempointofsale.presentation;

import java.time.Clock;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import javafx.util.Callback;
import mx.uv.fei.belempointofsale.presentation.cash.CashCountDialogController;
import mx.uv.fei.belempointofsale.presentation.cash.CashHistoryDialogController;
import mx.uv.fei.belempointofsale.presentation.cash.CashSectionController;
import mx.uv.fei.belempointofsale.presentation.cash.CashWithdrawalDialogController;
import mx.uv.fei.belempointofsale.presentation.checkout.CheckoutSectionController;
import mx.uv.fei.belempointofsale.presentation.checkout.PaymentDialogController;
import mx.uv.fei.belempointofsale.presentation.checkout.WeighedDialogController;
import mx.uv.fei.belempointofsale.presentation.control.ProductPhotos;
import mx.uv.fei.belempointofsale.presentation.credit.CreditSectionController;
import mx.uv.fei.belempointofsale.presentation.credit.CustomerNameDialogController;
import mx.uv.fei.belempointofsale.presentation.credit.CustomerPaymentDialogController;
import mx.uv.fei.belempointofsale.presentation.dialog.ConfirmDialogController;
import mx.uv.fei.belempointofsale.presentation.dialog.MessageDialogController;
import mx.uv.fei.belempointofsale.presentation.products.ProductFormDialogController;
import mx.uv.fei.belempointofsale.presentation.products.ProductImportDialogController;
import mx.uv.fei.belempointofsale.presentation.products.ProductsSectionController;
import mx.uv.fei.belempointofsale.presentation.products.PurchaseDialogController;
import mx.uv.fei.belempointofsale.presentation.products.StockCountDialogController;
import mx.uv.fei.belempointofsale.presentation.reports.RangeDialogController;
import mx.uv.fei.belempointofsale.presentation.reports.ReportsSectionController;
import mx.uv.fei.belempointofsale.presentation.reports.ReturnDialogController;
import mx.uv.fei.belempointofsale.presentation.reports.SaleDetailDialogController;


public final class ControllerFactory implements Callback<Class<?>, Object> {

    private static final String UNKNOWN_CONTROLLER_MESSAGE = "No controller is registered for ";

    private final Map<Class<?>, Supplier<Object>> controllerSuppliers = new HashMap<>();
    private final ViewLoader viewLoader = new ViewLoader(this);

    public ControllerFactory(Managers managers, Clock clock) {
        Workspace workspace = new Workspace(viewLoader, new ProductPhotos(managers.products()), clock);
        register(MainWindowController.class, () -> new MainWindowController(managers, workspace));
        register(SettingsDialogController.class, () -> new SettingsDialogController(managers, workspace));
        register(ShortcutsDialogController.class, () -> new ShortcutsDialogController(managers, workspace));
        register(ConfirmDialogController.class, () -> new ConfirmDialogController(workspace));
        register(MessageDialogController.class, () -> new MessageDialogController(workspace));
        register(ProductsSectionController.class, () -> new ProductsSectionController(managers, workspace));
        register(ProductFormDialogController.class, () -> new ProductFormDialogController(managers, workspace));
        register(ProductImportDialogController.class, () -> new ProductImportDialogController(managers, workspace));
        register(StockCountDialogController.class, () -> new StockCountDialogController(managers, workspace));
        register(PurchaseDialogController.class, () -> new PurchaseDialogController(managers, workspace));
        register(CheckoutSectionController.class, () -> new CheckoutSectionController(managers, workspace));
        register(PaymentDialogController.class, () -> new PaymentDialogController(managers, workspace));
        register(WeighedDialogController.class, () -> new WeighedDialogController(workspace));
        register(CreditSectionController.class, () -> new CreditSectionController(managers, workspace));
        register(CustomerPaymentDialogController.class, () -> new CustomerPaymentDialogController(managers, workspace));
        register(CustomerNameDialogController.class, () -> new CustomerNameDialogController(managers, workspace));
        register(CashSectionController.class, () -> new CashSectionController(managers, workspace));
        register(CashCountDialogController.class, () -> new CashCountDialogController(managers, workspace));
        register(CashWithdrawalDialogController.class, () -> new CashWithdrawalDialogController(managers, workspace));
        register(CashHistoryDialogController.class, () -> new CashHistoryDialogController(managers, workspace));
        register(ReportsSectionController.class, () -> new ReportsSectionController(managers, workspace));
        register(SaleDetailDialogController.class, () -> new SaleDetailDialogController(managers, workspace));
        register(ReturnDialogController.class, () -> new ReturnDialogController(managers, workspace));
        register(RangeDialogController.class, () -> new RangeDialogController(workspace));
    }

    public ViewLoader viewLoader() {
        return viewLoader;
    }

    @Override
    public Object call(Class<?> controllerType) {
        Supplier<Object> controllerSupplier = controllerSuppliers.get(controllerType);
        if (controllerSupplier == null) {
            throw new IllegalStateException(UNKNOWN_CONTROLLER_MESSAGE + controllerType.getName());
        }
        return controllerSupplier.get();
    }

    private void register(Class<?> controllerType, Supplier<Object> controllerSupplier) {
        controllerSuppliers.put(controllerType, controllerSupplier);
    }
}
