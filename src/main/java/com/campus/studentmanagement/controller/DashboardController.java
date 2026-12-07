package com.campus.studentmanagement.controller;

import com.campus.studentmanagement.repository.DepartmentRepository;
import com.campus.studentmanagement.repository.StudentRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.List;

@Controller
public class DashboardController {

    private final StudentRepository students;
    private final DepartmentRepository departments;

    public DashboardController(StudentRepository students, DepartmentRepository departments) {
        this.students = students;
        this.departments = departments;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        long total = students.count();
        long active = students.countByStatus("ACTIVE");

        List<String> labels = new ArrayList<>();
        List<Long> counts = new ArrayList<>();
        List<Long> percents = new ArrayList<>();
        for (Object[] row : departments.countStudentsByDepartment()) {
            labels.add((String) row[0]);
            long count = (Long) row[1];
            counts.add(count);
            percents.add(total > 0 ? Math.round(count * 100.0 / total) : 0L);
        }

        model.addAttribute("total", total);
        model.addAttribute("active", active);
        model.addAttribute("inactive", total - active);
        model.addAttribute("departmentCount", departments.count());
        model.addAttribute("recent", students.findTop5ByOrderByIdDesc());
        model.addAttribute("labels", labels);
        model.addAttribute("counts", counts);
        model.addAttribute("percents", percents);
        return "dashboard";
    }
}
