package com.inventory.service;

import com.inventory.dto.SupplierRequest;
import com.inventory.dto.SupplierResponse;
import com.inventory.entity.Supplier;
import com.inventory.exception.DuplicateSupplierEmailException;
import com.inventory.exception.InvalidSupplierException;
import com.inventory.exception.SupplierNotFoundException;
import com.inventory.repository.SupplierRepository;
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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SupplierServiceTest {

    @Mock
    private SupplierRepository supplierRepository;

    @InjectMocks
    private SupplierService supplierService;

    @Test
    void createSupplierNormalizesFieldsAndSavesSupplier() {
        SupplierRequest request = new SupplierRequest(
                "  Acme Industrial  ",
                "  Jane Doe  ",
                "  SALES@Acme.COM  ",
                "  +1 555-0100  ",
                "  100 Supply Rd  "
        );

        when(supplierRepository.existsByEmailIgnoreCase("sales@acme.com")).thenReturn(false);
        when(supplierRepository.save(any(Supplier.class))).thenAnswer(invocation -> {
            Supplier s = invocation.getArgument(0);
            s.setId(1L);
            s.setCreatedAt(Instant.parse("2026-12-31T08:00:00Z"));
            s.setUpdatedAt(Instant.parse("2026-12-31T08:00:00Z"));
            return s;
        });

        SupplierResponse response = supplierService.createSupplier(request);

        ArgumentCaptor<Supplier> captor = ArgumentCaptor.forClass(Supplier.class);
        verify(supplierRepository).save(captor.capture());
        Supplier saved = captor.getValue();

        assertEquals("Acme Industrial", saved.getName());
        assertEquals("Jane Doe", saved.getContactPerson());
        assertEquals("sales@acme.com", saved.getEmail());
        assertEquals("+1 555-0100", saved.getPhone());
        assertEquals("100 Supply Rd", saved.getAddress());
        assertEquals(1L, response.id());
        assertEquals("sales@acme.com", response.email());
    }

    @Test
    void createSupplierAllowsOptionalNullEmail() {
        SupplierRequest request = new SupplierRequest(
                "Local Paper Co",
                "Sam Lee",
                null,
                "555-0199",
                "42 Oak St"
        );

        when(supplierRepository.save(any(Supplier.class))).thenAnswer(invocation -> {
            Supplier s = invocation.getArgument(0);
            s.setId(2L);
            s.setCreatedAt(Instant.parse("2026-12-31T08:00:00Z"));
            s.setUpdatedAt(Instant.parse("2026-12-31T08:00:00Z"));
            return s;
        });

        SupplierResponse response = supplierService.createSupplier(request);

        verify(supplierRepository, never()).existsByEmailIgnoreCase(anyString());
        assertNull(response.email());
        assertEquals(2L, response.id());
    }

    @Test
    void createSupplierNormalizesBlankEmailToNull() {
        SupplierRequest request = new SupplierRequest(
                "No Email Supplier",
                "   ",
                "   ",
                "",
                "   "
        );

        when(supplierRepository.save(any(Supplier.class))).thenAnswer(invocation -> {
            Supplier s = invocation.getArgument(0);
            s.setId(3L);
            s.setCreatedAt(Instant.parse("2026-12-31T08:00:00Z"));
            s.setUpdatedAt(Instant.parse("2026-12-31T08:00:00Z"));
            return s;
        });

        SupplierResponse response = supplierService.createSupplier(request);

        verify(supplierRepository, never()).existsByEmailIgnoreCase(anyString());
        assertNull(response.contactPerson());
        assertNull(response.email());
        assertNull(response.phone());
        assertNull(response.address());
    }

    @Test
    void createSupplierThrowsDuplicateEmailException() {
        SupplierRequest request = new SupplierRequest(
                "Duplicate Co",
                null,
                "SALES@acme.com",
                null,
                null
        );
        when(supplierRepository.existsByEmailIgnoreCase("sales@acme.com")).thenReturn(true);

        assertThrows(DuplicateSupplierEmailException.class, () -> supplierService.createSupplier(request));
    }

    @Test
    void createSupplierThrowsInvalidSupplierExceptionForBlankName() {
        SupplierRequest request = new SupplierRequest(
                "   ",
                "Jane Doe",
                "jane@acme.com",
                null,
                null
        );

        assertThrows(InvalidSupplierException.class, () -> supplierService.createSupplier(request));
    }

    @Test
    void createSupplierThrowsInvalidSupplierExceptionForInvalidEmail() {
        SupplierRequest request = new SupplierRequest(
                "Acme",
                null,
                "not-an-email",
                null,
                null
        );

        assertThrows(InvalidSupplierException.class, () -> supplierService.createSupplier(request));
    }

    @Test
    void createSupplierThrowsInvalidSupplierExceptionForMissingDomainExtension() {
        SupplierRequest request = new SupplierRequest(
                "Acme",
                null,
                "user@localhost",
                null,
                null
        );

        assertThrows(InvalidSupplierException.class, () -> supplierService.createSupplier(request));
    }

    @Test
    void getAllSuppliersReturnsSortedList() {
        Supplier supplier = buildSupplier(1L, "Acme", "sales@acme.com");
        when(supplierRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))).thenReturn(List.of(supplier));

        List<SupplierResponse> result = supplierService.getAllSuppliers();

        assertEquals(1, result.size());
        assertEquals("Acme", result.get(0).name());
        assertEquals("sales@acme.com", result.get(0).email());
    }

    @Test
    void getSupplierByIdReturnsSupplier() {
        Supplier supplier = buildSupplier(1L, "Acme", "sales@acme.com");
        when(supplierRepository.findById(1L)).thenReturn(Optional.of(supplier));

        SupplierResponse response = supplierService.getSupplierById(1L);

        assertEquals(1L, response.id());
        assertEquals("Acme", response.name());
    }

    @Test
    void getSupplierByIdThrowsNotFoundWhenMissing() {
        when(supplierRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(SupplierNotFoundException.class, () -> supplierService.getSupplierById(99L));
    }

    @Test
    void getSupplierByIdThrowsInvalidSupplierExceptionForNonPositiveId() {
        assertThrows(InvalidSupplierException.class, () -> supplierService.getSupplierById(0L));
    }

    @Test
    void updateSupplierUpdatesExistingSupplier() {
        Supplier existing = buildSupplier(1L, "Old Supplier", "old@acme.com");
        SupplierRequest request = new SupplierRequest(
                "  New Supplier  ",
                "John Smith",
                "NEW@Acme.com",
                "555-0123",
                "200 Commerce Blvd"
        );

        when(supplierRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(supplierRepository.existsByEmailIgnoreCaseAndIdNot("new@acme.com", 1L)).thenReturn(false);
        when(supplierRepository.save(existing)).thenReturn(existing);

        SupplierResponse response = supplierService.updateSupplier(1L, request);

        assertEquals("New Supplier", response.name());
        assertEquals("John Smith", response.contactPerson());
        assertEquals("new@acme.com", response.email());
        assertEquals("555-0123", response.phone());
        assertEquals("200 Commerce Blvd", response.address());
    }

    @Test
    void updateSupplierThrowsDuplicateEmailWhenUsedByAnotherSupplier() {
        Supplier existing = buildSupplier(1L, "Supplier One", "one@acme.com");
        SupplierRequest request = new SupplierRequest(
                "Supplier One",
                null,
                "TWO@acme.com",
                null,
                null
        );

        when(supplierRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(supplierRepository.existsByEmailIgnoreCaseAndIdNot("two@acme.com", 1L)).thenReturn(true);

        assertThrows(DuplicateSupplierEmailException.class, () -> supplierService.updateSupplier(1L, request));
    }

    @Test
    void updateSupplierAllowsClearingOptionalEmail() {
        Supplier existing = buildSupplier(1L, "Supplier One", "one@acme.com");
        SupplierRequest request = new SupplierRequest(
                "Supplier One",
                null,
                null,
                null,
                null
        );

        when(supplierRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(supplierRepository.save(existing)).thenReturn(existing);

        SupplierResponse response = supplierService.updateSupplier(1L, request);

        verify(supplierRepository, never()).existsByEmailIgnoreCaseAndIdNot(anyString(), any());
        assertNull(response.email());
    }

    @Test
    void deleteSupplierDeletesWhenFound() {
        Supplier existing = buildSupplier(1L, "Supplier One", "one@acme.com");
        when(supplierRepository.findById(1L)).thenReturn(Optional.of(existing));

        supplierService.deleteSupplier(1L);

        verify(supplierRepository).delete(existing);
    }

    @Test
    void deleteSupplierThrowsNotFoundWhenMissing() {
        when(supplierRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(SupplierNotFoundException.class, () -> supplierService.deleteSupplier(99L));
    }

    private Supplier buildSupplier(Long id, String name, String email) {
        Supplier supplier = new Supplier(name, "Contact", email, "555-0100", "123 Main St");
        supplier.setId(id);
        supplier.setCreatedAt(Instant.parse("2026-12-31T08:00:00Z"));
        supplier.setUpdatedAt(Instant.parse("2026-12-31T08:00:00Z"));
        return supplier;
    }
}
