-- 拆分检测置信度与分类置信度（原 confidence 保留为综合分，向后兼容）。
-- 旧记录无这两个值，故先置为可空；新记录由 AI 服务一并返回。
ALTER TABLE detection_result
    ADD COLUMN det_conf DECIMAL(7, 6) NULL,
    ADD COLUMN cls_conf DECIMAL(7, 6) NULL;
