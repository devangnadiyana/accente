package uk.accente.api;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import uk.accente.atlas.AtlasLoader;
import uk.accente.check.CheckService;
import uk.accente.config.Budget;
import uk.accente.conversation.ConversationRecords;
import uk.accente.learner.ProfileService;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The numbers for the demand test: how many people took the listening check, per city.
 *
 *   GET /api/admin/stats      with the header  X-Admin-Token: <the value of ADMIN_TOKEN>
 *
 * It is private. The password is the ADMIN_TOKEN environment variable. If that is not set,
 * this page answers 404 as if it did not exist, so a forgotten setting can never leave it open.
 * A wrong password also gets 404, not "wrong password", so a stranger cannot even tell there is
 * something here to guess at.
 */
@RestController
public class StatsController {

    private final String adminToken;
    private final AtlasLoader atlas;
    private final CheckService checks;
    private final ConversationRecords threadDirectory;
    private final ProfileService profiles;
    private final Budget budget;

    public StatsController(@Value("${accente.admin.token:}") String adminToken, AtlasLoader atlas,
                           CheckService checks, ConversationRecords threadDirectory, ProfileService profiles,
                           Budget budget) {
        this.adminToken = adminToken;
        this.atlas = atlas;
        this.checks = checks;
        this.threadDirectory = threadDirectory;
        this.profiles = profiles;
        this.budget = budget;
    }

    @GetMapping("/api/admin/stats")
    public Map<String, Object> stats(@RequestHeader(name = "X-Admin-Token", required = false) String token) {
        if (adminToken.isBlank() || !adminToken.equals(token)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        // LinkedHashMap keeps the order things are put in, so the JSON reads top to bottom as written here.
        Map<String, Object> byCity = new LinkedHashMap<>();
        for (String city : atlas.cities()) {
            Map<String, Object> numbers = new LinkedHashMap<>();
            numbers.put("checksStarted", checks.countStarted(city));
            numbers.put("learners", profiles.countLearners(city));
            byCity.put(city, numbers);
        }

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("cities", byCity);
        stats.put("learners", profiles.countLearners());
        stats.put("clipAnswers", checks.countAnswers());
        stats.put("conversations", threadDirectory.countConversations());
        stats.put("repeatsAskedFor", threadDirectory.countBreakdowns());
        stats.put("paidCallsToday", budget.usedToday());
        stats.put("paidCallsAllowedPerDay", budget.callsPerDay());
        return stats;
    }
}
