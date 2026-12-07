//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by Fernflower decompiler)
//

package com.campus.studentmanagement.config;

import com.campus.studentmanagement.entity.Department;
import com.campus.studentmanagement.entity.Student;
import com.campus.studentmanagement.repository.DepartmentRepository;
import com.campus.studentmanagement.repository.StudentRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {
    public DataSeeder() {
    }

    @Bean
    CommandLineRunner seed(DepartmentRepository departments, StudentRepository students) {
        return (args) -> {
            if (departments.count() <= 0L) {
                List<Department> saved = departments.saveAll(List.of(new Department("Data Science (Python)", "IT"), new Department("Full Stack Development(Java)", "IT"), new Department("Video Editing", "Editor"), new Department("Graphic Designer", "Editor"), new Department("Tally", "Accounts")));
                String[][] sample = new String[][]{{"IT001", "Aarav", "Kumar", "aarav.kumar@campus.edu", "9876543210", "2005-03-14", "Male", "Rajesh Kumar"}, {"IT002", "Meera", "Nair", "meera.nair@campus.edu", "9876543211", "2004-11-02", "Female", "Suresh Nair"}, {"EDI001", "Karthik", "Raman", "karthik.raman@campus.edu", "9876543212", "2005-07-21", "Male", "Raman Iyer"}, {"EDI001", "Divya", "Lakshmi", "divya.lakshmi@campus.edu", "9876543213", "2004-01-30", "Female", "Murugan S"}, {"EDI001", "Harish", "Babu", "harish.babu@campus.edu", "9876543214", "2005-09-09", "Male", "Babu Rao"}, {"AC001", "Sneha", "Priya", "sneha.priya@campus.edu", "9876543215", "2004-05-18", "Female", "Prakash K"}};
                int[] deptIndex = new int[]{0, 0, 1, 2, 3, 4};
                int[] years = new int[]{2, 3, 1, 4, 2, 3};

                for(int i = 0; i < sample.length; ++i) {
                    String[] s = sample[i];
                    Student st = new Student();
                    st.setRollNumber(s[0]);
                    st.setFirstName(s[1]);
                    st.setLastName(s[2]);
                    st.setEmail(s[3]);
                    st.setPhone(s[4]);
                    st.setDateOfBirth(LocalDate.parse(s[5]));
                    st.setGender(s[6]);
                    st.setFatherName(s[7]);
                    st.setAddress("Madurai, Tamil Nadu");
                    st.setYearOfStudy(years[i]);
                    st.setStatus(i == 4 ? "INACTIVE" : "ACTIVE");
                    st.setDepartment((Department)saved.get(deptIndex[i]));
                    students.save(st);
                }

            }
        };
    }
}
