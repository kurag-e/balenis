package com.balenis.backend.product;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
@CrossOrigin
public class ProductController {

    private final ProductRepository productRepository;
    private final ProductImageRepository imageRepository;

    public ProductController(ProductRepository productRepository,
                             ProductImageRepository imageRepository) {
        this.productRepository = productRepository;
        this.imageRepository = imageRepository;
    }

    @GetMapping
    public List<Product> list(@RequestParam(required = false) String q) {
        if (q == null || q.isBlank()) {
            return productRepository.findAll();
        }
        return productRepository.findByNombreContainingIgnoreCase(q);
    }

    @GetMapping("/{id}")
    public Product get(@PathVariable Long id) {
        return productRepository.findById(id).orElseThrow();
    }
}

