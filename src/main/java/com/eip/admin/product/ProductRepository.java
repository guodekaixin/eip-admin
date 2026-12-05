package com.eip.admin.product;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ProductRepository {

    List<Product> findAll();

    Optional<Product> findById(long id);

    Product insert(String name, BigDecimal price, int stock);

    boolean update(
            long id,
            String name,
            BigDecimal price,
            int stock);

    boolean deleteById(long id);

    long countByNamePrefix(String namePrefix);

    List<Product> findPage(
            String namePrefix,
            int limit,
            long offset);
    /**
     * 仅在商品存在且库存足够时扣减；返回是否成功更新一行。
     */
    boolean deductStock(long id, int quantity);
}