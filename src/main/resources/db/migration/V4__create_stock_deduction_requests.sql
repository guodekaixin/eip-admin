-- 保存成功扣减的请求身份；主键约束负责阻止请求号重复登记。
CREATE TABLE stock_deduction_requests (
                                          request_id VARCHAR(36) NOT NULL,
                                          product_id BIGINT NOT NULL,
                                          quantity INT NOT NULL,
                                          created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                          PRIMARY KEY (request_id),

                                          CONSTRAINT chk_deduction_request_quantity_positive
                                              CHECK (quantity > 0)
);