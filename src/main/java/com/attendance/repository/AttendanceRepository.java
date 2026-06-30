package com.attendance.repository;

import com.attendance.model.Attendance;
import com.attendance.model.Course;
import com.attendance.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findByStudent(Student student);

    List<Attendance> findByCourse(Course course);

    List<Attendance> findByCourseAndDate(Course course, LocalDate date);

    List<Attendance> findByStudentAndCourse(Student student, Course course);

    List<Attendance> findByStudentAndDateBetween(Student student, LocalDate start, LocalDate end);
}
