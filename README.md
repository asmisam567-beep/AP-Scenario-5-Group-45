# ITS66704 – Scenario 5: Textbook Exchange Agent (Group 45)

This is Group 45 main base. It contains the application framework, Scenario 5 data, shared textbook domain rules and services, tests, configuration, memory, guardrails, and available development trace evidence. **The five Scenario 5 conversational tools are intentionally not implemented or registered here.** Each member adds their assigned tool on their own branch.

## Requirements

- Java 21
- Maven
- Ollama running locally with the model configured in `config.properties`

## Build and test

From the project root:

```bash
mvn clean verify
```

## Run the application

```bash
mvn -q exec:java -Dexec.mainClass=my.edu.taylors.ap.App
```

## Five-tool ownership

The five tools are **not included yet**. Each member creates their assigned controller, service, and tests on their feature branch. See [`docs/TOOL_DIVISION.md`](docs/TOOL_DIVISION.md) for the assignment and class names.

| Tool | Assigned function | Suggested controller | Suggested service |
|---|---|---|---|
| Tool 1 | Search Books | `BookSearchController` | `BookSearchService` |
| Tool 2 | Suggest Price | `PriceSuggestionController` | `PriceSuggestionService` |
| Tool 3 | Find Listings | `ListingSearchController` | `ListingSearchService` |
| Tool 4 | Create Listing | `ListingCreationController` | `ListingCreationService` |
| Tool 5 | Express Interest | `InterestController` | `InterestService` |

up 45 integration base: individual tool implementations are delivered as separate feature-branch ZIP packages. See `docs/GITHUB_TOOL_INTEGRATION.md`. T5 recognises checksum-valid ISBN-13 values before phone-number detection.
