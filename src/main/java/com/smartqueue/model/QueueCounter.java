package com.smartqueue.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "queues", indexes = {
        @Index(name = "idx_queues_code", columnList = "code", unique = true)
})
public class QueueCounter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    @Column(name = "display_name", nullable = false, length = 120)
    private String displayName;

    @Column(name = "average_service_time_minutes", nullable = false)
    private Integer averageServiceTimeMinutes;

    @Column(name = "next_queue_number", nullable = false)
    private Integer nextQueueNumber = 1;

    @Column(name = "current_serving_number", nullable = false)
    private Integer currentServingNumber = 0;

    @Column(name = "version")
    @Version
    private Long version;

    @OneToMany(mappedBy = "queueCounter")
    private List<Token> tokens = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public Integer getAverageServiceTimeMinutes() {
        return averageServiceTimeMinutes;
    }

    public void setAverageServiceTimeMinutes(Integer averageServiceTimeMinutes) {
        this.averageServiceTimeMinutes = averageServiceTimeMinutes;
    }

    public Integer getNextQueueNumber() {
        return nextQueueNumber;
    }

    public void setNextQueueNumber(Integer nextQueueNumber) {
        this.nextQueueNumber = nextQueueNumber;
    }

    public Integer getCurrentServingNumber() {
        return currentServingNumber;
    }

    public void setCurrentServingNumber(Integer currentServingNumber) {
        this.currentServingNumber = currentServingNumber;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public List<Token> getTokens() {
        return tokens;
    }

    public void setTokens(List<Token> tokens) {
        this.tokens = tokens;
    }
}
