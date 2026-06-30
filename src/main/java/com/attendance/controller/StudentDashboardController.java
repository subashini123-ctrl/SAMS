package com.attendance.controller;

import com.attendance.model.User;
import com.attendance.repository.UserRepository;
import com.attendance.service.AttendanceService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/student")
public class StudentDashboardController {

    private final UserRepository userRepository;
    private final AttendanceService attendanceService;

    public StudentDashboardController(UserRepository userRepository,
                                       AttendanceService attendanceService) {
        this.userRepository = userRepository;
        this.attendanceService = attendanceService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth,
                            @RequestParam(required = false) Integer month,
                            @RequestParam(required = false) Integer year,
                            Model model) {
        User user = userRepository.findByUsername(auth.getName()).orElseThrow();
        
        // Only students should have student associations
        if (user.getStudent() == null) {
            return "redirect:/login?error=true";
        }
        
        Long studentId = user.getStudent().getId();

        int currentMonth = month != null ? month : LocalDate.now().getMonthValue();
        int currentYear = year != null ? year : LocalDate.now().getYear();

        var attendanceList = attendanceService.getStudentAttendanceByMonth(studentId, currentYear, currentMonth);

        Map<Integer, Boolean> calendarData = attendanceList.stream()
                .collect(Collectors.toMap(
                        a -> a.getDate().getDayOfMonth(),
                        a -> a.isPresent()
                ));

        YearMonth ym = YearMonth.of(currentYear, currentMonth);
        int daysInMonth = ym.lengthOfMonth();
        int firstDayOfWeek = ym.atDay(1).getDayOfWeek().getValue();

        model.addAttribute("student", user.getStudent());
        model.addAttribute("calendarData", calendarData);
        model.addAttribute("month", currentMonth);
        model.addAttribute("year", currentYear);
        model.addAttribute("daysInMonth", daysInMonth);
        model.addAttribute("firstDayOfWeek", firstDayOfWeek);
        model.addAttribute("monthName", ym.getMonth().name());
        model.addAttribute("records", attendanceList);

        long presentCount = attendanceList.stream().filter(a -> a.isPresent()).count();
        long absentCount = attendanceList.size() - presentCount;
        double percentage = attendanceList.isEmpty() ? 0.0 : (double) presentCount / attendanceList.size() * 100;
        model.addAttribute("presentCount", presentCount);
        model.addAttribute("absentCount", absentCount);
        model.addAttribute("percentage", String.format("%.1f", percentage));

        model.addAttribute("prevMonth", currentMonth == 1 ? 12 : currentMonth - 1);
        model.addAttribute("prevYear", currentMonth == 1 ? currentYear - 1 : currentYear);
        model.addAttribute("nextMonth", currentMonth == 12 ? 1 : currentMonth + 1);
        model.addAttribute("nextYear", currentMonth == 12 ? currentYear + 1 : currentYear);

        return "student-dashboard";
    }
}
