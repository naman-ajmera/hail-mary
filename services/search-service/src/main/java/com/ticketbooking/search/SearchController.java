package com.ticketbooking.search;

import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final EventSearchRepository eventSearchRepository;

    public SearchController(EventSearchRepository eventSearchRepository) {
        this.eventSearchRepository = eventSearchRepository;
    }

    @GetMapping
    public List<EventSummary> search(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String category) {
        String query = q.toLowerCase(Locale.ROOT).trim();
        return eventSearchRepository.findAll().stream()
                .filter(e -> query.isBlank()
                        || (e.getTitle() != null && e.getTitle().toLowerCase(Locale.ROOT).contains(query))
                        || (e.getCity() != null && e.getCity().toLowerCase(Locale.ROOT).contains(query))
                        || (e.getCategory() != null && e.getCategory().toLowerCase(Locale.ROOT).contains(query)))
                .filter(e -> city == null || city.isBlank() || city.equalsIgnoreCase("All Cities")
                        || (e.getCity() != null && e.getCity().equalsIgnoreCase(city.trim())))
                .filter(e -> category == null || category.isBlank() || category.equalsIgnoreCase("ALL")
                        || (e.getCategory() != null && e.getCategory().equalsIgnoreCase(category.trim())))
                .map(e -> new EventSummary(
                        e.getId(),
                        e.getTitle(),
                        e.getCity(),
                        e.getCategory(),
                        LocalDate.now()))
                .toList();
    }

    public record EventSummary(String eventId, String title, String city, String category, LocalDate date) {
    }
}
