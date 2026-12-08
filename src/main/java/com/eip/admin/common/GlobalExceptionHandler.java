
package com.eip.admin.common;

import com.eip.admin.product.ProductNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import java.util.stream.Collectors;
import com.eip.admin.product.InvalidProductQueryException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
// 引入库存不足异常，用于映射业务冲突响应。
import com.eip.admin.product.InsufficientStockException;
// 将请求号与业务参数冲突映射为明确的业务响应。
import com.eip.admin.product.StockRequestConflictException;
// 引入扣减回执查询失败的业务异常。
import com.eip.admin.product.StockDeductionNotFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 处理商品不存在异常
    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleProductNotFound(
            ProductNotFoundException exception) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.<Void>failure(
                        "PRODUCT_NOT_FOUND",
                        exception.getMessage()
                ));
    }

    // 处理请求参数类型错误
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> handleTypeMismatch(
            MethodArgumentTypeMismatchException exception) {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.<Void>failure(
                        "INVALID_PARAMETER",
                        "请求参数格式错误"
                ));
    }
    //理“JSON 已经转换成 DTO，但字段不符合约束”
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(
            MethodArgumentNotValidException exception) {

        String message = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField()
                        + ": " + error.getDefaultMessage())
                .sorted()
                .collect(Collectors.joining("; "));

        return ResponseEntity.badRequest()
                .body(ApiResponse.failure(
                        "VALIDATION_FAILED", message));
    }
    //处理请求体读取失败，例如 JSON 语法不完整。消息转换器读取请求体失败时会抛出 HttpMessageNotReadableException
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleUnreadableBody(
            HttpMessageNotReadableException exception) {

        return ResponseEntity.badRequest()
                .body(ApiResponse.failure(
                        "INVALID_REQUEST_BODY",
                        "请求体格式错误"));
    }
    @ExceptionHandler(InvalidProductQueryException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidProductQuery(
            InvalidProductQueryException exception) {

        return ResponseEntity.badRequest()
                .body(ApiResponse.failure(
                        "INVALID_QUERY",
                        exception.getMessage()
                ));
    }
    /**
     * 库存不足属于当前资源状态与操作要求冲突，返回409。
     */
    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<ApiResponse<Void>> handleInsufficientStock(
            InsufficientStockException exception) {

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiResponse.failure(
                        "INSUFFICIENT_STOCK",
                        exception.getMessage()
                ));
    }
    /**
     * 请求号已成功用于其他参数，返回409避免误当作新操作执行。
     */
    @ExceptionHandler(StockRequestConflictException.class)
    public ResponseEntity<ApiResponse<Void>> handleStockRequestConflict(
            StockRequestConflictException exception) {

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiResponse.failure(
                        "IDEMPOTENCY_CONFLICT",
                        exception.getMessage()
                ));
    }
    /**
     * 未找到匹配的成功回执时，返回统一404响应。
     */
    @ExceptionHandler(StockDeductionNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleDeductionNotFound(
            StockDeductionNotFoundException exception) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.failure(
                        "DEDUCTION_NOT_FOUND",
                        exception.getMessage()
                ));
    }
}
