package com.inventory.service;

import com.inventory.dto.ProductRequest;
import com.inventory.dto.ProductResponse;
import com.inventory.entity.Product;
import com.inventory.exception.DuplicateSkuException;
import com.inventory.exception.InvalidProductException;
import com.inventory.exception.ProductNotFoundException;
import com.inventory.repository.ProductRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        ValidatedProductData data = validateAndNormalize(request);

        if (productRepository.existsBySku(data.sku())) {
            throw new DuplicateSkuException(data.sku());
        }

        Product product = new Product(
                data.name(),
                data.description(),
                data.sku(),
                data.price(),
                data.quantity(),
                data.minimumStockLevel()
        );

        Product saved = productRepository.save(product);
        return ProductResponse.from(saved);
    }

    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(ProductResponse::from)
                .toList();
    }

    public ProductResponse getProductById(Long id) {
        Product product = findProductOrThrow(id);
        return ProductResponse.from(product);
    }

    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product existing = findProductOrThrow(id);
        ValidatedProductData data = validateAndNormalize(request);

        if (productRepository.existsBySkuAndIdNot(data.sku(), id)) {
            throw new DuplicateSkuException(data.sku());
        }

        existing.setName(data.name());
        existing.setDescription(data.description());
        existing.setSku(data.sku());
        existing.setPrice(data.price());
        existing.setQuantity(data.quantity());
        existing.setMinimumStockLevel(data.minimumStockLevel());

        Product updated = productRepository.save(existing);
        return ProductResponse.from(updated);
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product existing = findProductOrThrow(id);
        productRepository.delete(existing);
    }

    public List<ProductResponse> getLowStockProducts() {
        return productRepository.findLowStockProducts()
                .stream()
                .map(ProductResponse::from)
                .toList();
    }

    private Product findProductOrThrow(Long id) {
        if (id == null || id <= 0) {
            throw new InvalidProductException("Product id must be a positive number");
        }
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    private ValidatedProductData validateAndNormalize(ProductRequest request) {
        if (request == null) {
            throw new InvalidProductException("Product details are required");
        }

        if (request.name() == null || request.name().isBlank()) {
            throw new InvalidProductException("Product name is required");
        }
        String normalizedName = request.name().trim();

        String normalizedDescription = null;
        if (request.description() != null && !request.description().isBlank()) {
            normalizedDescription = request.description().trim();
        }

        if (request.sku() == null || request.sku().isBlank()) {
            throw new InvalidProductException("SKU is required");
        }
        String normalizedSku = request.sku().trim().toUpperCase(Locale.ROOT);

        if (request.price() == null) {
            throw new InvalidProductException("Price is required");
        }
        if (request.price().compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidProductException("Price cannot be negative");
        }
        BigDecimal strippedPrice = request.price().stripTrailingZeros();
        if (strippedPrice.scale() > 2) {
            throw new InvalidProductException("Price must have at most 2 decimal places");
        }
        BigDecimal normalizedPrice = strippedPrice.setScale(2, RoundingMode.UNNECESSARY);

        if (request.quantity() == null || request.quantity() < 0) {
            throw new InvalidProductException("Quantity cannot be negative");
        }

        if (request.minimumStockLevel() == null || request.minimumStockLevel() < 0) {
            throw new InvalidProductException("Minimum stock level cannot be negative");
        }

        return new ValidatedProductData(
                normalizedName,
                normalizedDescription,
                normalizedSku,
                normalizedPrice,
                request.quantity(),
                request.minimumStockLevel()
        );
    }

    private record ValidatedProductData(
            String name,
            String description,
            String sku,
            BigDecimal price,
            Integer quantity,
            Integer minimumStockLevel
    ) {
    }
}
