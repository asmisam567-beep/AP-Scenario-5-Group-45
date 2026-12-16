# AI Usage Log

Record EVERY use of an AI assistant for this assignment (chatbots, coding assistants, IDE completion). Undeclared use is academic misconduct; declared use is assessed in the viva.

| Date | Member | Tool | What I asked (short) | What I used from the answer | Files affected |
|------|--------|------|----------------------|------------------------------|----------------|
| 29 Nov 2026 | Muhammad Khalid | Claude (Anthropic) | Suggest easy improvements to my searchBooks tool, add hyphenated ISBN output, and write a test class for it | Generated code for word-order title search, hyphenated ISBN input and display, blank-input check, and 11 unit tests; reviewed, compiled and run by me (11/11 pass); I can explain every line | BookSearchController.java, BookSearchService.java, BookSearchServiceTest.java |
| 29 Nov 2026 | Muhammad Khalid | Claude (Anthropic) | Feedback on my A1 and A4 drafts; chunk-size simulation on our docs | Review comments and simulation results; all report text written by me | – |
| 29 Nov 2026 | Muhammad Khalid | Claude (Anthropic) | How to name and commit my trace files | Renaming convention (-hal suffix); contents unchanged | runtime/traces/*-hal*.jsonl |
| 29 Nov 2026 | Asma Ahmed | ChatGPT | Polished and refined the final code to identify and correct mistakes, improve consistency and remove imperfections | Existing functionality retained; code reviewed and tested | Project source code |
| 29 Nov 2026 | Asma Ahmed | ChatGPT | Explained and clarified the assignment requirements and project specifications to support understanding of the expected implementation | Used for guidance and clarification; final implementation decisions made by the team | Assignment requirements and project documentation |
| 29 Nov 2026 | Asma Ahmed | ChatGPT | Explained and helped organise the division of project tasks among group members | Used to clarify task responsibilities and coordinate individual contributions | Project task allocation |
| 29 Nov 2026 | Asma Ahmed | ChatGPT | Assisted with polishing the report, improving clarity and correcting grammatical, formatting and content-related mistakes | Original meaning and team contributions retained | Final project report |
| 16 Dec 2026 | Muhammad Khalid | Claude (Anthropic) | Integrate the Part B branches locally and make them compile | Generated a stand-in for the missing B3 code in TextbooksModule (marked FIXME) and registered tools 1-3; resolved the B2 merge conflict (LoggingRetriever, 350/0/2/0.6) | TextbooksModule.java, AgentRuntime.java, KnowledgeBase.java |
| 16 Dec 2026 | Muhammad Khalid | Claude (Anthropic) | Find why the model claimed actions without calling a tool, and fix the wording | Analysed the trace, compared wordings in a scratch copy, and generated new @Tool descriptions and system prompt rules; no Java logic changed | InterestController.java, ListingCreationController.java, system-prompt.txt |
| 16 Dec 2026 | Muhammad Khalid | Claude (Anthropic) | Find why Check listing invented a price when none was given | Generated new field descriptions for condition and asking price; no Java logic changed | ListingRequest.java |


## Group 45 - Tool 5 and A3

AI tool: OpenAI ChatGPT

Purpose:
- Assistance with InterestController and InterestService.
- Assistance with six unit tests.
- Debugging and integration guidance.
- A3 report and sequence diagram preparation.
- Git and GitHub submission guidance.

Verification:
- Correct repository: 64 tests passed.
- Individual Tool 5: 6 tests passed.
- Previous integrated prototype: 67 tests passed.
- Live execution and JSON persistence verified in the previous prototype.

Known limitations:
- The 72-hour reservation is not enforced by the Java service.
- Final tool registration is assigned to the group integrator.
