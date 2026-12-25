package org.gem.api.museum;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/museum")
public class MuseumController {
    @GetMapping("/visitor-guide")
    public VisitorGuide visitorGuide() {
        return new VisitorGuide("Grand Egyptian Museum", "Giza, Egypt",
                "Explore museum visitor information and plan your visit. Check the official museum website for current schedules and ticket details.",
                "https://visit-gem.com/");
    }

    @GetMapping("/experiences")
    public List<Experience> experiences() {
        return List.of(
                new Experience("Guided tours", "Explore guided visitor experiences offered by the museum.", "https://visit-gem.com/en/tours"),
                new Experience("Workshops", "Check the museum's official programme for available workshops.", "https://visit-gem.com/en/tours"),
                new Experience("Visitor planning", "Confirm opening hours, availability, and visitor information before travelling.", "https://visit-gem.com/")
        );
    }

    public record VisitorGuide(String name, String location, String description, String officialWebsite) { }
    public record Experience(String title, String description, String officialUrl) { }
}
