CREATE TABLE products (
                          id BIGINT NOT NULL AUTO_INCREMENT,
                          name VARCHAR(100) NOT NULL,
                          price DECIMAL(12, 2) NOT NULL,
                          stock INT NOT NULL,

                          PRIMARY KEY (id),

                          CONSTRAINT chk_products_name_not_blank
                              CHECK (CHAR_LENGTH(TRIM(name)) > 0),

                          CONSTRAINT chk_products_price_positive
                              CHECK (price > 0),

                          CONSTRAINT chk_products_stock_nonnegative
                              CHECK (stock >= 0)
);