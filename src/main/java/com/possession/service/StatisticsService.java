package com.possession.service;

import com.possession.model.Possession;
import com.possession.model.Reminder;
import com.possession.repository.PossessionRepository;
import com.possession.repository.ReminderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatisticsService {
    
    @Autowired
    private PossessionRepository possessionRepository;
    
    @Autowired
    private ReminderRepository reminderRepository;
    
    public Map<String, Object> getDashboardStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        List<Possession> allPossessions = possessionRepository.findAll();
        
        stats.put("totalPossessions", allPossessions.size());
        stats.put("totalValue", calculateTotalValue(allPossessions));
        stats.put("totalCategories", countCategories(allPossessions));
        stats.put("duplicateCount", countDuplicates(allPossessions));
        stats.put("pendingReminders", countPendingReminders());
        stats.put("averageValue", calculateAverageValue(allPossessions));
        stats.put("mostValuableItem", findMostValuableItem(allPossessions));
        stats.put("categoryBreakdown", getCategoryBreakdown(allPossessions));
        stats.put("valueBreakdown", getValueBreakdown(allPossessions));
        stats.put("recentPossessions", getRecentPossessions(allPossessions, 5));
        stats.put("upcomingReminders", getUpcomingReminders(7));
        
        return stats;
    }
    
    private BigDecimal calculateTotalValue(List<Possession> possessions) {
        Double total = possessions.stream()
                .filter(p -> p.getValue() != null)
                .mapToDouble(Possession::getValue)
                .sum();
        return BigDecimal.valueOf(total);
    }
    
    private int countCategories(List<Possession> possessions) {
        return (int) possessions.stream()
                .map(Possession::getCategory)
                .filter(Objects::nonNull)
                .distinct()
                .count();
    }
    
    private int countDuplicates(List<Possession> possessions) {
        return (int) possessions.stream()
                .filter(p -> p.getSerialNumber() != null && !p.getSerialNumber().isEmpty())
                .collect(Collectors.groupingBy(Possession::getSerialNumber))
                .values().stream()
                .filter(list -> list.size() > 1)
                .count();
    }
    
    private int countPendingReminders() {
        return reminderRepository.findByCompletedFalse().size();
    }
    
    private BigDecimal calculateAverageValue(List<Possession> possessions) {
        List<Possession> withValue = possessions.stream()
                .filter(p -> p.getValue() != null)
                .collect(Collectors.toList());
        
        if (withValue.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        Double average = withValue.stream()
                .mapToDouble(Possession::getValue)
                .average()
                .orElse(0.0);
        
        return BigDecimal.valueOf(average);
    }
    
    private Map<String, Object> findMostValuableItem(List<Possession> possessions) {
        Optional<Possession> most = possessions.stream()
                .filter(p -> p.getValue() != null)
                .max(Comparator.comparingDouble(Possession::getValue));
        
        Map<String, Object> item = new HashMap<>();
        if (most.isPresent()) {
            Possession p = most.get();
            item.put("name", p.getName());
            item.put("value", BigDecimal.valueOf(p.getValue()));
            item.put("category", p.getCategory());
        }
        return item;
    }
    
    private Map<String, Integer> getCategoryBreakdown(List<Possession> possessions) {
        return possessions.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getCategory() != null ? p.getCategory() : "Uncategorized",
                        Collectors.summingInt(e -> 1)
                ));
    }
    
    private Map<String, Integer> getValueBreakdown(List<Possession> possessions) {
        Map<String, Integer> breakdown = new LinkedHashMap<>();
        
        int under100 = (int) possessions.stream()
                .filter(p -> p.getValue() != null && p.getValue() < 100)
                .count();
        int from100to500 = (int) possessions.stream()
                .filter(p -> p.getValue() != null && p.getValue() >= 100 && p.getValue() < 500)
                .count();
        int from500to1000 = (int) possessions.stream()
                .filter(p -> p.getValue() != null && p.getValue() >= 500 && p.getValue() < 1000)
                .count();
        int over1000 = (int) possessions.stream()
                .filter(p -> p.getValue() != null && p.getValue() >= 1000)
                .count();
        
        breakdown.put("Under $100", under100);
        breakdown.put("$100 - $500", from100to500);
        breakdown.put("$500 - $1000", from500to1000);
        breakdown.put("Over $1000", over1000);
        
        return breakdown;
    }
    
    private List<Possession> getRecentPossessions(List<Possession> possessions, int limit) {
        return possessions.stream()
                .sorted(Comparator.comparing(Possession::getId).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }
    
    private List<Reminder> getUpcomingReminders(int daysAhead) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime future = now.plusDays(daysAhead);
        return reminderRepository.findByReminderDateBetweenAndCompletedFalse(now, future);
    }
}
