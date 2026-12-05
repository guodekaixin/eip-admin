package com.eip.admin.product;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.eip.admin.common.PageResult;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class ProductService {

    // 两个Repository共同参与一次库存扣减业务。
    private final ProductRepository productRepository;
    private final StockDeductionRepository stockDeductionRepository;

    /**
     * 通过构造器接收商品存储和流水存储能力。
     */
    public ProductService(
            ProductRepository productRepository,
            StockDeductionRepository stockDeductionRepository) {

        this.productRepository = productRepository;
        this.stockDeductionRepository = stockDeductionRepository;
    }

    public List<Product> listProducts() {
        return productRepository.findAll();
    }

    public Optional<Product> findById(long id) {
        return productRepository.findById(id);
    }

    @Transactional
    public Product createProduct(
            String name,
            BigDecimal price,
            int stock) {

        return productRepository.insert(
                name.strip(),
                price,
                stock
        );
    }

    @Transactional
    public Optional<Product> updateProduct(
            long id,
            String name,
            BigDecimal price,
            int stock) {

        String normalizedName = name.strip();

        boolean updated = productRepository.update(
                id,
                normalizedName,
                price,
                stock
        );

        if (!updated) {
            return Optional.empty();
        }

        return Optional.of(
                new Product(id, normalizedName, price, stock)
        );
    }

    @Transactional
    public boolean deleteProduct(long id) {
        return productRepository.deleteById(id);
    }

    //请求参数校验
    public PageResult<Product> queryProducts(
            int page,
            int size,
            String name) {

        if (page < 1) {
            throw new InvalidProductQueryException(
                    "page必须大于等于1");
        }

        if (size < 1 || size > 100) {
            throw new InvalidProductQueryException(
                    "size必须在1到100之间");
        }

        String namePrefix = name == null ? "" : name.strip();

        if (namePrefix.length() > 100) {
            throw new InvalidProductQueryException(
                    "name不能超过100个字符");
        }

        long total = productRepository.countByNamePrefix(
                namePrefix);

        long offset = (page - 1L) * size;

        List<Product> items = offset >= total
                ? List.of()
                : productRepository.findPage(
                namePrefix,
                size,
                offset
        );

        long totalPages = total / size
                + (total % size == 0 ? 0 : 1);

        return new PageResult<>(
                items,
                total,
                page,
                size,
                totalPages
        );
    }
    /**
     * 库存扣减与流水保存作为一个事务执行：
     * 全部成功才提交，任一写入失败则回滚。
     */
    @Transactional
    public void deductStock(long id, int quantity) {
        // 保护直接调用Service的Java代码。
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "扣减数量必须大于0");
        }

        boolean deducted = productRepository.deductStock(
                id,
                quantity
        );

        if (!deducted) {
            // 扣减没有成功，不应产生成功流水。
            if (productRepository.findById(id).isEmpty()) {
                throw new ProductNotFoundException(id);
            }

            throw new InsufficientStockException(id);
        }

        // 与前面的库存更新共用当前事务，写入失败时异常向外传播。
        stockDeductionRepository.insert(id, quantity);
    }
}