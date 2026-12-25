package io.github.nitbravoa92.stockpilot.catalog;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
class ProductController {

    private final ProductService products;

    ProductController(ProductService products) {
        this.products = products;
    }

    @PostMapping
    ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody CreateProductRequest request) {
        ProductResponse created = products.createProduct(request);
        return ResponseEntity.created(URI.create("/api/v1/products/" + created.id())).body(created);
    }

    @GetMapping
    List<ProductResponse> listProducts() {
        return products.listProducts();
    }

    @GetMapping("/{productId}")
    ProductResponse getProduct(@PathVariable long productId) {
        return products.getProduct(productId);
    }

    @PutMapping("/{productId}")
    ProductResponse reviseProduct(@PathVariable long productId, @Valid @RequestBody ReviseProductRequest request) {
        return products.reviseProduct(productId, request);
    }

    @PostMapping("/{productId}/availability")
    ProductResponse changeAvailability(@PathVariable long productId, @Valid @RequestBody AvailabilityRequest request) {
        return products.changeAvailability(productId, request.isActive());
    }
}
