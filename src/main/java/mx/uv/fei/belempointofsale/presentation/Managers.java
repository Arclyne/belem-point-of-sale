package mx.uv.fei.belempointofsale.presentation;

import mx.uv.fei.belempointofsale.logic.backup.BackupManager;
import mx.uv.fei.belempointofsale.logic.cash.CashManager;
import mx.uv.fei.belempointofsale.logic.customer.CustomerManager;
import mx.uv.fei.belempointofsale.logic.product.ProductManager;
import mx.uv.fei.belempointofsale.logic.product.PurchaseManager;
import mx.uv.fei.belempointofsale.logic.productimport.ImportTemplateWriter;
import mx.uv.fei.belempointofsale.logic.productimport.ProductImportManager;
import mx.uv.fei.belempointofsale.logic.report.ReportManager;
import mx.uv.fei.belempointofsale.logic.sale.HouseUseManager;
import mx.uv.fei.belempointofsale.logic.sale.ReturnManager;
import mx.uv.fei.belempointofsale.logic.sale.SaleManager;
import mx.uv.fei.belempointofsale.logic.setting.DisplaySettingsManager;
import mx.uv.fei.belempointofsale.logic.shortcut.ShortcutManager;


public record Managers(
        DisplaySettingsManager displaySettings,
        ProductManager products,
        ProductImportManager productImport,
        ImportTemplateWriter importTemplate,
        PurchaseManager purchases,
        CustomerManager customers,
        SaleManager sales,
        HouseUseManager houseUse,
        ReturnManager returns,
        CashManager cash,
        ReportManager reports,
        BackupManager backups,
        ShortcutManager shortcuts) {
}
