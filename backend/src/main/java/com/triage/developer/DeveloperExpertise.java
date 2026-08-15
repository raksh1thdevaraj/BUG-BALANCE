package com.triage.developer;

import com.triage.issue.Component;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "developer_expertise", uniqueConstraints = {
        @UniqueConstraint(name = "uq_dev_component", columnNames = {"developer_id", "component_id"})
})
public class DeveloperExpertise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "developer_id", nullable = false)
    private Developer developer;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "component_id", nullable = false)
    private Component component;

    @Column(name = "fix_count", nullable = false)
    private Integer fixCount = 0;

    @Column(name = "last_fix_at")
    private Instant lastFixAt;

    @Column(name = "recency_weighted_score", nullable = false)
    private Double recencyWeightedScore = 0.0;

    public DeveloperExpertise() {}

    public DeveloperExpertise(Long id, Developer developer, Component component, Integer fixCount, Instant lastFixAt, Double recencyWeightedScore) {
        this.id = id;
        this.developer = developer;
        this.component = component;
        this.fixCount = fixCount != null ? fixCount : 0;
        this.lastFixAt = lastFixAt;
        this.recencyWeightedScore = recencyWeightedScore != null ? recencyWeightedScore : 0.0;
    }

    public static DeveloperExpertiseBuilder builder() {
        return new DeveloperExpertiseBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Developer getDeveloper() { return developer; }
    public void setDeveloper(Developer developer) { this.developer = developer; }

    public Component getComponent() { return component; }
    public void setComponent(Component component) { this.component = component; }

    public Integer getFixCount() { return fixCount; }
    public void setFixCount(Integer fixCount) { this.fixCount = fixCount; }

    public Instant getLastFixAt() { return lastFixAt; }
    public void setLastFixAt(Instant lastFixAt) { this.lastFixAt = lastFixAt; }

    public Double getRecencyWeightedScore() { return recencyWeightedScore; }
    public void setRecencyWeightedScore(Double recencyWeightedScore) { this.recencyWeightedScore = recencyWeightedScore; }

    public static class DeveloperExpertiseBuilder {
        private Long id;
        private Developer developer;
        private Component component;
        private Integer fixCount = 0;
        private Instant lastFixAt;
        private Double recencyWeightedScore = 0.0;

        DeveloperExpertiseBuilder() {}

        public DeveloperExpertiseBuilder id(Long id) { this.id = id; return this; }
        public DeveloperExpertiseBuilder developer(Developer developer) { this.developer = developer; return this; }
        public DeveloperExpertiseBuilder component(Component component) { this.component = component; return this; }
        public DeveloperExpertiseBuilder fixCount(Integer fixCount) { this.fixCount = fixCount; return this; }
        public DeveloperExpertiseBuilder lastFixAt(Instant lastFixAt) { this.lastFixAt = lastFixAt; return this; }
        public DeveloperExpertiseBuilder recencyWeightedScore(Double recencyWeightedScore) { this.recencyWeightedScore = recencyWeightedScore; return this; }

        public DeveloperExpertise build() {
            return new DeveloperExpertise(id, developer, component, fixCount, lastFixAt, recencyWeightedScore);
        }
    }
}
