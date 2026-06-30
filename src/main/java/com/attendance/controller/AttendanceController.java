package com.attendance.controller;

import com.attendance.model.Attendance;
import com.attendance.service.AttendanceService;
import com.attendance.service.CourseService;
import com.attendance.service.StudentService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final StudentService studentService;
    private final CourseService courseService;

    public AttendanceController(AttendanceService attendanceService,
                                StudentService studentService,
                                CourseService courseService) {
        this.attendanceService = attendanceService;
        this.studentService = studentService;
        this.courseService = courseService;
    }

    @GetMapping
    public String showAttendancePage(Model model) {
        model.addAttribute("courses", courseService.getAllCourses());
        model.addAttribute("students", studentService.getAllStudents());
        return "attendance";
    }

    @PostMapping("/mark")
    public String markAttendance(@RequestParam Long studentId,
                                  @RequestParam Long courseId,
                                  @RequestParam boolean present) {
        attendanceService.markAttendance(studentId, courseId, present);
        return "redirect:/attendance";
    }

    @GetMapping("/view")
    public String viewAttendance(@RequestParam(required = false) Long courseId,
                                  @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                  Model model) {
        if (courseId != null && date != null) {
            List<Attendance> records = attendanceService.getAttendanceByCourseAndDate(courseId, date);
            model.addAttribute("records", records);
        }
        model.addAttribute("courses", courseService.getAllCourses());
        return "view-attendance";
    }

    @GetMapping("/report/{studentId}")
    public String studentReport(@PathVariable Long studentId, Model model) {
        model.addAttribute("student", studentService.getStudentById(studentId));
        model.addAttribute("courses", courseService.getAllCourses());
        model.addAttribute("records", attendanceService.getAttendanceByStudent(studentId));
        return "student-report";
    }
}
