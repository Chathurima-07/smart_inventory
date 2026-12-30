package com.inventory.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventory.dto.ProductRequest;
import com.inventory.dto.ProductResponse;
import com.inventory.exception.DuplicateSkuException;
import com.inventory.exception.ProductNotFoundException;
import com.inventory.security.SecurityConfig;
import com.inventory.service.ProductService;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@Import(SecurityConfig.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProductService productService;

    @Test
    void unauthenticatedRequestToProductsIsBlocked() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser
    void createProductReturns201Created() throws Exception {
        ProductRequest request = new ProductRequest(
                "Barcode Scanner",
                "USB handheld scanner",
                "SCN-100",
                new BigDecimal("89.99"),
                15,
                5
        );
        ProductResponse response = sampleResponse(1L, "Barcode Scanner", "SCN-100", new BigDecimal("89.99"), 15, 5);
        when(productService.createProduct(any(ProductRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/products")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/products/1")))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.sku").value("SCN-100"))
                .andExpect(jsonPath("$.lowStock").value(false));
    }

    @Test
    @WithMockUser
    void createProductReturns400OnValidationErrors() throws Exception {
        ProductRequest invalidRequest = new ProductRequest(
                "",
                null,
                "",
                new BigDecimal("-5.00"),
                -1,
                -2
        );

        mockMvc.perform(post("/api/products")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.name").exists())
                .andExpect(jsonPath("$.validationErrors.sku").exists())
                .andExpect(jsonPath("$.validationErrors.price").exists())
                .andExpect(jsonPath("$.validationErrors.quantity").exists())
                .andExpect(jsonPath("$.validationErrors.minimumStockLevel").exists());
    }

    @Test
    @WithMockUser
    void createProductReturns409OnDuplicateSku() throws Exception {
        ProductRequest request = new ProductRequest(
                "Barcode Scanner",
                "USB handheld scanner",
                "SCN-100",
                new BigDecimal("89.99"),
                15,
                5
        );
        when(productService.createProduct(any(ProductRequest.class)))
                .thenThrow(new DuplicateSkuException("SCN-100"));

        mockMvc.perform(post("/api/products")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    @WithMockUser
    void getAllProductsReturns200() throws Exception {
        ProductResponse response = sampleResponse(1L, "Label Roll", "LBL-01", new BigDecimal("12.50"), 20, 5);
        when(productService.getAllProducts()).thenReturn(List.of(response));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].sku").value("LBL-01"));
    }

    @Test
    @WithMockUser
    void getProductByIdReturns404WhenNotFound() throws Exception {
        when(productService.getProductById(99L)).thenThrow(new ProductNotFoundException(99L));

        mockMvc.perform(get("/api/products/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @WithMockUser
    void updateProductReturns200() throws Exception {
        ProductRequest request = new ProductRequest(
                "Updated Scanner",
                "Wireless scanner",
                "SCN-100",
                new BigDecimal("119.99"),
                3,
                5
        );
        ProductResponse response = sampleResponse(1L, "Updated Scanner", "SCN-100", new BigDecimal("119.99"), 3, 5);
        when(productService.updateProduct(eq(1L), any(ProductRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/products/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Scanner"))
                .andExpect(jsonPath("$.lowStock").value(true));
    }

    @Test
    @WithMockUser
    void deleteProductReturns204NoContent() throws Exception {
        doNothing().when(productService).deleteProduct(1L);

        mockMvc.perform(delete("/api/products/1").with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser
    void getLowStockProductsReturns200() throws Exception {
        ProductResponse lowStock = sampleResponse(2L, "Thermal Tape", "TAPE-01", new BigDecimal("8.50"), 1, 5);
        when(productService.getLowStockProducts()).thenReturn(List.of(lowStock));

        mockMvc.perform(get("/api/products/low-stock"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sku").value("TAPE-01"))
                .andExpect(jsonPath("$[0].lowStock").value(true));
    }

    private ProductResponse sampleResponse(
            Long id,
            String name,
            String sku,
            BigDecimal price,
            Integer quantity,
            Integer minStock
    ) {
        return new ProductResponse(
                id,
                name,
                "Sample description",
                sku,
                price,
                quantity,
                minStock,
                quantity < minStock,
                Instant.parse("2026-12-30T09:00:00Z"),
                Instant.parse("2026-12-30T09:00:00Z")
        );
    }
}
