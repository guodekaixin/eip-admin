-- 保存成功的库存扣减记录，供后续业务追溯。
CREATE TABLE stock_deduction_logs (
                                      id BIGINT NOT NULL AUTO_INCREMENT,
                                      product_id BIGINT NOT NULL,
                                      quantity INT NOT NULL,
                                      created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                      PRIMARY KEY (id),

                                      CONSTRAINT chk_stock_deduction_quantity_positive
                                          CHECK (quantity > 0)
);

-- 支持按商品查询其扣减记录。
CREATE INDEX idx_stock_deduction_product
    ON stock_deduction_logs (product_id);