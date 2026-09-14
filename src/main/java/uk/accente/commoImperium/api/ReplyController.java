package uk.accente.commoImperium.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


import uk.accente.commoImperium.morag.MoragService;

import java.util.Map;

//this class answers requests from the internet and what its method returns is the response
@RestController
public class ReplyController {


    private final MoragService morag;

    //do NOT write "new MoragService(...)".
    //     Spring already built one (because of @Service) and passes it in here.
    //     This handing-over is called DEPENDENCY INJECTION - you declare what you need,
    //     Spring supplies it. Why it matters: in a test, Spring could hand in a FAKE
    //     brain that costs nothing, and this class would never know the difference.
    public ReplyController(MoragService morag){
        this.morag = morag;
    }

    // When someone visits /api/reply, run this method.
    // @RequestParam String text = "take the value after text= in the address".
    // So /api/reply?text=hello makes the variable "text" equal to "hello".
    // GET is used for now so you can test from the address bar. Later it becomes
    // POST, because GET is meant for fetching, not for work that costs money.
    @GetMapping("/api/reply")
    public Map<String, Object> reply(@RequestParam String text){

        return Map.of(
                "you", text,
                "morag", morag.reply(text)
        );
    }

}
