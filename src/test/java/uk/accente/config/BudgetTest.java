package uk.accente.config;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** The daily spending limit. It sits in the same package as Budget so it can choose the date. */
class BudgetTest {

    private static final LocalDate MONDAY = LocalDate.of(2026, 12, 14);
    private static final LocalDate TUESDAY = MONDAY.plusDays(1);

    @Test
    void theCallAfterTheLastAllowedOneIsRefusedWith429() {
        Budget budget = new Budget(3);
        budget.spendOn(MONDAY);
        budget.spendOn(MONDAY);
        budget.spendOn(MONDAY);

        ResponseStatusException refused = assertThrows(ResponseStatusException.class, () -> budget.spendOn(MONDAY));
        assertEquals(HttpStatus.TOO_MANY_REQUESTS, refused.getStatusCode());
    }

    @Test
    void aNewDayStartsTheCountAgain() {
        Budget budget = new Budget(1);
        budget.spendOn(MONDAY);
        assertThrows(ResponseStatusException.class, () -> budget.spendOn(MONDAY));

        budget.spendOn(TUESDAY);   // no exception: Tuesday has its own allowance
        assertThrows(ResponseStatusException.class, () -> budget.spendOn(TUESDAY));
    }

    @Test
    void zeroMeansNoLimit() {
        Budget budget = new Budget(0);
        for (int i = 0; i < 10_000; i++) {
            budget.spendOn(MONDAY);
        }
        assertEquals(0, budget.callsPerDay());
    }

    @Test
    void itReportsWhatHasBeenUsedToday() {
        Budget budget = new Budget(100);
        assertEquals(0, budget.usedToday());
        budget.spend();
        budget.spend();
        assertEquals(2, budget.usedToday());
        assertEquals(100, budget.callsPerDay());
    }
}
