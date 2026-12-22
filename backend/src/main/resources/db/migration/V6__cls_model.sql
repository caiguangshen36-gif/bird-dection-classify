-- 分类模型目录 + 当前激活标记。
-- 管理员可在后台切换当前使用的分类模型；切换后新的识别走被选中的模型，
-- 历史识别记录不受影响（各自保留了 model_version）。
CREATE TABLE cls_model (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    model_key VARCHAR(20) NOT NULL UNIQUE,
    model_name VARCHAR(50) NOT NULL,
    description VARCHAR(255),
    imgsz INT NOT NULL,
    expand_ratio DECIMAL(6, 4) NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6)
);

INSERT INTO cls_model (model_key, model_name, description, imgsz, expand_ratio, active) VALUES
    ('v1', 'yolov8m-cls', '基线：整图训练，224 输入，推理贴框裁剪（无外扩）', 224, 0.0000, TRUE),
    ('v2', 'yolo11m-cls', '优化：crop 训练，320 输入，鸟身四周外扩 15% 保留背景', 320, 0.1500, FALSE);
