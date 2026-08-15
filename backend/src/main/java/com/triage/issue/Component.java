package com.triage.issue;

import jakarta.persistence.*;

@Entity
@Table(name = "component")
public class Component {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    public Component() {}

    public Component(Long id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    public static ComponentBuilder builder() {
        return new ComponentBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public static class ComponentBuilder {
        private Long id;
        private String name;
        private String description;

        ComponentBuilder() {}

        public ComponentBuilder id(Long id) { this.id = id; return this; }
        public ComponentBuilder name(String name) { this.name = name; return this; }
        public ComponentBuilder description(String description) { this.description = description; return this; }

        public Component build() {
            return new Component(id, name, description);
        }
    }
}
