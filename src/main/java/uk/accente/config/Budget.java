package uk.accente.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.ZoneOffset;

/**
 * The app's own spending limit: how many paid calls it may make in one day.
 *
 * Three providers cost money per use: the language model (Anthropic), text to speech
 * (ElevenLabs) and speech to text (Deepgram). The app has no passwords, so anyone who finds
 * the address can use them. This class is the backstop: each real provider calls spend() just
 * before it spends money, and once the day's allowance is used up the app answers 429
 * ("too many requests") until midnight UTC.
 *
 * One spoken turn is three paid calls: transcription, reply and speech. A typed turn that is
 * read aloud is two.
 * The allowance is accente.budget.calls-per-day; 0 switches the limit off.
 *
 * What it is not: a limit per person. One heavy user can still use up everyone's day. It also
 * counts in memory, so the count restarts when the app restarts. Both are fine for a first
 * version. Also set a monthly limit on each provider's own website: that is the real ceiling.
 */
@Service
public class Budget {

    private final int callsPerDay;
    private LocalDate day;   // the day that "used" is counting
    private int used;

    public Budget(@Value("${accente.budget.calls-per-day:0}") int callsPerDay) {
        this.callsPerDay = callsPerDay;
    }

    /** Call this just before any request that costs money. */
    public void spend() {
        // UTC so that "today" does not depend on where the server happens to be.
        spendOn(LocalDate.now(ZoneOffset.UTC));
    }

    /**
     * The same, with the date passed in, so that a test can control the date.
     *
     * "synchronized" lets only one request at a time run this method. Without it, two requests
     * arriving in the same instant could both read used = 99, both add one, and both write 100:
     * two calls made, one counted.
     */
    synchronized void spendOn(LocalDate today) {
        if (!today.equals(day)) {
            day = today;   // first call of a new day: start counting again
            used = 0;
        }
        if (callsPerDay > 0 && used >= callsPerDay) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Accentè has reached its limit for today. Please come back tomorrow.");
        }
        used++;
    }

    public synchronized int usedToday() {
        return LocalDate.now(ZoneOffset.UTC).equals(day) ? used : 0;
    }

    public int callsPerDay() {
        return callsPerDay;
    }
}
