# commands.md - AI Command Definitions

## Available Commands

### `/execute-task <Task-ID>`

Execute a specific task from TASKS.md.

**Format:**
```
/execute-task T-001
```

**Execution Steps:**

1. **Load Task**
   - Read task definition from TASKS.md
   - Parse all fields (Goal, Scope, Files, etc.)

2. **Validate Prerequisites**
   - Check task.status == PENDING or BLOCKED (resolved)
   - Check all task.dependencies are COMPLETED
   - If fails → output error and stop

3. **Validate Scope**
   - Run all validation checks from execution.md:
     - File paths exist
     - Entity names in DOMAIN.md
     - No architecture violations
     - No ambiguous requirements
   - If any fail → BLOCK task with reason

4. **Execute Changes**
   - Modify ONLY files in task.files_allowed_to_change
   - Create ONLY files in task.files_allowed_to_create
   - Delete ONLY files in task.files_allowed_to_delete
   - Follow STYLEGUIDE.md for all code

5. **Verify Results**
   - Run all items in task.verification_checklist
   - If any fail → rollback and output failure

6. **Propose Commit**
   - Generate commit message per git-policy.md
   - Include task ID in subject
   - List what changed, what wasn't done
   - Include verification results

7. **Output Code**
   - Show all modified files
   - DO NOT wait for user approval

8. **Update TASKS.md**
   - Run the automation script to update status, checklist, and statistics:
     ```
     python .agent/scripts/update_task_status.py <Task-ID>
     ```
   - (Optional) Check key dependencies if any need manual unblocking (usually autohandled by availability logic).

---

### `/list-tasks [filter]`

List tasks from TASKS.md with optional filtering.

**Examples:**
```
/list-tasks                    (all tasks)
/list-tasks PENDING            (only pending tasks)
/list-tasks available          (pending with no incomplete dependencies)
/list-tasks COMPLETED          (completed tasks)
```

**Output Format:**
```
TASKS:
[T-001] PENDING    Add token type constants
[T-002] PENDING    Add float literal parsing (requires T-001)
[T-003] COMPLETED  Add string literal parsing
[T-010] BLOCKED    Add print execution (reason: entity 'PrintNode' not in DOMAIN.md)
```

---

### `/validate-task <Task-ID>`

Validate task without executing (dry run).

**Example:**
```
/validate-task T-005
```

**Output:**
```
VALIDATION RESULTS FOR T-005:

✓ File paths exist
✓ All entities in DOMAIN.md
✓ No architecture violations
✗ FAILED: Scope contains ambiguous verb "improve"

STATUS: Would be BLOCKED if executed
REASON: Ambiguous scope
```

---

### `/show-task <Task-ID>`

Display full task details.

**Example:**
```
/show-task T-001
```

**Output:**
```
<entire task definition from TASKS.md>
```

---

### `/check-dependencies <Task-ID>`

Show dependency tree for a task.

**Example:**
```
/check-dependencies T-015
```

**Output:**
```
T-015: Add Interpreter.visit(IfNode)
  Requires:
    T-008: Create IfNode class [COMPLETED]
    T-012: Create Interpreter class [PENDING]
      Requires:
        T-010: Create Value class [COMPLETED]
    
  Blocks:
    T-020: Add UI run button functionality
```

---

### `/next-task`

Suggest the next task to work on.

**Algorithm:**
1. Filter to PENDING tasks with all dependencies COMPLETED
2. Sort by task ID (ascending)
3. Return first task

**Example Output:**
```
NEXT TASK: T-002

Goal: Add float literal parsing to LexicalAnalyzer

Reason: T-001 completed, no other dependencies
```

---

### `/block-task <Task-ID> "<reason>"`

Manually mark a task as BLOCKED.

**Example:**
```
/block-task T-010 "DOMAIN.md does not define 'PrintNode'"
```

**Effect:**
- Task status → BLOCKED
- Blocking reason recorded
- Dependent tasks remain PENDING

---

### `/unblock-task <Task-ID>`

Mark BLOCKED task as PENDING (after issue resolved).

**Example:**
```
/unblock-task T-010
```

**Validation:**
- Re-run scope validation
- If still invalid → remain BLOCKED
- If valid → status = PENDING

---

## Command Flow Example

### Happy Path:
```
User: /next-task
AI:   NEXT TASK: T-001 (Add token type constants)

User: /execute-task T-001
AI:   [validates scope]
      [modifies LexicalAnalyzer.java]
      [proposes commit]
      
      COMMIT:
      feat(lexer): add FLOAT_LIT and STRING_LIT constants [T-001]
      
      Show code? (y/n)

User: y
AI:   [outputs modified code]
      
User: approved
AI:   Task T-001 marked COMPLETED
      Tasks T-002, T-003 now AVAILABLE
```

### Blocked Path:
```
User: /execute-task T-010
AI:   STATUS: BLOCKED
      REASON: Task uses entity 'PrintNode' not in DOMAIN.md
      NEEDED: Add 'PrintNode' definition to DOMAIN.md
      
User: [updates DOMAIN.md]
User: /unblock-task T-010
AI:   T-010 validation passed, status = PENDING

User: /execute-task T-010
AI:   [proceeds with task]
```

---

## Error Responses

### Task Not Found:
```
User: /execute-task T-999
AI:   ERROR: Task T-999 not found in TASKS.md
```

### Dependencies Not Met:
```
User: /execute-task T-015
AI:   ERROR: Cannot execute T-015
      Requires: T-012 (status: PENDING)
      Complete T-012 first
```

### Invalid Task ID Format:
```
User: /execute-task 5
AI:   ERROR: Invalid task ID format
      Expected: T-NNN (e.g., T-005)
```

---

## Special Commands

### `/verify-all`

Run validation on all PENDING tasks.

**Output:**
```
VALIDATION RESULTS:

T-001: ✓ Valid
T-002: ✓ Valid
T-010: ✗ BLOCKED (entity not in DOMAIN.md)
T-015: ✗ BLOCKED (ambiguous scope)

2 valid, 2 blocked
```

---

### `/reset-task <Task-ID>`

Reset task from COMPLETED back to PENDING (for re-execution).

**Warning:** Use with caution, may break dependent tasks.

---

## Command Restrictions

**AI may NOT:**
- Execute tasks without explicit command
- Skip validation steps
- Modify TASKS.md status manually (except via task completion)
- Create new commands
- Combine multiple tasks in one command

**Only user can:**
- Select which task to execute
- Resolve BLOCKED tasks
- Modify control documents (RULES.md, DOMAIN.md, etc.)

---

## Build Commands (JavaFX)

### Prerequisites
JavaFX SDK must be installed and lib folder populated:
```powershell
# Copy JavaFX JARs to lib/ (one-time setup)
Copy-Item "C:\javafx-sdk-17.0.18\lib\javafx.base.jar" -Destination "lib\"
Copy-Item "C:\javafx-sdk-17.0.18\lib\javafx.controls.jar" -Destination "lib\"
Copy-Item "C:\javafx-sdk-17.0.18\lib\javafx.graphics.jar" -Destination "lib\"
Copy-Item "C:\javafx-sdk-17.0.18\bin\*.dll" -Destination "lib\"
```

### Compile All
```powershell
# turbo
javac -encoding UTF-8 -d out -cp "src;lib\javafx.base.jar;lib\javafx.controls.jar;lib\javafx.graphics.jar" src/engerek/*.java src/engerek/ast/*.java src/engerek/ast/expressions/*.java src/engerek/ast/statements/*.java src/engerek/interpreter/*.java src/engerek/ui/*.java
```

### Run Application
```powershell
# turbo
java --module-path "C:\javafx-sdk-17.0.18\lib" --add-modules javafx.controls -cp out engerek.ui.MainWindow
```

### Quick Test (Compile + Run)
```powershell
javac -encoding UTF-8 -d out -cp "src;lib\javafx.base.jar;lib\javafx.controls.jar;lib\javafx.graphics.jar" src/engerek/ui/MainWindow.java; java --module-path "C:\javafx-sdk-17.0.18\lib" --add-modules javafx.controls -cp out engerek.ui.MainWindow
```

### IDE Setup Note
IDE'de JavaFX hatalarını çözmek için lib klasörünü proje kütüphanelerine ekleyin:
- **VS Code:** `.vscode/settings.json` içine `java.project.referencedLibraries` ekleyin
- **IntelliJ:** File > Project Structure > Libraries > Add lib/*.jar
