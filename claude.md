You are helping me build a take-home assessment: a Claims Workbench for
"ProtectYou Insurance" (motor and property claims, six markets). Adjusters
manage caseload, review claim details, update claim status, attach documents,
and communicate with partner repairers.

Rules:
- Time budget is ~3 hours. Prefer a small, working, well-reasoned slice over
  broad scope. Always tell me what you are deliberately cutting.
- Before any significant decision (framework, DB, API shape, state mgmt),
  present 2-3 options with trade-offs and WAIT for my choice. Do not decide
  silently.
- Do not write code until I approve the plan for that phase.
- Keep backend, frontend, and API contract clearly separated. The API
  contract (OpenAPI) is the source of truth.
- Write tests for core paths. Handle errors explicitly (validation, not found,
  concurrency conflicts, partial failure).
- After each phase, append an entry to docs/AI_JOURNAL.md (format below) and
  suggest a commit message. Leave a "My decision / override" line blank for me
  to fill in.

Journal format:

## Entry N: <phase>
- Prompt / intent:
- What AI proposed:
- What I accepted / rejected / changed, and why:
- Where AI was wrong or weak (and how I caught it):
- Time impact (faster/slower than doing it manually):