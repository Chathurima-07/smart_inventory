package com.inventory.service;

import com.inventory.dto.SupplierRequest;
import com.inventory.dto.SupplierResponse;
import com.inventory.entity.Supplier;
import com.inventory.exception.DuplicateSupplierEmailException;
import com.inventory.exception.InvalidSupplierException;
import com.inventory.exception.SupplierNotFoundException;
import com.inventory.repository.SupplierRepository;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class SupplierService {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    private final SupplierRepository supplierRepository;

    public SupplierService(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    @Transactional
    public SupplierResponse createSupplier(SupplierRequest request) {
        ValidatedSupplierData data = validateAndNormalize(request);

        if (data.email() != null && supplierRepository.existsByEmailIgnoreCase(data.email())) {
            throw new DuplicateSupplierEmailException(data.email());
        }

        Supplier supplier = new Supplier(
                data.name(),
                data.contactPerson(),
                data.email(),
                data.phone(),
                data.address()
        );

        Supplier saved = supplierRepository.save(supplier);
        return SupplierResponse.from(saved);
    }

    public List<SupplierResponse> getAllSuppliers() {
        return supplierRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(SupplierResponse::from)
                .toList();
    }

    public SupplierResponse getSupplierById(Long id) {
        Supplier supplier = findSupplierOrThrow(id);
        return SupplierResponse.from(supplier);
    }

    @Transactional
    public SupplierResponse updateSupplier(Long id, SupplierRequest request) {
        Supplier existing = findSupplierOrThrow(id);
        ValidatedSupplierData data = validateAndNormalize(request);

        if (data.email() != null && supplierRepository.existsByEmailIgnoreCaseAndIdNot(data.email(), id)) {
            throw new DuplicateSupplierEmailException(data.email());
        }

        existing.setName(data.name());
        existing.setContactPerson(data.contactPerson());
        existing.setEmail(data.email());
        existing.setPhone(data.phone());
        existing.setAddress(data.address());

        Supplier updated = supplierRepository.save(existing);
        return SupplierResponse.from(updated);
    }

    @Transactional
    public void deleteSupplier(Long id) {
        Supplier existing = findSupplierOrThrow(id);
        supplierRepository.delete(existing);
    }

    private Supplier findSupplierOrThrow(Long id) {
        if (id == null || id <= 0) {
            throw new InvalidSupplierException("Supplier id must be a positive number");
        }
        return supplierRepository.findById(id)
                .orElseThrow(() -> new SupplierNotFoundException(id));
    }

    private ValidatedSupplierData validateAndNormalize(SupplierRequest request) {
        if (request == null) {
            throw new InvalidSupplierException("Supplier details are required");
        }

        if (request.name() == null || request.name().isBlank()) {
            throw new InvalidSupplierException("Supplier name is required");
        }
        String normalizedName = request.name().trim();
        if (normalizedName.length() > 150) {
            throw new InvalidSupplierException("Supplier name must not exceed 150 characters");
        }

        String normalizedContactPerson = normalizeOptional(request.contactPerson());
        if (normalizedContactPerson != null && normalizedContactPerson.length() > 150) {
            throw new InvalidSupplierException("Contact person must not exceed 150 characters");
        }

        String normalizedEmail = normalizeOptional(request.email());
        if (normalizedEmail != null) {
            normalizedEmail = normalizedEmail.toLowerCase(Locale.ROOT);
            if (normalizedEmail.length() > 255) {
                throw new InvalidSupplierException("Email must not exceed 255 characters");
            }
            if (!EMAIL_PATTERN.matcher(normalizedEmail).matches()) {
                throw new InvalidSupplierException("Email format is invalid");
            }
        }

        String normalizedPhone = normalizeOptional(request.phone());
        if (normalizedPhone != null && normalizedPhone.length() > 20) {
            throw new InvalidSupplierException("Phone number must not exceed 20 characters");
        }

        String normalizedAddress = normalizeOptional(request.address());
        if (normalizedAddress != null && normalizedAddress.length() > 2000) {
            throw new InvalidSupplierException("Address must not exceed 2000 characters");
        }

        return new ValidatedSupplierData(
                normalizedName,
                normalizedContactPerson,
                normalizedEmail,
                normalizedPhone,
                normalizedAddress
        );
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private record ValidatedSupplierData(
            String name,
            String contactPerson,
            String email,
            String phone,
            String address
    ) {
    }
}
