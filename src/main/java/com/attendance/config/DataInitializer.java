package com.attendance.config;

import com.attendance.model.*;
import com.attendance.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(StudentRepository studentRepository,
                            CourseRepository courseRepository,
                            UserRepository userRepository,
                            PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        if (userRepository.count() > 0) return;

        Student s1 = studentRepository.save(new Student("Alice Johnson", "alice@college.edu", "CS101", "Computer Science"));
        Student s2 = studentRepository.save(new Student("Bob Smith", "bob@college.edu", "CS102", "Computer Science"));
        Student s3 = studentRepository.save(new Student("Charlie Brown", "charlie@college.edu", "CS103", "Computer Science"));

        courseRepository.save(new Course("CS201", "Data Structures", "Dr. Williams"));
        courseRepository.save(new Course("CS202", "Database Systems", "Prof. Davis"));
        courseRepository.save(new Course("CS203", "Operating Systems", "Dr. Miller"));

        userRepository.save(new User("teacher", passwordEncoder.encode("teacher123"), "TEACHER", null));
        userRepository.save(new User("alice", passwordEncoder.encode("student123"), "STUDENT", s1));
        userRepository.save(new User("bob", passwordEncoder.encode("student123"), "STUDENT", s2));
        userRepository.save(new User("charlie", passwordEncoder.encode("student123"), "STUDENT", s3));

        System.out.println("======================================");
        System.out.println("Default Accounts Created:");
        System.out.println("  Teacher -> username: teacher, password: teacher123");
        System.out.println("  Students -> username: alice/bob/charlie, password: student123");
        System.out.println("======================================");
    }
}
