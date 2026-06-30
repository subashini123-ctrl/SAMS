package com.attendance.controller;

import com.attendance.service.AttendanceService;
import com.attendance.service.CourseService;
import com.attendance.service.StudentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/teacher")
public class TeacherController {

    private final StudentService studentService;
    private final CourseService courseService;
    private final AttendanceService attendanceService;

    public TeacherController(StudentService studentService,
                              CourseService courseService,
                              AttendanceService attendanceService) {
        this.studentService = studentService;
        this.courseService = courseService;
        this.attendanceService = attendanceService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("students", studentService.getAllStudents());
        model.addAttribute("courses", courseService.getAllCourses());
        model.addAttribute("totalStudents", studentService.getAllStudents().size());
        model.addAttribute("totalCourses", courseService.getAllCourses().size());
        model.addAttribute("totalRecords", attendanceService.getAllAttendances().size());
        return "teacher-dashboard";
    }
}
