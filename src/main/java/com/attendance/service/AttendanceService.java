package com.attendance.service;

import com.attendance.model.Attendance;
import com.attendance.model.Course;
import com.attendance.model.Student;
import com.attendance.repository.AttendanceRepository;
import com.attendance.repository.CourseRepository;
import com.attendance.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public AttendanceService(AttendanceRepository attendanceRepository,
                             StudentRepository studentRepository,
                             CourseRepository courseRepository) {
        this.attendanceRepository = attendanceRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    public List<Attendance> getAllAttendances() {
        return attendanceRepository.findAll();
    }

    public List<Attendance> getAttendanceByCourseAndDate(Long courseId, LocalDate date) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        return attendanceRepository.findByCourseAndDate(course, date);
    }

    public List<Attendance> getAttendanceByStudent(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        return attendanceRepository.findByStudent(student);
    }

    public List<Attendance> getAttendanceByCourse(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        return attendanceRepository.findByCourse(course);
    }

    public void markAttendance(Long studentId, Long courseId, boolean present) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        Attendance attendance = new Attendance(student, course, LocalDate.now(), present);
        attendanceRepository.save(attendance);
    }

    public List<Attendance> getStudentAttendanceByMonth(Long studentId, int year, int month) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        LocalDate start = YearMonth.of(year, month).atDay(1);
        LocalDate end = YearMonth.of(year, month).atEndOfMonth();
        return attendanceRepository.findByStudentAndDateBetween(student, start, end);
    }

    public Map<Long, Double> getAllStudentsPercentageForCourse(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        List<Student> allStudents = studentRepository.findAll();
        Map<Long, Double> result = new HashMap<>();
        for (Student s : allStudents) {
            result.put(s.getId(), getAttendancePercentage(s.getId(), courseId));
        }
        return result;
    }

    public double getAttendancePercentage(Long studentId, Long courseId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        List<Attendance> records = attendanceRepository.findByStudentAndCourse(student, course);

        if (records.isEmpty()) return 0.0;

        long presentCount = records.stream().filter(Attendance::isPresent).count();
        return (double) presentCount / records.size() * 100;
    }
}
