# Tool 4 — Create Listing: Trace Evidence

## Source trace

- Original trace file: `runtime/traces/trace-2026-11-24.jsonl`
- Trace session watermark: `ITS66704-G45-KFX4`
- Verification: The original trace file passed the project's `TraceVerifier` with **67 lines — OK**.

## Successful execution

| Trace sequence | Event | Evidence |
|---:|---|---|
| 43 | `tool.call` | `createListing` called for ISBN `9780000000101`, condition `B`, asking price `RM137.00`, and an empty defects field. |
| 44 | `tool.result` | Successful result: listing **TX-0006** created at **RM137.00**. |

## Condition D validation and disclosure

| Trace sequences | Event | Evidence |
|---|---|---|
| 53–55 | `tool.call`, `rule.violation`, `tool.result` | A Condition D listing with an empty defects description was rejected with `MissingDisclosureException` (T4). |
| 61–62 | `tool.call`, `tool.result` | A Condition D listing with defects described as `torn cover, several handwritten notes and damaged pages` was successfully created as **TX-0007** at **RM20.00**. |

## Submission note

The sequence numbers above refer to lines in the original JSONL trace. Keep `runtime/traces/trace-2026-11-24.jsonl` unchanged: it is a hash-chained session log shared with the Tool 2 evidence. This Markdown file is an index/summary, not a replacement for the original trace.

## Latest runtime test — 29 November 2026

- Trace file: `runtime/traces/trace-2026-11-29.jsonl`
- Group watermark: `ITS66704-G45-KFX4`
- Trace verification: **15 lines — OK**

| Trace sequence | Event | Evidence |
|---:|---|---|
| 11 | `model.response` | AI requested `createListing` with ISBN `9780000000200`, condition `B`, and asking price `RM100.00`. |
| 12 | `tool.call` | `createListing` was executed with the requested arguments. |
| 13 | `tool.result` | Successful result: `Listing TX-0006 created at RM100.00.` (`failed: false`). |

### Persistence verification

The new listing was confirmed in `runtime/listings.json`:

- Listing ID: `TX-0006`
- ISBN: `9780000000200`
- Seller ID: `STU-201`
- Condition: `B`
- Asking price: `10000` sen (RM100.00)
- Defects: empty, as permitted for condition B

This confirms successful AI tool invocation, execution, and persistence.
