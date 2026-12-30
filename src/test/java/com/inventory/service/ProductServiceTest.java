package com.inventory.service;

import com.inventory.dto.ProductRequest;
import com.inventory.dto.ProductResponse;
import com.inventory.entity.Product;
import com.inventory.exception.DuplicateSkuException;
import com.inventory.exception.InvalidProductException;
import com.inventory.exception.ProductNotFoundException;
import com.inventory.repository.ProductRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void createProductNormalizesFieldsAndSavesProduct() {
        ProductRequest request = new ProductRequest(
                "  Thermal Printer  ",
                "   ",
                " prt-100 ",
                new BigDecimal("149.5"),
                20,
                5
        );

        when(productRepository.existsBySku("PRT-100")).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product p = invocation.getArgument(0);
            p.setId(1L);
            p.setCreatedAt(Instant.parse("2026-12-30T09:00:00Z"));
            p.setUpdatedAt(Instant.parse("2026-12-30T09:00:00Z"));
            return p;
        });

        ProductResponse response = productService.createProduct(request);

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository).save(captor.capture());
        Product saved = captor.getValue();

        assertEquals("Thermal Printer", saved.getName());
        assertNull(saved.getDescription());
        assertEquals("PRT-100", saved.getSku());
        assertEquals(new BigDecimal("149.50"), saved.getPrice());
        assertEquals(1L, response.id());
        assertFalse(response.lowStock());
    }

    @Test
    void createProductThrowsDuplicateSkuException() {
        ProductRequest request = new ProductRequest(
                "Scanner",
                "Barcode scanner",
                "scn-01",
                new BigDecimal("75.00"),
                10,
                2
        );
        when(productRepository.existsBySku("SCN-01")).thenReturn(true);

        assertThrows(DuplicateSkuException.class, () -> productService.createProduct(request));
    }

    @Test
    void createProductThrowsInvalidProductExceptionForNegativePrice() {
        ProductRequest request = new ProductRequest(
                "Scanner",
                "Barcode scanner",
                "SCN-01",
                new BigDecimal("-1.00"),
                10,
                2
        );

        assertThrows(InvalidProductException.class, () -> productService.createProduct(request));
    }

    @Test
    void createProductThrowsInvalidProductExceptionForTooManyDecimalPlaces() {
        ProductRequest request = new ProductRequest(
                "Scanner",
                "Barcode scanner",
                "SCN-01",
                new BigDecimal("10.999"),
                10,
                2
        );

        assertThrows(InvalidProductException.class, () -> productService.createProduct(request));
    }

    @Test
    void getAllProductsReturnsSortedList() {
        Product p = buildProduct(1L, "Label Roll", "LBL-01", new BigDecimal("12.00"), 3, 10);
        when(productRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))).thenReturn(List.of(p));

        List<ProductResponse> products = productService.getAllProducts();

        assertEquals(1, products.size());
        assertEquals("LBL-01", products.get(0).sku());
        assertTrue(products.get(0).lowStock());
    }

    @Test
    void getProductByIdThrowsNotFoundWhenMissing() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> productService.getProductById(99L));
    }

    @Test
    void getProductByIdThrowsInvalidProductExceptionForNonPositiveId() {
        assertThrows(InvalidProductException.class, () -> productService.getProductById(0L));
    }

    @Test
    void updateProductUpdatesExistingProduct() {
        Product existing = buildProduct(1L, "Old Name", "SKU-1", new BigDecimal("10.00"), 5, 5);
        ProductRequest request = new ProductRequest(
                "New Name",
                "Updated description",
                "sku-1",
                new BigDecimal("15.25"),
                2,
                5
        );

        when(productRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(productRepository.existsBySkuAndIdNot("SKU-1", 1L)).thenReturn(false);
        when(productRepository.save(existing)).thenReturn(existing);

        ProductResponse response = productService.updateProduct(1L, request);

        assertEquals("New Name", response.name());
        assertEquals("Updated description", response.description());
        assertEquals(new BigDecimal("15.25"), response.price());
        assertEquals(2, response.quantity());
        assertTrue(response.lowStock());
    }

    @Test
    void updateProductThrowsDuplicateSkuWhenUsedByAnotherProduct() {
        Product existing = buildProduct(1L, "Item A", "SKU-1", new BigDecimal("10.00"), 5, 2);
        ProductRequest request = new ProductRequest(
                "Item A",
                null,
                "sku-2",
                new BigDecimal("10.00"),
                5,
                2
        );

        when(productRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(productRepository.existsBySkuAndIdNot("SKU-2", 1L)).thenReturn(true);

        assertThrows(DuplicateSkuException.class, () -> productService.updateProduct(1L, request));
    }

    @Test
    void deleteProductDeletesWhenFound() {
        Product existing = buildProduct(1L, "Item A", "SKU-1", new BigDecimal("10.00"), 5, 2);
        when(productRepository.findById(1L)).thenReturn(Optional.of(existing));

        productService.deleteProduct(1L);

        verify(productRepository).delete(existing);
    }

    @Test
    void getLowStockProductsReturnsRepositoryResults() {
        Product lowStock = buildProduct(2L, "Thermal Tape", "TAPE-01", new BigDecimal("8.50"), 1, 5);
        when(productRepository.findLowStockProducts()).thenReturn(List.of(lowStock));

        List<ProductResponse> result = productService.getLowStockProducts();

        assertEquals(1, result.size());
        assertEquals("TAPE-01", result.get(0).sku());
        assertTrue(result.get(0).lowStock());
    }

    private Product buildProduct(
            Long id,
            String name,
            String sku,
            BigDecimal price,
            Integer quantity,
            Integer minStock
    ) {
        Product product = new Product(name, null, sku, price, quantity, minStock);
        product.setId(id);
        product.setCreatedAt(Instant.parse("2026-12-30T09:00:00Z"));
        product.setUpdatedAt(Instant.parse("2026-12-30T09:00:00Z"));
        return product;
    }
}
