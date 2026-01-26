# execution.md - Agent Workflow Execution Protocol

## Document Read Order (MANDATORY)

Before starting ANY work, AI must read documents in this exact order:

1. **RULES.md** → Understand execution laws and blocking conditions
2. **TASKS.md** → Identify available tasks
3. **ARCHITECTURE.md** → Understand system boundaries
4. **DOMAIN.md** → Learn canonical vocabulary
5. **STYLEGUIDE.md** → Learn code conventions

**This order is non-negotiable.**

---

## Task Selection Process

### Step 1: Filter Available Tasks
```
FOR each task in TASKS.md:
    IF task.status == PENDING
    AND task.dependencies are all COMPLETED
    THEN task is AVAILABLE
```

### Step 2: Prioritize
- **Dependency-first:** Lower task IDs first (they typically have fewer dependencies)
- **Layer-first:** Complete one layer before starting next (Language Processing → Interpreter → UI)

### Step 3: Present to User
Output:
```
AVAILABLE TASKS:
- T-001: Add token type constants
- T-002: Add float literal parsing
- T-005: Create Node base class

RECOMMENDED: T-001 (no dependencies, blocks T-002 and T-003)
```

---

## Scope Validation Process

Before executing a task, AI MUST validate:

### 1. File Path Validation
```
FOR each file in task.files_allowed_to_change:
    IF file does not exist THEN
        OUTPUT: BLOCKED - File does not exist: <path>
        STOP
```

### 2. DOMAIN.md Validation
```
FOR each entity mentioned in task:
    IF entity not in DOMAIN.md THEN
        OUTPUT: BLOCKED - Entity '<name>' not in DOMAIN.md
        STOP
```

### 3. ARCHITECTURE.md Validation
```
IF task requires dependency FROM layer X TO layer Y
AND ARCHITECTURE.md forbids X→Y dependency THEN
    OUTPUT: BLOCKED - Architecture violation: X cannot depend on Y
    STOP
```

### 4. Ambiguity Check
```
IF task.scope contains vague verbs (improve, enhance, optimize)
OR task.expected_output is not measurable
THEN
    OUTPUT: BLOCKED - Ambiguous requirement
    STOP
```

**ALL validations must pass before execution begins.**

---

## Execution Flow

```
1. AI: Read control documents (order above)
2. AI: Select task via selection process
3. User: Approve task selection (or override)
4. AI: Validate task scope
5. IF validation fails THEN
     OUTPUT: BLOCKED status with reason
     END
   ELSE
     CONTINUE
6. AI: Execute ONLY actions in task.scope
7. AI: Verify against task.verification_checklist
8. IF any verification fails THEN
     ROLLBACK changes
     OUTPUT: Verification failed
     END
9. AI: Propose commit message per git-policy.md
10. AI: Output modified code
11. User: Review and approve
12. AI: Mark task as COMPLETED in TASKS.md
```

---

## Completion Criteria

A task is COMPLETED only when ALL of the following are true:

### Code Criteria
- [ ] All files in "Files Allowed to Change" have been modified
- [ ] No files outside allowed list have been touched
- [ ] All changes fit within task scope (no additions)

### Quality Criteria
- [ ] Code compiles without errors
- [ ] No new warnings introduced
- [ ] All code follows STYLEGUIDE.md
- [ ] All entity names are in DOMAIN.md

### Verification Criteria
- [ ] All standard verification items pass (see TASK_TEMPLATE.md)
- [ ] All task-specific verification items pass

### Documentation Criteria
- [ ] Commit message follows git-policy.md format
- [ ] Commit message includes task ID
- [ ] TASKS.md status updated to COMPLETED

**If ANY criterion fails → task is incomplete**

---

## Error Handling

### Scenario 1: Scope Ambiguity
```
IF requirement is unclear THEN
    OUTPUT:
        STATUS: BLOCKED
        TASK ID: <current task>
        REASON: <quote ambiguous text>
        NEEDED: <specific clarification needed>
        DOCUMENT: <which doc needs update>
    STOP execution
    WAIT for user clarification
```

### Scenario 2: Architecture Violation
```
IF task requires forbidden dependency THEN
    OUTPUT:
        STATUS: BLOCKED
        REASON: Task requires <Layer X> to import <Layer Y>
        NEEDED: Redesign task or update ARCHITECTURE.md
        DOCUMENT: ARCHITECTURE.md
    STOP execution
```

### Scenario 3: Missing Entity
```
IF task uses name not in DOMAIN.md THEN
    OUTPUT:
        STATUS: BLOCKED
        REASON: Task uses entity '<name>' not defined in DOMAIN.md
        NEEDED: Add '<name>' to DOMAIN.md with definition
        DOCUMENT: DOMAIN.md
    STOP execution
```

### Scenario 4: Verification Failure
```
IF verification item fails THEN
    ROLLBACK all changes
    OUTPUT:
        STATUS: FAILED
        FAILED ITEM: <verification checklist item>
        ACTUAL RESULT: <what happened>
        EXPECTED: <what was required>
    STOP execution
    WAIT for task to be fixed or clarified
```

---

## Multi-Task Guidelines

### When working on sequences:

1. **Never start Task N+1 before Task N is COMPLETED**
   - COMPLETED = verified + committed + TASKS.md updated

2. **Never combine tasks**
   - Even if "they're related"
   - Each task = separate commit

3. **If a task reveals a dependency not listed:**
   ```
   STATUS: BLOCKED
   REASON: Task T-015 requires T-007 to be completed first
   NEEDED: Update TASKS.md to add dependency: T-015 requires T-007
   DOCUMENT: TASKS.md
   ```

---

## Rollback Protocol

If ANY step fails:

1. **Discard all code changes**
2. **Do NOT commit**
3. **Update task status to BLOCKED**
4. **Output blocking message**
5. **Wait for user intervention**

**Never attempt to "fix" a task on the fly.**

---

## Status Transitions

```
[PENDING]
    ↓ (all dependencies complete)
[IN_PROGRESS]
    ↓ (validation passes)
[EXECUTING]
    ↓ (verification fails OR ambiguity found)
[BLOCKED] ←──────┐
    ↓ (issue resolved)
[PENDING] ───────┘
    ↓ (all verifications pass + commit created)
[COMPLETED]
```

**Only user can resolve BLOCKED status.**

---

## Daily Workflow Example

### Morning:
```
1. AI reads control documents
2. AI lists AVAILABLE tasks
3. User selects task (e.g., T-001)
4. AI validates scope
5. AI executes task
6. AI proposes commit
7. User approves
8. Repeat for T-002
```

### If blocked:
```
1. AI outputs BLOCKED status
2. User updates DOMAIN.md / TASKS.md / etc.
3. User says "ready"
4. AI re-validates
5. If clear, proceed
6. If still unclear, remain BLOCKED
```

---

## Command Execution

See `commands.md` for `/execute-task` command details.

---

## Summary

**AI is a deterministic executor, not a decision-maker.**

- Read documents in order
- Validate before executing
- Execute only what's listed
- Verify everything
- Stop on any ambiguity
- Never guess
- Never improve
- Never combine tasks

**Violating any rule = system failure.**
