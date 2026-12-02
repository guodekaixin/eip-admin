package com.eip.admin.product;

import com.eip.admin.common.ApiResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ApiResponse<List<Product>> listProducts() {
        return ApiResponse.success(productService.listProducts());
    }

    @GetMapping("/{id}")
    public ApiResponse<Product> getProduct(
            @PathVariable("id") long id) {

        Product product = productService.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        return ApiResponse.success(product);
    }
}