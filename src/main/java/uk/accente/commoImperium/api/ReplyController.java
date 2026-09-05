package uk.accente.commoImperium.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uk.accente.commoImperium.morag.MoragService;

import java.util.Map;

@RestController
public class ReplyController {

    private final MoragService morag;

    public ReplyController(MoragService morag){
        this.morag = morag;
    }

    @GetMapping("/api/reply")
    public Map<String, Object> reply(@RequestParam String text){

        return Map.of(
                "you", text,
                "morag", morag.reply(text)
        );
    }

}
