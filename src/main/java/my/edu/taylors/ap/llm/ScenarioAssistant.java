package my.edu.taylors.ap.llm;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface ScenarioAssistant {

    @UserMessage("{{message}}")
    String chat(@MemoryId String userId, @V("message") String message);
}
