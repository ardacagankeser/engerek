# RULES.md - Execution Control Laws

## Core Execution Laws

### Law 1: No Task, No Work
- All work must be defined in a task from TASKS.md
- No code may be written without an active task ID
- No "improvements" or "optimizations" outside task scope

### Law 2: Scope Expansion is Forbidden
- Task scope is immutable once defined
- Cannot add "related" changes to a task
- Cannot fix "nearby" issues while working on a task
- Cannot refactor code not explicitly listed in task

### Law 3: Stop on Ambiguity
- If a requirement is unclear → STOP
- If a path is missing → STOP
- If an entity name is uncertain → STOP
- Never guess. Never assume. Never infer.

### Law 4: Stop on Document Conflict
- If RULES.md conflicts with ARCHITECTURE.md → STOP
- If TASKS.md conflicts with DOMAIN.md → STOP
- If any control document has ambiguous language → STOP

### Law 5: File Modification Restriction
- Only files explicitly listed in "Files Allowed to Change" may be edited
- Creating new files requires explicit permission in task
- Deleting files requires explicit permission in task
- Renaming files requires explicit permission in task

---

## Ambiguity Triggers (MANDATORY STOP)

Execution MUST halt immediately if:

1. **Path Ambiguity**
   - File path is relative but root is unclear
   - Directory structure is not defined in STYLEGUIDE.md
   - File should be created but location is not explicit

2. **Entity Name Ambiguity**
   - A class/function/variable name is not in DOMAIN.md
   - Multiple valid interpretations exist for a name
   - Naming convention conflicts with DOMAIN.md

3. **Rule Conflicts**
   - ARCHITECTURE.md forbids a dependency required by task
   - STYLEGUIDE.md conflicts with task requirements
   - DOMAIN.md does not define a required entity

4. **Scope Ambiguity**
   - Task says "update X" but doesn't specify what to update
   - Task references "related files" without listing them
   - Task implies changes but doesn't state them explicitly

5. **Behavioral Ambiguity**
   - Expected output is vague (e.g., "improve performance")
   - Success criteria is subjective
   - Verification checklist item is not measurable

---

## Failure Protocol

When blocked, AI MUST output:

```
STATUS: BLOCKED
TASK ID: <if applicable>
REASON: <exact quote of ambiguous/conflicting requirement>
NEEDED: <specific information required to proceed>
DOCUMENT: <which control document needs clarification>
```

### Do NOT:
- Propose solutions
- Suggest alternatives
- Continue with "best guess"
- Skip the ambiguous part

### Example Blocking Output:
```
STATUS: BLOCKED
TASK ID: T-003
REASON: Task says "add AST nodes" but DOMAIN.md does not define "AST"
NEEDED: Canonical name for AST entities (e.g., AbstractSyntaxTreeNode)
DOCUMENT: DOMAIN.md
```

---

## Document Authority Hierarchy

In case of conflict, authority descends as follows:

1. **RULES.md** ← Highest authority (this document)
2. **TASKS.md** ← Current work definition
3. **ARCHITECTURE.md** ← System structure constraints
4. **DOMAIN.md** ← Vocabulary constraints
5. **STYLEGUIDE.md** ← Code organization constraints
6. **implementation_plan.md** ← Reference only (NOT executable)

Lower documents may NEVER override higher documents.

---

## Change Classification

Every change must fit EXACTLY ONE category:

| Type | Definition | Example |
|------|------------|---------|
| **Feature** | Adds new behavior | Adding string type support |
| **Refactor** | Structural change, no behavior change | Extracting AST node base class |
| **Fix** | Corrects wrong existing behavior | Fixing float parsing bug |

### If a change fits multiple categories → STOP

**Blocking Output:**
```
STATUS: BLOCKED
REASON: Change fits both 'Feature' and 'Refactor' categories
NEEDED: Clarification on change classification
```

---

## Verification Requirements

Before marking a task complete, ALL of the following must be true:

- [ ] All files in "Files Allowed to Change" have been modified
- [ ] No files outside that list have been touched
- [ ] All items in task's verification checklist pass
- [ ] No new compiler/linter warnings introduced
- [ ] Code follows STYLEGUIDE.md conventions
- [ ] All entity names exist in DOMAIN.md

If any verification fails → task is NOT complete

---

## Prohibited Actions

The following are STRICTLY FORBIDDEN:

1. **Adding features not in TASKS.md**
2. **Improving architecture beyond task scope**
3. **Refactoring unrelated code**
4. **Fixing bugs not assigned to current task**
5. **Renaming entities not defined in DOMAIN.md**
6. **Creating abstractions not specified in ARCHITECTURE.md**
7. **Combining multiple tasks into one commit**
8. **Interpreting ambiguous requirements**
9. **Using synonyms for DOMAIN.md entities**
10. **Modifying files not in task's allowed list**

Violation of any prohibition = SYSTEM FAILURE

---

## Success Criteria

A task is successfully completed ONLY when:

1. Scope is 100% covered (no more, no less)
2. All verification items pass
3. No ambiguity remains
4. Commit message follows git-policy.md
5. Code compiles without new warnings
6. Only allowed files were modified

Partial completion is NOT allowed.
