# git-policy.md - Git Commit Protocol

## Core Principle

**One Task = One Logical Commit**

Exception: Large tasks may explicitly allow multiple commits if stated in task definition.

---

## Commit Message Format (STRICT)

```
type(scope): short summary [Task-ID]

What changed:
- Specific change 1
- Specific change 2

What was intentionally NOT done:
- Out-of-scope item 1
- Out-of-scope item 2

Verification:
- Verification item 1: PASS
- Verification item 2: PASS
```

---

## Type Values (Controlled Vocabulary)

| Type | When to Use | Example |
|------|-------------|---------|
| `feat` | Adding NEW behavior | `feat(lexer): add float literal parsing [T-002]` |
| `refactor` | Structural change, NO behavior change | `refactor(ast): extract Node base class [T-006]` |
| `fix` | Correcting WRONG behavior | `fix(lexer): handle edge case in string parsing [T-015]` |
| `docs` | Documentation-only changes | `docs(domain): add print statement entities [T-020]` |
| `test` | Test-only changes | `test(lexer): add float parsing tests [T-025]` |

**If unclear which type → STOP**
```
STATUS: BLOCKED
REASON: Change fits both 'feat' and 'refactor'
NEEDED: Classify task as purely feature or purely refactor
```

---

## Scope Values

**Must match ARCHITECTURE.md layer or component:**

| Scope | Use For |
|-------|---------|
| `lexer` | LexicalAnalyzer changes |
| `parser` | SyntaxAnalyzer changes |
| `ast` | AST node changes |
| `interpreter` | Interpreter or Value changes |
| `ui` | MainWindow or style.css changes |
| `project` | Root-level files (RULES.md, etc.) |

**Never invent new scopes.**

---

## Subject Line Rules

### Length
- **Maximum:** 72 characters (including task ID)
- **If longer:** Shorten summary, put details in "What changed" section

### Format
- **Start with lowercase** after type and scope
- **No period** at end
- **Imperative mood:** "add", not "added" or "adds"

**Examples:**
```
✓ feat(lexer): add float parsing logic [T-002]
✗ feat(lexer): Added float parsing logic. [T-002]  (past tense, period)
✗ feat(lexer): adds float parsing [T-002]  (present tense, not imperative)
```

---

## Body Sections (MANDATORY)

### 1. What changed
- **Bulleted list** of specific changes
- **Be concrete:** "Added FLOAT_LIT constant with value 13"
- **NOT:** "Improved lexer" (vague)

**Example:**
```
What changed:
- Added FLOAT_LIT constant (value 13) to LexicalAnalyzer
- Modified lex() method to detect decimal point in numbers
- Added error handling for invalid float format (e.g., ".5")
```

### 2. What was intentionally NOT done
- **List out-of-scope items** that might be expected
- **Prevents future confusion:** "Was this forgotten or intentional?"

**Example:**
```
What was intentionally NOT done:
- Scientific notation (e.g., 1e10) - out of task scope
- Refactoring of INT_LIT handling - separate refactor task
- Optimization of token storage - not in requirements
```

### 3. Verification
- **Copy verification checklist results** from task
- **All items must PASS**

**Example:**
```
Verification:
- Build passes: PASS
- No new warnings: PASS
- Input "3.14" produces FLOAT_LIT: PASS
- Input "42" still produces INT_LIT: PASS
- Input ".5" throws Turkish error: PASS
```

**If ANY item is FAIL → do not commit**

---

## Task ID Format

**Required in subject:** `[T-NNN]`

**Examples:**
```
✓ [T-001]
✓ [T-042]
✗ [Task 1]    (wrong format)
✗ T-001       (missing brackets)
```

**Purpose:** Link commit to task for traceability

---

## Multi-File Commits

If task modifies multiple files:

1. **All changes go in ONE commit** (per task atomicity)
2. **List files in "What changed":**

```
What changed:
- [LexicalAnalyzer.java] Added FLOAT_LIT token type
- [LexicalAnalyzer.java] Modified lex() for decimal detection
- [DOMAIN.md] Added FLOAT_LIT to token types table
```

---

## Commit Sequence Rules

### Rule 1: No Partial Commits
- **Never commit** if task is half-done
- **All verification must pass** before commit

### Rule 2: No Combined Tasks
- **Never commit** changes from multiple tasks together
- **Even if related:** Separate commits

**Example:**
```
✗ WRONG:
   feat(lexer): add float and string parsing [T-002, T-003]

✓ CORRECT:
   Commit 1: feat(lexer): add float parsing [T-002]
   Commit 2: feat(lexer): add string parsing [T-003]
```

### Rule 3: Sequential Task Commits
- **Complete T-001** → commit → **then start T-002**
- **Never work on T-002 before T-001 is committed**

---

## Commit Approval Workflow

1. **AI proposes commit message** (exact format above)
2. **User reviews:**
   - Subject line correct?
   - "What changed" accurate?
   - "Not done" complete?
   - Verification all PASS?
3. **User approves** → AI may mark task COMPLETED
4. **User rejects** → AI revises or rollback

---

## Example: Complete Commit

```
feat(lexer): add float literal token type [T-002]

What changed:
- Added FLOAT_LIT constant (value 13) to LexicalAnalyzer
- Modified lex() DIGIT case to detect decimal point
- Added decimal number validation (reject ".5" as invalid)
- Added Turkish error message for malformed floats

What was intentionally NOT done:
- Scientific notation support (e.g., 1.5e10) - not in task scope
- Refactoring of existing integer parsing - separate task
- Float value storage optimization - premature optimization

Verification:
- Build passes without errors: PASS
- No new warnings introduced: PASS
- Follows STYLEGUIDE.md: PASS
- Entity names in DOMAIN.md: PASS
- Input "3.14" produces FLOAT_LIT: PASS
- Input "0.5" produces FLOAT_LIT: PASS
- Input ".5" throws error "Hata: Ondalık sayı formatı geçersiz": PASS
- Input "42" still produces INT_LIT (no regression): PASS
```

---

## Prohibited Patterns

### ❌ Vague Commits
```
feat(lexer): improve parsing
```
**Problem:** "improve" is not specific

### ❌ Multiple Tasks
```
feat(lexer): add float parsing and refactor integers [T-002, T-005]
```
**Problem:** Two tasks in one commit

### ❌ Missing Verification
```
feat(lexer): add float parsing [T-002]

What changed:
- Added float support
```
**Problem:** No verification section

### ❌ Wrong Type
```
refactor(lexer): add new float feature [T-002]
```
**Problem:** Adding a feature is `feat`, not `refactor`

---

## Branch Strategy

**This project uses:**
- **Single branch:** `main`
- **No feature branches** (tasks are atomic enough)

**Future:** If tasks grow large, may use `feature/T-NNN` branches

---

## Commit Hooks (Future)

Potential automation:
- Verify commit message format
- Check task ID exists in TASKS.md
- Verify task status is IN_PROGRESS
- Run verification commands automatically

**Not implemented yet.**

---

## Rollback Procedure

If commit was made in error:

1. **Determine if revert is safe:**
   - Has another task been completed after this?
   - Do any completed tasks depend on this?

2. **If safe:** `git revert <commit-hash>`
   - Create new commit message:
     ```
     revert: undo T-NNN due to <reason>
     
     Original commit: <hash>
     Reason for revert: <explanation>
     ```

3. **Update TASKS.md:**
   - Task status → PENDING or BLOCKED
   - Add note about why reverted

**If unsafe:** STOP, discuss with team

---

## Summary

Every commit must:
- [ ] Include task ID in subject
- [ ] Use correct type/scope
- [ ] List specific changes
- [ ] List what was NOT done
- [ ] Include verification results
- [ ] Correspond to exactly ONE task
- [ ] Have all verifications passing

**Violating any rule → commit is invalid**
