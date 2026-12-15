package my.edu.taylors.ap.scenario.common;

import dev.langchain4j.guardrail.InputGuardrail;
import dev.langchain4j.guardrail.OutputGuardrail;
import my.edu.taylors.ap.config.Scenario;

import java.nio.file.Path;
import java.util.List;

public interface ScenarioModule {

    Scenario scenario();

    List<Object> tools();

    List<InputGuardrail> inputGuardrails();

    List<OutputGuardrail> outputGuardrails();

    String structuredActionLabel();

    default String defaultUserId() {
        return "customer1";
    }

    List<Path> dataFiles();

    StructuredResult runStructured(String userId, String userText) throws RuleViolationException;
}
