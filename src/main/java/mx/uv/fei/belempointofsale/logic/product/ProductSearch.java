package mx.uv.fei.belempointofsale.logic.product;

import java.util.List;
import java.util.Optional;

import mx.uv.fei.belempointofsale.dto.ProductDTO;
import mx.uv.fei.belempointofsale.logic.text.SearchText;


public final class ProductSearch {

    private static final int MIN_NAME_QUERY_LENGTH = 2;

    private ProductSearch() {
    }

    public static List<ProductDTO> filter(List<ProductDTO> products, ProductFilter filter, String query) {
        String foldedQuery = SearchText.fold(query);
        return products.stream()
                .filter(filter::isMatchedBy)
                .filter(product -> foldedQuery.isEmpty() || isMatch(product, foldedQuery))
                .toList();
    }

    public static int count(List<ProductDTO> products, ProductFilter filter) {
        return (int) products.stream().filter(filter::isMatchedBy).count();
    }

    public static boolean isNameQuery(String query) {
        String foldedQuery = SearchText.fold(query);
        return foldedQuery.length() >= MIN_NAME_QUERY_LENGTH && SearchText.hasLetters(foldedQuery);
    }

    public static List<ProductDTO> findActiveByName(List<ProductDTO> products, String query, int limit) {
        String foldedQuery = SearchText.fold(query);
        return products.stream()
                .filter(ProductDTO::isActive)
                .filter(product -> SearchText.fold(product.name()).contains(foldedQuery))
                .limit(limit)
                .toList();
    }

    public static Optional<ProductDTO> findByBarcode(List<ProductDTO> products, String barcode) {
        return products.stream().filter(product -> product.barcode().equals(barcode)).findFirst();
    }

    public static Optional<ProductDTO> findById(List<ProductDTO> products, long productId) {
        return products.stream().filter(product -> product.id() == productId).findFirst();
    }

    public static List<String> categoryNames(List<ProductDTO> products) {
        return products.stream()
                .map(ProductDTO::categoryName)
                .filter(categoryName -> !categoryName.isEmpty())
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }

    public static List<String> suggestNames(List<String> names, String query, int limit) {
        String foldedQuery = SearchText.fold(query);
        return names.stream().filter(name -> SearchText.fold(name).contains(foldedQuery)).limit(limit).toList();
    }

    public static boolean hasName(List<String> names, String candidate) {
        String foldedCandidate = SearchText.fold(candidate);
        return names.stream().anyMatch(name -> SearchText.fold(name).equals(foldedCandidate));
    }

    private static boolean isMatch(ProductDTO product, String foldedQuery) {
        return SearchText.fold(product.name()).contains(foldedQuery)
                || product.barcode().contains(foldedQuery)
                || SearchText.fold(product.categoryName()).contains(foldedQuery)
                || SearchText.fold(product.supplierName()).contains(foldedQuery);
    }
}
