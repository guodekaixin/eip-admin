package com.eip.admin.product;

import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * 幂等扣减入口：本类不加事务，重复请求在执行事务结束后判断。
 */
@Service
public class IdempotentStockService {

    private final StockDeductionExecutor executor;
    private final StockDeductionRequestRepository requestRepository;

    public IdempotentStockService(
            StockDeductionExecutor executor,
            StockDeductionRequestRepository requestRepository) {

        this.executor = executor;
        this.requestRepository = requestRepository;
    }

    /**
     * 新请求执行扣减；成功请求的相同参数重试直接视为成功。
     */
    public void deduct(
            String requestId,
            long productId,
            int quantity) {

        // 保护直接调用本Service的Java代码。
        if (requestId == null
                || !UUID.fromString(requestId).toString()
                .equals(requestId)) {
            throw new IllegalArgumentException(
                    "请求号必须是小写标准UUID");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "扣减数量必须大于0");
        }

        try {
            executor.execute(requestId, productId, quantity);
        } catch (StockDeductionRequestRepository
                         .DuplicateRequestException exception) {

            // 执行器事务已回滚，重新读取此前成功提交的记录。
            var saved = requestRepository.findByRequestId(requestId)
                    .orElseThrow(() -> new IllegalStateException(
                            "请求号冲突但找不到原请求记录",
                            exception
                    ));

            if (saved.productId() != productId
                    || saved.quantity() != quantity) {
                throw new StockRequestConflictException();
            }

            // 参数相同说明原请求已经成功，不再执行扣减。
        }
    }
    /**
     * 查询成功扣减回执，并确认记录与路径中的商品ID一致。
     */
    public StockDeductionResult findDeduction(
            long productId,
            String requestId) {

        // 查询数据库；没有记录时创建并抛出业务异常。
        StockDeductionRequestRepository.SavedRequest saved =
                requestRepository.findByRequestId(requestId)
                        .orElseThrow(
                                () -> new StockDeductionNotFoundException()
                        );

        // 请求号存在，也必须属于当前路径指定的商品。
        if (saved.productId() != productId) {
            throw new StockDeductionNotFoundException();
        }

        // 由Service显式创建本次查询的响应数据对象。
        return new StockDeductionResult(
                requestId,
                saved.productId(),
                saved.quantity(),
                "SUCCEEDED"
        );
    }
}