package uk.accente.data;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Makes several database writes behave as one: either all of them are saved, or none is.
 *
 * One turn of a chat writes several rows: the learner's line, maybe a breakdown, the evidence,
 * the difficulty and the character's line. If something failed half way, the chat would be
 * left half-written. Doing the writes in one transaction stops that.
 *
 * It has to be a class of its own. Spring adds the transaction by wrapping this object, and
 * the wrapper only sees calls that come from another class. A method calling its neighbour in
 * the same class would go straight past it.
 */
@Service
public class AllOrNothing {

    @Transactional
    public void write(Runnable writes) {
        writes.run();
    }
}
