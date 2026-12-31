package com.inventory.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventory.dto.SupplierRequest;
import com.inventory.dto.SupplierResponse;
import com.inventory.exception.DuplicateSupplierEmailException;
import com.inventory.exception.SupplierNotFoundException;
import com.inventory.security.SecurityConfig;
import com.inventory.service.SupplierService;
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
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SupplierController.class)
@Import(SecurityConfig.class)
class SupplierControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private SupplierService supplierService;

    @Test
    void unauthenticatedRequestToSuppliersIsBlocked() throws Exception {
        mockMvc.perform(get("/api/suppliers"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser
    void createSupplierReturns201Created() throws Exception {
        SupplierRequest request = new SupplierRequest(
                "Acme Supply",
                "Jane Doe",
                "sales@acme.com",
                "+1 555-0100",
                "100 Supply Rd"
        );
        SupplierResponse response = sampleResponse(1L, "Acme Supply", "sales@acme.com");
        when(supplierService.createSupplier(any(SupplierRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/suppliers")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/suppliers/1")))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Acme Supply"))
                .andExpect(jsonPath("$.email").value("sales@acme.com"));
    }

    @Test
    @WithMockUser
    void createSupplierWithOptionalEmailOmittedReturns201Created() throws Exception {
        SupplierRequest request = new SupplierRequest(
                "Local Paper Co",
                "Sam Lee",
                null,
                "555-0199",
                "42 Oak St"
        );
        SupplierResponse response = sampleResponse(2L, "Local Paper Co", null);
        when(supplierService.createSupplier(any(SupplierRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/suppliers")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/suppliers/2")))
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.name").value("Local Paper Co"))
                .andExpect(jsonPath("$.email").value(nullValue()));
    }

    @Test
    @WithMockUser
    void createSupplierReturns400OnInvalidNameAndInvalidEmail() throws Exception {
        SupplierRequest invalidRequest = new SupplierRequest(
                "   ",
                "Jane Doe",
                "invalid-email",
                "555-0100",
                "100 Supply Rd"
        );

        mockMvc.perform(post("/api/suppliers")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.name").exists())
                .andExpect(jsonPath("$.validationErrors.email").exists());
    }

    @Test
    @WithMockUser
    void createSupplierReturns409OnDuplicateEmail() throws Exception {
        SupplierRequest request = new SupplierRequest(
                "Acme Supply",
                "Jane Doe",
                "sales@acme.com",
                "+1 555-0100",
                "100 Supply Rd"
        );
        when(supplierService.createSupplier(any(SupplierRequest.class)))
                .thenThrow(new DuplicateSupplierEmailException("sales@acme.com"));

        mockMvc.perform(post("/api/suppliers")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    @WithMockUser
    void getAllSuppliersReturns200() throws Exception {
        SupplierResponse response = sampleResponse(1L, "Acme Supply", "sales@acme.com");
        when(supplierService.getAllSuppliers()).thenReturn(List.of(response));

        mockMvc.perform(get("/api/suppliers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Acme Supply"));
    }

    @Test
    @WithMockUser
    void getSupplierByIdReturns200() throws Exception {
        SupplierResponse response = sampleResponse(1L, "Acme Supply", "sales@acme.com");
        when(supplierService.getSupplierById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/suppliers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Acme Supply"));
    }

    @Test
    @WithMockUser
    void getSupplierByIdReturns404WhenNotFound() throws Exception {
        when(supplierService.getSupplierById(99L)).thenThrow(new SupplierNotFoundException(99L));

        mockMvc.perform(get("/api/suppliers/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @WithMockUser
    void updateSupplierReturns200() throws Exception {
        SupplierRequest request = new SupplierRequest(
                "Updated Supply Co",
                "John Smith",
                "orders@updated.com",
                "555-0123",
                "200 Commerce Blvd"
        );
        SupplierResponse response = sampleResponse(1L, "Updated Supply Co", "orders@updated.com");
        when(supplierService.updateSupplier(eq(1L), any(SupplierRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/suppliers/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Supply Co"))
                .andExpect(jsonPath("$.email").value("orders@updated.com"));
    }

    @Test
    @WithMockUser
    void deleteSupplierReturns204NoContent() throws Exception {
        doNothing().when(supplierService).deleteSupplier(1L);

        mockMvc.perform(delete("/api/suppliers/1").with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser
    void deleteSupplierReturns404WhenNotFound() throws Exception {
        doThrow(new SupplierNotFoundException(99L)).when(supplierService).deleteSupplier(99L);

        mockMvc.perform(delete("/api/suppliers/99").with(csrf()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    private SupplierResponse sampleResponse(Long id, String name, String email) {
        return new SupplierResponse(
                id,
                name,
                "Jane Doe",
                email,
                "+1 555-0100",
                "100 Supply Rd",
                Instant.parse("2026-12-31T08:00:00Z"),
                Instant.parse("2026-12-31T08:00:00Z")
        );
    }
}
