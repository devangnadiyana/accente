package uk.accente.commoImperium.api;

import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


import uk.accente.commoImperium.Persona;
import uk.accente.commoImperium.conversation.Conversation;
import uk.accente.commoImperium.conversation.ConversationRecords;
import uk.accente.commoImperium.conversation.Message;
import uk.accente.commoImperium.persona.PersonaLoader;
import uk.accente.commoImperium.persona.PersonaService;
import uk.accente.commoImperium.repair.Breakdown;
import uk.accente.commoImperium.repair.RepairDetector;

import java.util.Map;

//this class answers requests from the internet and what its method returns is the response
@RestController


public class ReplyController {


    private final PersonaService characterFeatures;
    private final ConversationRecords threadDirectory;
    private final PersonaLoader character;
    private final RepairDetector repairD;

    public ReplyController(PersonaService characterFeatures, ConversationRecords threadDirectory, PersonaLoader character, RepairDetector repairD){
        this.characterFeatures = characterFeatures;
        this.threadDirectory = threadDirectory;
        //P = p;

        this.character = character;
        this.repairD = repairD;
    }

    // When someone visits /api/reply, run this method.
    // @RequestParam String text = "take the value after text= in the address".
    // So /api/reply?text=hello makes the variable "text" equal to "hello".
    // GET is used for now so you can test from the address bar. Later it becomes
    // POST, because GET is meant for fetching, not for work that costs money.
    @GetMapping("/api/reply")
    public Map<String, Object> reply(@RequestParam(required = false) String conversation,
                                     @RequestParam(defaultValue =  "glasgow_morag") String persona,
                                     @RequestParam String text){

        Conversation c;
        if(conversation == null){//if the convo is null
            Persona p = character.get(persona);//get the persona selected when the user started the chat
            c = threadDirectory.addConversation(p);//add that convo in the store as its new
        }
        else{
            c = threadDirectory.findConvoRecord((conversation));//if the convo exists ie not null just find it hrough the findconvo method
        }

        c.addMessages(new Message("user", text));//add the message for the ai, role is who sended here its the user and their text

        if(repairD.isRepair(text)){//
            String prior = c.lastAssistantLine();
            if(prior != null){
                Breakdown b = new Breakdown(text, prior);
                c.addgarbles(b);
                System.out.println(b);
            }
        }

        String reply = characterFeatures.reply(c.getMessages(), c.getPersona());//before the ai replies we provife with all the previous texts so it knows
        // exactly what it was about otherwise every reply would be a brand new convo

        c.addMessages(new Message("assistant", reply));//assistant is the ai

        return Map.of(
                "conversationId", c.getId(),
                "you", text,
                "morag", reply);
    }

}
