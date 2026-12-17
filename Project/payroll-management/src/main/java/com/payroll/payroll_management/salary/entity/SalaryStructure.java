package com.payroll.payroll_management.salary.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "salary_structures")
public class SalaryStructure {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String structureCode;

    @Column(nullable = false, length = 100)
    private String structureName;

    @Column(length = 500)
    private String description;

    @Column(nullable = false)
    private boolean active = true;

    @OneToMany(mappedBy = "salaryStructure",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<SalaryComponent> components = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @Version
    private Long version;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public SalaryStructure() {}

    public void addComponent(SalaryComponent component) {
        components.add(component);
        component.setSalaryStructure(this);
    }

    public void removeComponent(SalaryComponent component) {
        components.remove(component);
        component.setSalaryStructure(null);
    }

    public void clearComponents() {
        for (SalaryComponent component : new ArrayList<>(components)) {
            removeComponent(component);
        }
    }

    public Long getId() { return id; }
    public String getStructureCode() { return structureCode; }
    public void setStructureCode(String structureCode) { this.structureCode = structureCode; }
    public String getStructureName() { return structureName; }
    public void setStructureName(String structureName) { this.structureName = structureName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public List<SalaryComponent> getComponents() { return components; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public Long getVersion() { return version; }
}

