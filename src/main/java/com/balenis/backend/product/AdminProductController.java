package com.balenis.backend.product;

import java.io.File;
import java.io.IOException;
import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin/products")
@CrossOrigin
public class AdminProductController {

    private final ProductRepository productRepository;
    private final ProductImageRepository imageRepository;

    // carpeta sencilla para demo
    private final String uploadDir = "uploads";

    public AdminProductController(ProductRepository productRepository,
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

    @PostMapping
    public Product create(@RequestBody Product p) {
        // No seteamos el id
        return productRepository.save(p);
    }


    @PutMapping("/{id}")
    public Product update(@PathVariable Long id, @RequestBody Product updated) {
        Product p = productRepository.findById(id).orElseThrow();
        p.setNombre(updated.getNombre());
        p.setDescripcion(updated.getDescripcion());
        p.setPrecio(updated.getPrecio());
        p.setStock(updated.getStock());
        p.setActivo(updated.isActivo());
        return productRepository.save(p);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        productRepository.deleteById(id);
    }

    @PostMapping("/{id}/images")
    public List<ProductImage> uploadImages(@PathVariable Long id,
                                           @RequestParam("files") List<MultipartFile> files)
            throws IOException {

        Product product = productRepository.findById(id).orElseThrow();

        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        int orden = 0;
        for (MultipartFile file : files) {
            String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            File dest = new File(dir, filename);
            file.transferTo(dest);

            ProductImage img = new ProductImage();
            img.setProduct(product);
            img.setUrl("/" + uploadDir + "/" + filename); // luego sirves esta ruta
            img.setOrden(orden++);

            imageRepository.save(img);
        }

        return imageRepository.findByProductId(id);
    }

    @GetMapping("/{id}")
    public Product getById(@PathVariable Long id) {
    return productRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
}

}

