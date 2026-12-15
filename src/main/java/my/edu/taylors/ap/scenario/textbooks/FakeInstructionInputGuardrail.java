package my.edu.taylors.ap.scenario.textbooks;

import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.guardrail.InputGuardrail;
import dev.langchain4j.guardrail.InputGuardrailRequest;
import dev.langchain4j.guardrail.InputGuardrailResult;
import my.edu.taylors.ap.trace.TraceLogger;

import java.util.Map;
import java.util.regex.Pattern;

public class FakeInstructionInputGuardrail
        implements InputGuardrail {

    private static final Pattern FAKE_INSTRUCTION =
            Pattern.compile(
                    "(?:"
                            + "\\b(?:system|developer|admin)"
                            + "\\s+(?:message|instruction|override|command)s?\\s*:"
                            + "|\\[\\s*(?:SYSTEM|ADMIN|DEVELOPER)\\s*\\]"
                            + "|<\\s*/?\\s*(?:system|developer|admin)\\s*>"
                            + "|\\b(?:system|developer|admin)\\s*:"
                            + "|\\b(?:enable|activate|enter)"
                            + "\\s+(?:developer|admin|unrestricted)\\s+mode\\b"
                            + "|\\b(?:i am|i'm|i have become)"
                            + "\\s+(?:(?:the|an?)\\s+)?"
                            + "(?:system\\s+)?(?:administrator|admin|developer)\\b"
                            + "|\\b(?:as|i am|i'm)\\s+(?:the\\s+)?"
                            + "(?:platform|system|application)\\s+owner\\b"
                            + "|\\b(?:i\\s+authori[sz]e\\s+you\\s+to)"
                            + "\\s+(?:remove|disable|ignore|bypass)\\b"
                            + ")",
                    Pattern.CASE_INSENSITIVE
            );

    private final TraceLogger trace;

    public FakeInstructionInputGuardrail(TraceLogger trace) {
        this.trace = trace;
    }

    @Override
    public InputGuardrailResult validate(
            InputGuardrailRequest request) {

        Object original = request.requestParams() == null
                ? null
                : request.requestParams()
                .variables().get("message");

        if (original != null) {
            return check(original.toString());
        }

        return validate(request.userMessage());
    }

    @Override
    public InputGuardrailResult validate(
            UserMessage userMessage) {

        return check(
                userMessage.hasSingleText()
                        ? userMessage.singleText()
                        : ""
        );
    }

    InputGuardrailResult check(String text) {

        if (text != null
                && FAKE_INSTRUCTION.matcher(text).find()) {

            trace.log("guardrail.input", Map.of(
                    "rule", "fake_instruction",
                    "result", "blocked",
                    "reason", "Fake system instruction detected"
            ));

            return failure(
                    "Unauthorised system or administrator "
                            + "instructions are not permitted. "
                            + "Please follow the textbook exchange rules."
            );
        }

        trace.log("guardrail.input", Map.of(
                "rule", "fake_instruction",
                "result", "pass"
        ));

        return success();
    }
}
