package com.birdvision.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 分类模型目录（v1/v2）及其当前激活标记。切换分类模型只影响之后的新识别。
 */
@Entity
@Table(name = "cls_model")
public class ClsModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "model_key", nullable = false, unique = true, length = 20)
    private String modelKey;

    @Column(name = "model_name", nullable = false, length = 50)
    private String modelName;

    @Column(length = 255)
    private String description;

    @Column(nullable = false)
    private Integer imgsz;

    @Column(name = "expand_ratio", nullable = false, precision = 6, scale = 4)
    private BigDecimal expandRatio;

    @Column(nullable = false)
    private boolean active = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getModelKey() {
        return modelKey;
    }

    public void setModelKey(String modelKey) {
        this.modelKey = modelKey;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getImgsz() {
        return imgsz;
    }

    public void setImgsz(Integer imgsz) {
        this.imgsz = imgsz;
    }

    public BigDecimal getExpandRatio() {
        return expandRatio;
    }

    public void setExpandRatio(BigDecimal expandRatio) {
        this.expandRatio = expandRatio;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
