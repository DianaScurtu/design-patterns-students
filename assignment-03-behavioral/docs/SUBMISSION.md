# Submit your CampusHub assignment

**Deadline:** Sunday, 17 January 2027, 23:59, the same for A1, A2 and A3. Commits after it are not graded.

A reviewer reads your pull request the way a senior colleague would on the job: first the description,
then the diff against the starter, then the tests. Make all three easy to read.

1. Start from the provided project in a **public** GitHub repository on your account. Keep the initial
   starter commit intact.
2. Make your changes on a separate branch. Submit the repository and a pull request from that branch
   (or a branch comparison URL). Keep a **clear git history**: small commits with messages that say what
   changed and why, no force-pushes or squashed rewrites of pushed history, no `target/` or IDE files.
   The history is part of the evidence that the work is yours; see
   [what a clear history means](../../README.md#what-a-clear-git-history-means-here).
3. Keep your work reviewable: include tests and a short architecture note (one page is plenty) with the
   new roles, one end-to-end call path, and one trade-off. Answer the reflection questions from `ASSIGNMENT.md`.
4. Run `./mvnw test` and `./mvnw test -Passignment`. Include the results and any known gaps in the PR.
   Do not include generated `target/` files, machine-specific IDE settings, credentials, or ZIP files.
   Do not delete `AGENTS.md`, `CLAUDE.md`, `.github/` or `.cursor/`.
5. Be ready to demonstrate a success and a rejection and explain your design choices in your own words.

## Pull request template

Copy this into the PR description and fill it in.

```markdown
## A3 · <your name>

### Test results
- `./mvnw test`: <passed / failed, counts>
- `./mvnw test -Passignment`: <passed / failed, counts>
- Known gaps: <none, or what and why>

### Architecture note
<roles per pattern, one end-to-end call path, one trade-off — one page>

### Reflection answers
<one short paragraph per task>

### AI use
- Tools: <none / name and version>
- Used for: <e.g. explaining a Maven error, reviewing my Decorator>
- Example prompt: <paste one>
```

## The defence

**Monday, 18 January 2027, 13:00–19:00, on Microsoft Teams.** About ten minutes, sharing your screen
from your own machine. Join with the app already running and your PR open. Expect to:

- run one success and one rejection through the UI or HTTP;
- trace a request through the pattern roles in your code, naming each class's role;
- explain one alternative you rejected and what it would have cost;
- make a small change live, for example a new type, add-on, policy or rule, and say which files it touched.

Work may be reviewed for originality and understanding. Follow the
[AI policy](../../README.md#ai-assistants-what-is-allowed).
