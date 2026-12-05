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

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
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
}