package uk.accente.commoImperium.api;

import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


import uk.accente.commoImperium.Persona;
import uk.accente.commoImperium.conversation.ConversationRecords;
import uk.accente.commoImperium.persona.PersonaLoader;
import uk.accente.commoImperium.persona.PersonaService;

import java.util.Map;

//this class answers requests from the internet and what its method returns is the response
@RestController
@Service

public class ReplyController {


    private final PersonaService characterFeatures;
    private final ConversationRecords threadDirectory;
    private final PersonaLoader character;

    public ReplyController(PersonaService characterFeatures, ConversationRecords threadDirectory, PersonaLoader character){
        this.characterFeatures = characterFeatures;
        this.threadDirectory = threadDirectory;
        //P = p;

        this.character = character;
    }

    // When someone visits /api/reply, run this method.
    // @RequestParam String text = "take the value after text= in the address".
    // So /api/reply?text=hello makes the variable "text" equal to "hello".
    // GET is used for now so you can test from the address bar. Later it becomes
    // POST, because GET is meant for fetching, not for work that costs money.
    @GetMapping("/api/reply")
    public Map<String, Object> reply(@RequestParam String text, Persona P){

        return Map.of(
                "you", text,
                "morag", characterFeatures.reply(text, P));
    }

}
