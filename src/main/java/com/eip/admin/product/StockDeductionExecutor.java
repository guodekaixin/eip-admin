package com.eip.admin.product;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 在同一事务内完成请求登记、库存扣减和流水写入。
 */
@Service
public class StockDeductionExecutor {

    private final StockDeductionRequestRepository requestRepository;
    private final ProductService productService;

    public StockDeductionExecutor(
            StockDeductionRequestRepository requestRepository,
            ProductService productService) {

        this.requestRepository = requestRepository;
        this.productService = productService;
    }

    /**
     * 任一步失败都向外抛异常，使本次事务整体回滚。
     */
    @Transactional
    public void execute(
            String requestId,
            long productId,
            int quantity) {

        requestRepository.insert(requestId, productId, quantity);

        // 原Service的默认事务传播方式会加入当前事务。
        productService.deductStock(productId, quantity);
    }
}