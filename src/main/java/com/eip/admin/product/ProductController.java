package com.eip.admin.product;

import com.eip.admin.common.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.eip.admin.common.PageResult;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    // 普通商品业务与带请求号的扣减业务分别注入。
    private final ProductService productService;
    private final IdempotentStockService idempotentStockService;

    /**
     * 接收现有商品服务和新增幂等入口。
     */
    public ProductController(
            ProductService productService,
            IdempotentStockService idempotentStockService) {

        this.productService = productService;
        this.idempotentStockService = idempotentStockService;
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
    @PostMapping
    public ResponseEntity<ApiResponse<Product>> createProduct(
            @Valid @RequestBody CreateProductRequest request) {

        Product product = productService.createProduct(
                request.name(),
                request.price(),
                request.stock()
        );

        return ResponseEntity
                .created(URI.create("/products/" + product.id()))
                .body(ApiResponse.success(product));
    }
    @PutMapping("/{id}")
    public ApiResponse<Product> updateProduct(
            @PathVariable("id") long id,
            @Valid @RequestBody UpdateProductRequest request) {

        Product updated = productService.updateProduct(
                        id,
                        request.name(),
                        request.price(),
                        request.stock()
                )
                .orElseThrow(() -> new ProductNotFoundException(id));

        return ApiResponse.success(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable("id") long id) {

        boolean deleted = productService.deleteProduct(id);

        if (!deleted) {
            throw new ProductNotFoundException(id);
        }

        return ResponseEntity.noContent().build();
    }
    @GetMapping("/page")
    public ApiResponse<PageResult<Product>> queryProducts(
            @RequestParam(name = "page", defaultValue = "1")
            int page,

            @RequestParam(name = "size", defaultValue = "20")
            int size,

            @RequestParam(name = "name", required = false)
            String name) {

        return ApiResponse.success(
                productService.queryProducts(page, size, name)
        );
    }
    /**
     * 扣减指定商品库存；成功后返回204空响应。
     */
    @PostMapping("/{id}/stock/deduct")
    public ResponseEntity<Void> deductStock(
            @PathVariable("id") long id,
            @Valid @RequestBody DeductStockRequest request) {

        productService.deductStock(
                id,
                request.quantity()
        );

        return ResponseEntity.noContent().build();
    }
    /**
     * 带业务请求号的扣减入口；首次成功与正常重试均返回204。
     */
    @PostMapping("/{id}/stock/deductions")
    public ResponseEntity<Void> deductStockIdempotently(
            @PathVariable("id") long id,
            @Valid @RequestBody IdempotentDeductStockRequest request) {

        idempotentStockService.deduct(
                request.requestId(),
                id,
                request.quantity()
        );

        return ResponseEntity.noContent().build();
    }
    /**
     * 按商品ID和请求号查询成功扣减回执。
     */
    @GetMapping("/{id}/stock/deductions/{requestId}")
    public ApiResponse<StockDeductionResult> getStockDeduction(
            @PathVariable("id") long id,
            @PathVariable("requestId") String requestId) {

        // 将HTTP路径参数交给业务服务。
        StockDeductionResult result =
                idempotentStockService.findDeduction(
                        id,
                        requestId
                );

        // 将查询回执包装成现有统一响应结构。
        return ApiResponse.success(result);
    }
}