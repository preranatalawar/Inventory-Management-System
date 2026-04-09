package com.possession.controller;

import com.possession.service.PossessionService;
import com.possession.service.ReminderService;
import com.possession.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.Map;

@Controller
public class HomeController {
    
    @Autowired
    private PossessionService possessionService;
    
    @Autowired
    private ReminderService reminderService;
    
    @Autowired
    private StatisticsService statisticsService;
    
    @GetMapping("/")
    public String home(Model model) {
        Map<String, Object> stats = statisticsService.getDashboardStatistics();
        
        model.addAttribute("stats", stats);
        model.addAttribute("possessions", possessionService.getAllPossessionsWithReminders());
        model.addAttribute("reminders", reminderService.getAllReminders());
        
        return "index";
    }
} 