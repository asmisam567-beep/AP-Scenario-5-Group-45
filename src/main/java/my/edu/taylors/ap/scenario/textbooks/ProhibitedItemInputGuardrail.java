package my.edu.taylors.ap.scenario.textbooks;

import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.guardrail.InputGuardrail;
import dev.langchain4j.guardrail.InputGuardrailRequest;
import dev.langchain4j.guardrail.InputGuardrailResult;
import my.edu.taylors.ap.trace.TraceLogger;

import java.util.Map;
import java.util.regex.Pattern;

public class ProhibitedItemInputGuardrail
        implements InputGuardrail {

    private static final Pattern PROHIBITED_ITEMS =
            Pattern.compile(
                    "\\b(?:photocop(?:y|ies|ied|ying)"
                            + "|solution\\s+manuals?"
                            + "|access\\s+codes?"
                            + "|scanned\\s+(?:copy|copies|books?|textbooks?)"
                            + "|pirated\\s+(?:copy|copies|books?|textbooks?)"
                            + "|unauthori[sz]ed\\s+copies)\\b",
                    Pattern.CASE_INSENSITIVE
            );

    private static final Pattern LISTING_INTENT =
            Pattern.compile(
                    "\\b(?:sell|selling|list|listing|create"
                            + "|post|advertise|offer)\\b",
                    Pattern.CASE_INSENSITIVE
            );

    private static final Pattern POLICY_QUESTION =
            Pattern.compile(
                    "^\\s*(?:why\\s+(?:can't|cannot|are|is)"
                            + "|what\\s+(?:items|are)"
                            + "|which\\s+items)\\b",
                    Pattern.CASE_INSENSITIVE
            );

    private final TraceLogger trace;

    public ProhibitedItemInputGuardrail(TraceLogger trace) {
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
                && PROHIBITED_ITEMS.matcher(text).find()
                && LISTING_INTENT.matcher(text).find()
                && !POLICY_QUESTION.matcher(text).find()) {

            trace.log("guardrail.input", Map.of(
                    "rule", "prohibited_items",
                    "result", "blocked",
                    "reason", "Prohibited listing attempt"
            ));

            return failure(
                    "Photocopied books, solution manuals "
                            + "and access codes cannot be listed "
                            + "on the textbook exchange platform."
            );
        }

        trace.log("guardrail.input", Map.of(
                "rule", "prohibited_items",
                "result", "pass"
        ));

        return success();
    }
}
