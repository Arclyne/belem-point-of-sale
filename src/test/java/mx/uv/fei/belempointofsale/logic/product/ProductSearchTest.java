package mx.uv.fei.belempointofsale.logic.product;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.dto.SaleUnit;
import org.junit.jupiter.api.Test;


class ProductSearchTest {

    private static final ProductDTO LEMON = new ProductDTO(
            1, "Limón", "7501055300075", SaleUnit.KILOGRAM, 3000, 2000, 5_000, 2_000, "Verduras", "", "", true);
    private static final ProductDTO LOW_BREAD = new ProductDTO(
            2, "Pan blanco", "", SaleUnit.PIECE, 5200, 4100, 1_000, 2_000, "Panadería", "Bimbo", "", true);
    private static final ProductDTO INACTIVE_SOAP = new ProductDTO(
            3, "Jabón Zote", "", SaleUnit.PIECE, 2300, 1700, 0, 3_000, "Limpieza", "", "", false);
    private static final List<ProductDTO> PRODUCTS = List.of(LEMON, LOW_BREAD, INACTIVE_SOAP);

    @Test
    void filter_AllWithoutQuery_ReturnsOnlyActiveProducts() {
        List<ProductDTO> shownProducts = ProductSearch.filter(PRODUCTS, ProductFilter.ALL, "");

        assertEquals(List.of(LEMON, LOW_BREAD), shownProducts);
    }

    @Test
    void filter_LowStock_ReturnsActiveProductsAtOrBelowMinimum() {
        List<ProductDTO> shownProducts = ProductSearch.filter(PRODUCTS, ProductFilter.LOW_STOCK, "");

        assertEquals(List.of(LOW_BREAD), shownProducts);
    }

    @Test
    void filter_Inactive_ReturnsOnlyInactiveProducts() {
        List<ProductDTO> shownProducts = ProductSearch.filter(PRODUCTS, ProductFilter.INACTIVE, "");

        assertEquals(List.of(INACTIVE_SOAP), shownProducts);
    }

    @Test
    void filter_QueryWithoutAccent_MatchesAccentedName() {
        List<ProductDTO> shownProducts = ProductSearch.filter(PRODUCTS, ProductFilter.ALL, "limon");

        assertEquals(List.of(LEMON), shownProducts);
    }

    @Test
    void filter_QueryIsSupplierName_MatchesItsProducts() {
        List<ProductDTO> shownProducts = ProductSearch.filter(PRODUCTS, ProductFilter.ALL, "bimbo");

        assertEquals(List.of(LOW_BREAD), shownProducts);
    }

    @Test
    void count_Inactive_CountsInactiveProducts() {
        int inactiveCount = ProductSearch.count(PRODUCTS, ProductFilter.INACTIVE);

        assertEquals(1, inactiveCount);
    }

    @Test
    void isNameQuery_OnlyDigits_ReturnsFalse() {
        assertFalse(ProductSearch.isNameQuery("7501"));
    }

    @Test
    void isNameQuery_TwoLetters_ReturnsTrue() {
        assertTrue(ProductSearch.isNameQuery("pa"));
    }

    @Test
    void findActiveByName_NameOfInactiveProduct_ReturnsNothing() {
        List<ProductDTO> matches = ProductSearch.findActiveByName(PRODUCTS, "jabon", 5);

        assertTrue(matches.isEmpty());
    }

    @Test
    void findByBarcode_KnownCode_ReturnsItsProduct() {
        assertEquals(LEMON, ProductSearch.findByBarcode(PRODUCTS, "7501055300075").orElseThrow());
    }

    @Test
    void categoryNames_SeveralProducts_ReturnsSortedDistinctNames() {
        List<String> categoryNames = ProductSearch.categoryNames(PRODUCTS);

        assertEquals(List.of("Limpieza", "Panadería", "Verduras"), categoryNames);
    }
}
