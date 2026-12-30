package com.hcl.day34.service;

import com.hcl.day34.dto.ProductRequest;
import com.hcl.day34.dto.ProductResponse;
import com.hcl.day34.entity.Product;
import com.hcl.day34.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository repository;

    // Fixed Issue #5: Constructor injection instead of field @Autowired
    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    // Fixed Issue #6 & #7: Pagination + @Transactional(readOnly = true)
    @Transactional(readOnly = true)
    public Page<ProductResponse> getAll(Pageable pageable) {
        return repository.findAll(pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Optional<ProductResponse> getById(Long id) {
        return repository.findById(id).map(this::toResponse);
    }

    // Fixed Issue #7: @Transactional on write operations
    @Transactional
    public ProductResponse create(ProductRequest req) {
        return toResponse(repository.save(new Product(req.name(), req.price())));
    }

    @Transactional
    public Optional<ProductResponse> update(Long id, ProductRequest req) {
        return repository.findById(id).map(existing -> {
            existing.setName(req.name());
            existing.setPrice(req.price());
            return toResponse(repository.save(existing));
        });
    }

    @Transactional
    public boolean delete(Long id) {
        if (!repository.existsById(id)) return false;
        repository.deleteById(id);
        return true;
    }

    private ProductResponse toResponse(Product p) {
        return new ProductResponse(p.getId(), p.getName(), p.getPrice());
    }
}
