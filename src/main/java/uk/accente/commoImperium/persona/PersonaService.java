package uk.accente.commoImperium.persona;

// value pulls a seeting out of the application properties
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;//mediatype is a label meaning its json
import org.springframework.stereotype.Service;//service marks this the class spring should build and manage
import org.springframework.web.client.RestClient;//its spring's tool for calling other websites
import uk.accente.commoImperium.Persona;
import uk.accente.commoImperium.conversation.Conversation;
import uk.accente.commoImperium.conversation.Message;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

//service just says like build one of these when the app starts keep it ready and hand it to any
//any class that asks for it
@Service

public class PersonaService {

    //this is like that morag woman's caracter brief this text is ent to the ai and gives the anthropic
    //ai a brief like a director tells the actor about the character



//this send the request to the other website. once created and then reused for
    // the direction /api/health  answers the requests . this class makes them

    private final RestClient http = RestClient.create();//creates the tool that makes the http request

    //obviously final because apikey model wont change once set in the constructor
    private final String apiKey;
    private final String model;


//constructor runs when the spring builds this class at startup. @Value("${anthropic.api.key} looks in
    /*
    application properties for the anthorpic.api.key and passe its value here

morag service is asking, and /api/health is the one being asked
     */
    public PersonaService(@Value ("${anthropic.api.key}")
                        String apiKey, @Value("${anthropic.model}") String model){

        this.apiKey = apiKey;//saves the incoming value into the class
        this.model = model;//same
    }

    public String reply(ArrayList<Message> history, Persona p){// the main function, imput what the learner said, and output what morang reply in strings
        List<Map<String, String>> a = new ArrayList<>();

        for (Message i : history){
            a.add(Map.of("role", i.role(), "content", i.text()));
        }
        Map<String, Object> body = Map.of(//builds the data parcel that will be sent to anthropic
                "model", model,// this says which ai model to answer
                "max_tokens", 300,//no more than 300 tokens for the reply
                "system", p.prompt(),//send morag's character instructuions
                "messages", a// send the actual conversation
        );

        Map response = http.post()//start buildimg a post request
                .uri("https://api.anthropic.com/v1/messages")//says where to send it
                .header("x-api-key", apiKey)// adds the api key
                .header("anthropic-version", "2023-06-01")//
                .contentType(MediaType.APPLICATION_JSON)//says the request body is json
                .body(body)//attaches the parcel you built
                .retrieve()//[sends the request and waits for the response
                .body(Map.class);// takes the anthropic s json reply and converst it into a java map

        List<Map<String, Object>> content = (List<Map<String, Object>>) response.get("content");//opens the content part of the anthropic s reply
        return (String) content.get(0).get("text");//pulls the word claude generated, content.get take the first response part

    }

}
