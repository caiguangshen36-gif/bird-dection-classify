-- cls_model 单活约束（DB-01）：active_flag 生成列在 active=true 时取值 1，唯一索引保证最多一行激活
-- （MySQL 无「部分唯一索引」，用「active=true 时为常量、否则 NULL」的生成列模拟）。
ALTER TABLE cls_model
    ADD COLUMN active_flag TINYINT
        GENERATED ALWAYS AS (IF(active, 1, NULL)) STORED,
    ADD UNIQUE KEY uk_cls_model_single_active (active_flag);

-- 默认激活精度更高的 v2（MOD-01：v1 held-out top-1 64.40%，v2 72.48%）。
-- 先全部置非激活再激活目标，避免瞬态双激活触发上面的唯一约束。
UPDATE cls_model SET active = FALSE;
UPDATE cls_model SET active = TRUE WHERE model_key = 'v2';
