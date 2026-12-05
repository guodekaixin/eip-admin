CREATE DATABASE IF NOT EXISTS eip_sql_lab
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE eip_sql_lab;

CREATE TABLE IF NOT EXISTS products_index_lab (
                                                  id BIGINT NOT NULL,
                                                  name VARCHAR(100) NOT NULL,
                                                  price DECIMAL(12, 2) NOT NULL,
                                                  stock INT NOT NULL,

                                                  PRIMARY KEY (id),
                                                  INDEX idx_lab_name (name)
) ENGINE = InnoDB
  DEFAULT CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;

INSERT INTO products_index_lab (id, name, price, stock)
WITH digits AS (
    SELECT 0 AS n
    UNION ALL SELECT 1
    UNION ALL SELECT 2
    UNION ALL SELECT 3
    UNION ALL SELECT 4
    UNION ALL SELECT 5
    UNION ALL SELECT 6
    UNION ALL SELECT 7
    UNION ALL SELECT 8
    UNION ALL SELECT 9
),
     numbers AS (
         SELECT
             units.n
                 + tens.n * 10
                 + hundreds.n * 100
                 + thousands.n * 1000 AS n
         FROM digits AS units
                  CROSS JOIN digits AS tens
                  CROSS JOIN digits AS hundreds
                  CROSS JOIN digits AS thousands
     )
SELECT
    numbers.n + 1,
    CASE
        WHEN MOD(numbers.n, 100) = 0
            THEN CONCAT('target-', LPAD(numbers.n, 5, '0'))
        ELSE CONCAT('other-', LPAD(numbers.n, 5, '0'))
        END,
    99.90,
    10
FROM numbers
         LEFT JOIN products_index_lab AS existing
                   ON existing.id = numbers.n + 1
WHERE existing.id IS NULL;

ANALYZE TABLE products_index_lab;

SELECT COUNT(*) AS total_rows
FROM products_index_lab;

SELECT COUNT(*) AS matching_rows
FROM products_index_lab
WHERE name LIKE 'target-%' ESCAPE '!';

-- 实验A：本次查询忽略名称索引
EXPLAIN
SELECT COUNT(*)
FROM products_index_lab IGNORE INDEX (idx_lab_name)
WHERE name LIKE 'target-%' ESCAPE '!';

-- 实验B：允许优化器正常选择索引
EXPLAIN
SELECT COUNT(*)
FROM products_index_lab
WHERE name LIKE 'target-%' ESCAPE '!';

-- 实验C：观察A的实际执行过程
EXPLAIN ANALYZE
SELECT COUNT(*)
FROM products_index_lab IGNORE INDEX (idx_lab_name)
WHERE name LIKE 'target-%' ESCAPE '!';

-- 实验D：观察B的实际执行过程
EXPLAIN ANALYZE
SELECT COUNT(*)
FROM products_index_lab
WHERE name LIKE 'target-%' ESCAPE '!';

-- 实验E：包含匹配
EXPLAIN
SELECT COUNT(*)
FROM products_index_lab
WHERE name LIKE '%target-%' ESCAPE '!';

-- 实验F：与当前API相似的筛选分页
EXPLAIN
SELECT id, name, price, stock
FROM products_index_lab
WHERE name LIKE 'target-%' ESCAPE '!'
ORDER BY id
LIMIT 10 OFFSET 0;