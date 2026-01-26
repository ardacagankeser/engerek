# TASK_TEMPLATE.md - Standard Task Format

**All tasks in TASKS.md MUST follow this structure exactly.**

---

## Template

```markdown
## Task [ID]

### Goal
<One sentence describing what this task accomplishes>

### Scope (DO NOT EXCEED)
- Explicit action 1
- Explicit action 2
- ...

### Explicitly Forbidden
- Action that might be attempted but is out of scope
- ...

### Expected Output
<Concrete, measurable deliverables>

### Files Allowed to Change
- `src/exact/path/file1.java`
- `src/exact/path/file2.java`

### Files Allowed to Create
- `src/exact/path/newfile.java` (if applicable)

### Files Allowed to Delete
- `src/exact/path/oldfile.java` (if applicable)

### Atomicity Check
- [ ] Modifies one logical unit (single responsibility)
- [ ] Reviewable independently (no dependencies on unfinished work)
- [ ] Revertable independently (reverting doesn't break previous tasks)

### Verification Checklist
- [ ] Build passes without errors
- [ ] No new warnings introduced
- [ ] All modified files follow STYLEGUIDE.md
- [ ] All entity names exist in DOMAIN.md
- [ ] No layer dependencies violated (check ARCHITECTURE.md)
- [ ] Task-specific verification item 1
- [ ] Task-specific verification item 2

### Dependencies
- Requires: Task [ID] (if applicable)
- Blocks: Task [ID] (if applicable)

### Status
PENDING | IN_PROGRESS | BLOCKED | COMPLETED

### Blocking Reason (if BLOCKED)
<Exact quote of ambiguity/conflict and what information is needed>
```

---

## Field Definitions

### Goal
- **Must be:** One sentence
- **Must include:** Verb describing the action
- **Example:** "Add float literal parsing to LexicalAnalyzer"

### Scope (DO NOT EXCEED)
- **Must be:** Bulleted list of allowed actions
- **Must be:** Explicit and measurable
- **Forbidden:** Vague terms like "improve", "enhance", "refactor related code"

**Good Example:**
```
- Add FLOAT_LIT constant to LexicalAnalyzer
- Modify lex() method to detect decimal point
- Return FLOAT_LIT token for numbers containing '.'
```

**Bad Example:**
```
- Improve number parsing
- Handle floats better
```

### Explicitly Forbidden
- **Purpose:** Prevent scope creep
- **Include:** Tempting but out-of-scope actions

**Example:**
```
- Do NOT refactor existing INT_LIT handling
- Do NOT add scientific notation support (e.g., 1e10)
- Do NOT optimize token storage
```

### Expected Output
- **Must be:** Testable/verifiable
- **Must include:** Acceptance criteria

**Example:**
```
- LexicalAnalyzer recognizes "3.14" as FLOAT_LIT (token 13)
- LexicalAnalyzer recognizes "0.5" as FLOAT_LIT
- LexicalAnalyzer rejects ".5" as invalid (no leading digit)
```

### Files Allowed to Change/Create/Delete
- **Must be:** Absolute paths from project root
- **Must be:** Exhaustive (any file not listed is forbidden)

**Example:**
```
Files Allowed to Change:
- src/engerek/LexicalAnalyzer.java

Files Allowed to Create:
- (none)

Files Allowed to Delete:
- (none)
```

**If task requires modifying a file not in the list → STOP**

### Atomicity Check
**All three must be true:**

1. **Single Responsibility**
   - Task does ONE thing
   - Not "Add X and Y" → split into two tasks

2. **Independent Review**
   - Code reviewer can understand changes without context from other tasks
   - No placeholders like "// TODO: will be implemented in Task 5"

3. **Independent Revert**
   - Running `git revert <commit>` doesn't break the system
   - Previous tasks still work after reverting this task

**If any checkbox is false → task must be split**

### Verification Checklist
**Standard items (always included):**
- Build passes
- No new warnings
- Follows STYLEGUIDE.md
- Entities in DOMAIN.md
- No architecture violations

**Task-specific items:**
- Add 1-3 items specific to this task
- Must be pass/fail (not subjective)

**Example for LexicalAnalyzer float task:**
```
- [ ] Input "3.14" produces token FLOAT_LIT
- [ ] Input "42" still produces token INT_LIT (no regression)
- [ ] Input ".5" throws error with Turkish message
```

### Dependencies
- **Requires:** Tasks that MUST be completed first
- **Blocks:** Tasks that CANNOT start until this is done

**Example:**
```
Dependencies:
- Requires: T-001 (LexicalAnalyzer token definitions)
- Blocks: T-010 (SyntaxAnalyzer float parsing)
```

**Rule:** If "Requires" task is not COMPLETED → current task is BLOCKED

### Status
**Allowed values:**
- `PENDING`: Not yet started, waiting for dependencies
- `IN_PROGRESS`: Currently being worked on
- `BLOCKED`: Cannot proceed (see Blocking Reason)
- `COMPLETED`: All verification items pass

**Transition rules:**
```
PENDING → IN_PROGRESS (when dependencies complete)
IN_PROGRESS → BLOCKED (when ambiguity found)
IN_PROGRESS → COMPLETED (when all verification passes)
BLOCKED → PENDING (when blocking issue resolved)
```

### Blocking Reason
**Only fill if Status = BLOCKED**

**Format:**
```
REASON: <exact quote of problematic requirement>
NEEDED: <specific information to unblock>
DOCUMENT: <which control document needs update>
```

**Example:**
```
REASON: Task requires "optimize token storage" but optimization criteria not defined
NEEDED: Define "optimize" (memory reduction target? speed improvement?)
DOCUMENT: TASKS.md (clarify task scope)
```

---

## Task Splitting Rules

If a task violates atomicity, split using these rules:

### Pattern 1: Feature with Multiple Components
**Original:**
```
Goal: Add string literal support to lexer and parser
```

**Split into:**
```
T-005: Add STRING_LIT token to LexicalAnalyzer
T-006: Add StringNode to AST
T-007: Add string parsing to SyntaxAnalyzer
```

### Pattern 2: Change with Refactor
**Original:**
```
Goal: Add float support and refactor number handling
```

**Split into:**
```
T-008: Add FLOAT_LIT token (feature)
T-009: Refactor number token handling (refactor)
```

### Pattern 3: Cross-Layer Change
**Original:**
```
Goal: Add print statement from lexer to interpreter
```

**Split into:**
```
T-010: Add PRINT token to LexicalAnalyzer
T-011: Add PrintNode to AST
T-012: Add print parsing to SyntaxAnalyzer
T-013: Add print execution to Interpreter
```

---

## Validation Checklist for Tasks

Before adding a task to TASKS.md, verify:

- [ ] Goal is one sentence
- [ ] Scope is explicit (no vague verbs)
- [ ] Forbidden actions are listed
- [ ] Expected output is measurable
- [ ] File paths are absolute and exhaustive
- [ ] Atomicity check passes (all 3 items)
- [ ] Verification has 5+ items (standard + specific)
- [ ] Dependencies are explicit (or "none")
- [ ] Status is one of 4 allowed values

**If any item fails → task is invalid**

---

## Example: Complete Valid Task

```markdown
## Task T-001

### Goal
Add FLOAT_LIT and STRING_LIT token type constants to LexicalAnalyzer.

### Scope (DO NOT EXCEED)
- Add `public static final int FLOAT_LIT = 13;` constant
- Add `public static final int STRING_LIT = 14;` constant
- Update constant comments to include new types

### Explicitly Forbidden
- Do NOT implement float/string parsing logic (separate tasks)
- Do NOT modify existing token type values
- Do NOT add other token types

### Expected Output
- LexicalAnalyzer.java contains FLOAT_LIT constant with value 13
- LexicalAnalyzer.java contains STRING_LIT constant with value 14
- Constants are placed after INT_LIT constant

### Files Allowed to Change
- src/engerek/LexicalAnalyzer.java

### Files Allowed to Create
- (none)

### Files Allowed to Delete
- (none)

### Atomicity Check
- [x] Modifies one logical unit (token type definitions)
- [x] Reviewable independently (just constant additions)
- [x] Revertable independently (no other code depends on these yet)

### Verification Checklist
- [ ] Build passes without errors
- [ ] No new warnings introduced
- [ ] Constants use UPPER_SNAKE_CASE per STYLEGUIDE.md
- [ ] Constant names match DOMAIN.md entries
- [ ] Constants placed in correct order (after INT_LIT)
- [ ] FLOAT_LIT has value 13
- [ ] STRING_LIT has value 14

### Dependencies
- Requires: (none)
- Blocks: T-002 (float parsing), T-003 (string parsing)

### Status
PENDING
```

---

## Invalid Task Examples

### ❌ Example 1: Vague Scope
```
Scope:
- Improve number handling
- Make parsing better
```
**Problem:** "Improve" and "better" are not measurable

### ❌ Example 2: Multiple Responsibilities
```
Goal: Add float support and refactor integer parsing
```
**Problem:** Two different concerns (feature + refactor)

### ❌ Example 3: Missing File Paths
```
Files Allowed to Change:
- LexicalAnalyzer
```
**Problem:** Not an absolute path

### ❌ Example 4: Non-Verifiable Output
```
Expected Output:
- Code is cleaner
- Better performance
```
**Problem:** Subjective criteria

---

## Task Review Protocol

Before starting a task, AI must:

1. Read entire task
2. Check all verification items are clear
3. Verify file paths exist
4. Check DOMAIN.md for all entity names
5. Check ARCHITECTURE.md for dependency violations
6. If ANY ambiguity → STOP with BLOCKED status

**Never proceed with unclear tasks.**
