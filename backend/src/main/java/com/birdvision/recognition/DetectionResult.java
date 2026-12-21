package com.birdvision.recognition;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "detection_result")
public class DetectionResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recognition_record_id", nullable = false)
    private RecognitionRecord recognitionRecord;

    @Column(name = "class_id", nullable = false)
    private Integer classId;

    @Column(name = "species_name", nullable = false, length = 100)
    private String speciesName;

    @Column(nullable = false, precision = 7, scale = 6)
    private BigDecimal confidence;

    @Column(name = "det_conf", precision = 7, scale = 6)
    private BigDecimal detConf;

    @Column(name = "cls_conf", precision = 7, scale = 6)
    private BigDecimal clsConf;

    @Column(nullable = false, precision = 12, scale = 4)
    private BigDecimal x1;

    @Column(nullable = false, precision = 12, scale = 4)
    private BigDecimal y1;

    @Column(nullable = false, precision = 12, scale = 4)
    private BigDecimal x2;

    @Column(nullable = false, precision = 12, scale = 4)
    private BigDecimal y2;

    public Long getId() {
        return id;
    }

    public void setRecognitionRecord(RecognitionRecord recognitionRecord) {
        this.recognitionRecord = recognitionRecord;
    }

    public Integer getClassId() {
        return classId;
    }

    public void setClassId(Integer classId) {
        this.classId = classId;
    }

    public String getSpeciesName() {
        return speciesName;
    }

    public void setSpeciesName(String speciesName) {
        this.speciesName = speciesName;
    }

    public BigDecimal getConfidence() {
        return confidence;
    }

    public void setConfidence(BigDecimal confidence) {
        this.confidence = confidence;
    }

    public BigDecimal getDetConf() {
        return detConf;
    }

    public void setDetConf(BigDecimal detConf) {
        this.detConf = detConf;
    }

    public BigDecimal getClsConf() {
        return clsConf;
    }

    public void setClsConf(BigDecimal clsConf) {
        this.clsConf = clsConf;
    }

    public BigDecimal getX1() {
        return x1;
    }

    public void setX1(BigDecimal x1) {
        this.x1 = x1;
    }

    public BigDecimal getY1() {
        return y1;
    }

    public void setY1(BigDecimal y1) {
        this.y1 = y1;
    }

    public BigDecimal getX2() {
        return x2;
    }

    public void setX2(BigDecimal x2) {
        this.x2 = x2;
    }

    public BigDecimal getY2() {
        return y2;
    }

    public void setY2(BigDecimal y2) {
        this.y2 = y2;
    }
}
