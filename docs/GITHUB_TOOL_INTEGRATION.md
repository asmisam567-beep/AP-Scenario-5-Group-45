# Group 45 GitHub integration guide

This is the shared Scenario 5 base branch. It intentionally has no registered conversational tools yet.
Each member should create a feature branch from `main`, copy their assigned tool's controller, service and tests from their tool ZIP into the matching package paths, register the controller in `TextbooksModule.tools()`, run `mvn clean verify`, and open a PR targeting `main`.

Do not replace `TextbooksModule.java` wholesale from an individual tool ZIP. Each PR should add only its controller/service, tests, and a minimal registration change. Resolve concurrent edits to `TextbooksModule.tools()` together.

## Trace evidence
The application-level TraceLogger records model requests/responses and tool calls/results in `runtime/traces/trace-YYYY-MM-DD.jsonl`. A genuine successful invocation should produce a `tool.call` and matching `tool.result` event. Each tool package contains `evidence/TRACE_RECORD.md` as a checklist/template. It is deliberately not a fabricated trace: run the app, invoke that tool, preserve the generated JSONL unchanged, and record the relevant sequence numbers and TraceVerifier result.
