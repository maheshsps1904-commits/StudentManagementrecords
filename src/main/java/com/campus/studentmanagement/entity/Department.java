package com.campus.studentmanagement.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "departments")
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Department name is required")
    @Size(max = 80)
    @Column(nullable = false, unique = true, length = 80)
    private String name;

    @NotBlank(message = "Code is required")
    @Size(max = 10, message = "Code can be up to 10 characters")
    @Column(nullable = false, unique = true, length = 10)
    private String code;

    @OneToMany(mappedBy = "department")
    private List<Student> students = new ArrayList<>();

    public Department() {}

    public Department(String name, String code) {
        this.name = name;
        this.code = code;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public List<Student> getStudents() { return students; }
    public void setStudents(List<Student> students) { this.students = students; }
}
