
// AI-ASSISTED: ChatGPT (OpenAI), 2026-12-12
package my.edu.taylors.ap.scenario.textbooks;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.guardrail.OutputGuardrail;
import dev.langchain4j.guardrail.OutputGuardrailResult;
import my.edu.taylors.ap.trace.TraceLogger;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ContactPrivacyGuardrail implements OutputGuardrail {

    static final Pattern EMAIL = Pattern.compile(
            "[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+"
    );

    static final Pattern PHONE = Pattern.compile(
            "(?<!\\d)(?:\\+?\\d{1,3}[\\s().-]*)?"
                    + "(?:\\(?\\d{2,4}\\)?[\\s().-]*)?"
                    + "\\d{3,4}[\\s.-]?\\d{4}(?!\\d)"
    );

    static final Pattern ISBN_13 = Pattern.compile(
            "(?<![A-Za-z0-9])97[89](?:[- ]?\\d){10}(?![A-Za-z0-9])"
    );

    private final TraceLogger trace;

    public ContactPrivacyGuardrail(TraceLogger trace) {
        this.trace = trace;
    }

    @Override
    public OutputGuardrailResult validate(AiMessage responseFromLLM) {

        String text = responseFromLLM.text() == null
                ? "" : responseFromLLM.text();

        String textForPhoneScan = maskValidIsbn13(text);

        // Detect personal contact information
        if (EMAIL.matcher(text).find()
                || PHONE.matcher(textForPhoneScan).find()) {

            trace.log("guardrail.output", Map.of(
                    "rule", "T5",
                    "result", "reprompt"
            ));

            return reprompt(
                    "T5: contact details in answer",
                    "Rewrite without any e-mail address or phone number. "
                            + "Meet-ups are arranged through the platform."
            );
        }

        // Record successful validation
        trace.log("guardrail.output", Map.of(
                "rule", "T5",
                "result", "pass"
        ));

        return success();
    }

    // Prevent valid ISBN-13 identifiers from being
    // incorrectly detected as phone numbers
    static String maskValidIsbn13(String text) {

        Matcher matcher = ISBN_13.matcher(text);
        StringBuffer masked = new StringBuffer();

        while (matcher.find()) {

            String candidate = matcher.group();

            if (isValidIsbn13(candidate)) {
                matcher.appendReplacement(masked, " ");
            } else {
                matcher.appendReplacement(
                        masked,
                        Matcher.quoteReplacement(candidate)
                );
            }
        }

        matcher.appendTail(masked);

        return masked.toString();
    }

    // Validate ISBN-13 using its checksum
    static boolean isValidIsbn13(String value) {

        String digits = value == null
                ? "" : value.replaceAll("\\D", "");

        if (digits.length() != 13
                || !(digits.startsWith("978")
                || digits.startsWith("979"))) {

            return false;
        }

        int sum = 0;

        for (int i = 0; i < 12; i++) {

            sum += Character.digit(digits.charAt(i), 10)
                    * (i % 2 == 0 ? 1 : 3);
        }

        int checkDigit = (10 - (sum % 10)) % 10;

        return checkDigit
                == Character.digit(digits.charAt(12), 10);
    }
}
