package com.triage.developer;

import com.triage.user.User;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "developer")
public class Developer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    @Column(name = "display_name", nullable = false)
    private String displayName;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "joined_at", nullable = false, updatable = false)
    private Instant joinedAt = Instant.now();

    @Column(name = "self_declared_skills")
    private String selfDeclaredSkills;

    public Developer() {}

    public Developer(Long id, User user, String displayName, Boolean isActive, Instant joinedAt, String selfDeclaredSkills) {
        this.id = id;
        this.user = user;
        this.displayName = displayName;
        this.isActive = isActive != null ? isActive : true;
        this.joinedAt = joinedAt != null ? joinedAt : Instant.now();
        this.selfDeclaredSkills = selfDeclaredSkills;
    }

    public static DeveloperBuilder builder() {
        return new DeveloperBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public Instant getJoinedAt() { return joinedAt; }
    public void setJoinedAt(Instant joinedAt) { this.joinedAt = joinedAt; }

    public String getSelfDeclaredSkills() { return selfDeclaredSkills; }
    public void setSelfDeclaredSkills(String selfDeclaredSkills) { this.selfDeclaredSkills = selfDeclaredSkills; }

    public static class DeveloperBuilder {
        private Long id;
        private User user;
        private String displayName;
        private Boolean isActive = true;
        private Instant joinedAt = Instant.now();
        private String selfDeclaredSkills;

        DeveloperBuilder() {}

        public DeveloperBuilder id(Long id) { this.id = id; return this; }
        public DeveloperBuilder user(User user) { this.user = user; return this; }
        public DeveloperBuilder displayName(String displayName) { this.displayName = displayName; return this; }
        public DeveloperBuilder isActive(Boolean isActive) { this.isActive = isActive; return this; }
        public DeveloperBuilder joinedAt(Instant joinedAt) { this.joinedAt = joinedAt; return this; }
        public DeveloperBuilder selfDeclaredSkills(String selfDeclaredSkills) { this.selfDeclaredSkills = selfDeclaredSkills; return this; }

        public Developer build() {
            return new Developer(id, user, displayName, isActive, joinedAt, selfDeclaredSkills);
        }
    }
}
