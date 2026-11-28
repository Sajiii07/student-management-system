package com.example.demo.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.Student;

@RestController
@RequestMapping("/api/students")
public class StudentRestController {

    private List<Student> students = new ArrayList<>();

    public StudentRestController() {
        students.add(new Student(101, "Arun", "CSE", "CSE001"));
        students.add(new Student(102, "Priya", "IT", "IT001"));
        students.add(new Student(103, "Kumar", "ECE", "ECE001"));
        students.add(new Student(104, "Divya", "CSE", "CSE002"));
        students.add(new Student(105, "Rahul", "EEE", "EEE001"));
    }

    // 1. GET all students
    @GetMapping
    public List<Student> getAllStudents() {
        return students;
    }

    // 2. GET all students via /bulk
    @GetMapping("/bulk")
    public List<Student> getStudentsBulk() {
        return students;
    }

    // 3. GET student by ID (Path Variable)
    @GetMapping("/{id}")
    public ResponseEntity<?> getStudentById(@PathVariable int id) {
        for (Student s : students) {
            if (s.getId() == id) {
                return ResponseEntity.ok(s);
            }
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Student not found with ID: " + id);
    }

    // 4. GET student by ID (Request Parameter: /api/students/search?id=102)
    @GetMapping("/search")
    public ResponseEntity<?> getStudentByParam(@RequestParam int id) {
        for (Student s : students) {
            if (s.getId() == id) {
                return ResponseEntity.ok(s);
            }
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Student not found with ID: " + id);
    }

    // 5. POST single student (with duplicate ID check)
    @PostMapping
    public ResponseEntity<?> addStudent(@RequestBody Student newStudent) {
        for (Student existing : students) {
            if (existing.getId() == newStudent.getId()) {
                return ResponseEntity
                        .status(HttpStatus.CONFLICT)
                        .body("Duplicate ID: " + newStudent.getId());
            }
        }
        students.add(newStudent);
        return ResponseEntity.status(HttpStatus.CREATED).body(newStudent);
    }

    // 6. POST bulk students (checks duplicates against existing list AND within request)
    @PostMapping("/bulk")
    public ResponseEntity<?> addStudentsBulk(@RequestBody List<Student> newStudents) {
        List<Integer> seenIds = new ArrayList<>();
        for (Student s : newStudents) {
            if (seenIds.contains(s.getId())) {
                return ResponseEntity
                        .status(HttpStatus.CONFLICT)
                        .body("Duplicate ID in request: " + s.getId());
            }
            for (Student existing : students) {
                if (existing.getId() == s.getId()) {
                    return ResponseEntity
                            .status(HttpStatus.CONFLICT)
                            .body("Duplicate ID: " + s.getId());
                }
            }
            seenIds.add(s.getId());
        }
        students.addAll(newStudents);
        return ResponseEntity.status(HttpStatus.CREATED).body(newStudents);
    }

    // 7. PUT update student by ID
    @PutMapping("/{id}")
    public ResponseEntity<?> updateStudent(@PathVariable int id, @RequestBody Student updatedStudent) {
        for (Student s : students) {
            if (s.getId() == id) {
                s.setName(updatedStudent.getName());
                s.setDepartment(updatedStudent.getDepartment());
                s.setRollNumber(updatedStudent.getRollNumber());
                return ResponseEntity.ok(s);
            }
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Student not found with ID: " + id);
    }

    // 8. DELETE single student by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteStudent(@PathVariable int id) {
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getId() == id) {
                students.remove(i);
                return ResponseEntity.ok("Deleted student with ID: " + id);
            }
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Student not found with ID: " + id);
    }

    // 9. DELETE multiple students via query parameter (?ids=102,103)
    @DeleteMapping("/bulk")
    public ResponseEntity<?> deleteStudents(@RequestParam("ids") List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("Student IDs cannot be empty");
        }
        boolean removed = students.removeIf(
            student -> ids.contains(student.getId())
        );
        if (!removed) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("No matching students found");
        }
        return ResponseEntity.noContent().build();
    }
}