# STYLEGUIDE.md - Code Organization Rules

## Folder Structure (Immutable)

```
Engerek/
├── .agent/
│   └── workflow/
│       ├── execution.md
│       ├── commands.md
│       └── git-policy.md
├── src/
│   └── engerek/
│       ├── Engerek.java
│       ├── LexicalAnalyzer.java
│       ├── SyntaxAnalyzer.java
│       ├── ast/
│       │   ├── Node.java
│       │   ├── ProgramNode.java
│       │   ├── expressions/
│       │   │   ├── NumberNode.java
│       │   │   ├── StringNode.java
│       │   │   ├── IdentifierNode.java
│       │   │   └── BinaryOpNode.java
│       │   └── statements/
│       │       ├── VarDeclNode.java
│       │       ├── AssignmentNode.java
│       │       ├── PrintNode.java
│       │       ├── IfNode.java
│       │       ├── WhileNode.java
│       │       └── ForNode.java
│       ├── interpreter/
│       │   ├── Interpreter.java
│       │   ├── Value.java
│       │   └── NodeVisitor.java
│       └── ui/
│           ├── WebServer.java
│           ├── index.html
│           └── logo.png
├── .gitignore
├── RULES.md
├── ARCHITECTURE.md
├── DOMAIN.md
├── STYLEGUIDE.md
├── TASK_TEMPLATE.md
└── TASKS.md
```

**Change Rule:** This structure may NOT be modified without explicit task authorization.

---

## Brand Identity

### Logo

**File Location:** `src/engerek/ui/logo.png`

**Description:** Red snake forming a stylized "e" shape - represents the Engerek (viper) language identity.

**Usage Requirements:**
- **Window Icon:** Must be set as application icon in MainWindow
- **Toolbar:** Display logo (32x32) at left side of toolbar
- **About Dialog:** Display full-size logo (128x128) if dialog is implemented

**Color Specification:**
- **Primary Red:** `#D32F2F` (logo color, use for accent elements)
- **Background:** Transparent PNG, works on both light and dark backgrounds

**Prohibited:**
- Do NOT alter the logo colors or proportions
- Do NOT use the logo smaller than 16x16 pixels

---

## File Naming Conventions

### Java Files
- **Format:** `PascalCase.java`
- **Must match:** Class name exactly
- **Example:** `NumberNode.java` contains `public class NumberNode`

### CSS Files
- **Format:** `lowercase.css`
- **Example:** `style.css`

### Markdown Files
- **Control Documents:** `UPPERCASE.md`
- **Examples:** `RULES.md`, `TASKS.md`, `DOMAIN.md`

### Test Input Files
- **Format:** `inputN.txt` where N is a number
- **Examples:** `input1.txt`, `input2.txt`

---

## Java Code Organization

### Class Structure Order

```java
package <package>;

// Imports (grouped and sorted)
import java.util.*;
import javafx.application.*;

public class ClassName {
    // 1. Constants (public static final)
    public static final int CONSTANT = 10;
    
    // 2. Instance variables (private)
    private Type field;
    
    // 3. Constructors
    public ClassName() { }
    
    // 4. Public methods
    public void publicMethod() { }
    
    // 5. Private methods
    private void privateMethod() { }
    
    // 6. Getters/Setters (last)
    public Type getField() { return field; }
}
```

**Violation:** Mixing sections or wrong order → Refactor task required

---

## Indentation and Spacing

### Indentation
- **Style:** 4 spaces (NO tabs)
- **Continuation:** 4 spaces for wrapped lines

### Braces
- **Style:** K&R (same line opening brace)

```java
// ✓ CORRECT
if (condition) {
    statement;
}

// ✗ WRONG
if (condition)
{
    statement;
}
```

### Spacing
- **Binary operators:** Space on both sides (`a + b`)
- **Commas:** Space after (`foo(a, b)`)
- **Method names:** No space before `(` → `method()`

---

## Naming Rules

### Classes
| Type | Format | Example |
|------|--------|---------|
| AST Nodes | `<Name>Node` | `NumberNode` |
| UI Classes | `<Name>Window` | `MainWindow` |
| Other | `PascalCase` | `LexicalAnalyzer` |

### Variables
| Scope | Format | Example |
|-------|--------|---------|
| Local | `camelCase` | `currentToken` |
| Instance | `camelCase` | `symbolTable` |
| Constants | `UPPER_SNAKE_CASE` | `MAX_SIZE` |

### Methods
- **Format:** `verbNoun()` pattern
- **Examples:** `getValue()`, `parseExpression()`, `executeStatement()`

**Forbidden:**
- `get_value()` (snake_case)
- `value()` (missing verb)

---

## Import Organization

### Order
1. Java standard library (`java.*`, `javax.*`)
2. Third-party libraries (`javafx.*`)
3. Project packages (`engerek.*`)

### Grouping
- **Separate groups** with blank line
- **Sort** alphabetically within group
- **No wildcards** except for `java.util.*` and `javafx.*` if >5 classes

```java
// ✓ CORRECT
import java.io.IOException;
import java.util.*;

import javafx.application.Application;
import javafx.scene.Scene;

import engerek.ast.Node;

// ✗ WRONG (mixed order)
import engerek.ast.Node;
import java.util.*;
import javafx.scene.Scene;
```

---

## Comments

### File Header
- **Not required** for this project

### Class Documentation
- **Format:** Javadoc for public classes only

```java
/**
 * Represents a binary operation in the AST.
 * Examples: addition, comparison, etc.
 */
public class BinaryOpNode extends Node {
```

### Method Documentation
- **Required for:** Public methods in Interpreter
- **Not required for:** Simple getters/setters, AST node constructors

### Inline Comments
- **Use sparingly**
- **Turkish allowed** for complex logic
- **Avoid obvious comments**

```java
// ✓ GOOD
// Türkçe karakterleri destekleme
if (isLetter(ch) || isTurkishLetter(ch)) {

// ✗ BAD (obvious)
i++; // increment i
```

---

## Error Handling

### Exceptions
- **Use:** `RuntimeException` with Turkish messages
- **Format:** `throw new RuntimeException("Hata: " + details);`

**Forbidden:**
- Custom exception classes
- English error messages
- Silent failures

```java
// ✓ CORRECT
if (!variables.containsKey(name)) {
    throw new RuntimeException("Hata: '" + name + "' tanımlanmamış");
}

// ✗ WRONG (English)
throw new RuntimeException("Error: undefined variable");

// ✗ WRONG (silent)
if (!variables.containsKey(name)) {
    return null;
}
```

---

## Change Classification Matrix

| Change Type | Definition | Allowed File Scope | Example |
|-------------|------------|-------------------|---------|
| **Feature** | Adds new behavior | Multiple files allowed | Adding float support |
| **Refactor** | Structure change, no behavior change | Single class only | Extracting helper method |
| **Fix** | Corrects wrong behavior | Minimal files (1-2) | Fixing token parsing bug |

### Classification Rules

1. **If change spans >3 files** → Must be Feature
2. **If change modifies existing tests** → Must be Feature or Fix
3. **If change is purely structural** → Must be Refactor
4. **If unclear** → STOP and request classification

---

## Code Complexity Limits

| Metric | Limit | Enforcement |
|--------|-------|-------------|
| Method length | 50 lines | Soft (recommend split) |
| Class length | 300 lines | Hard (must split) |
| Cyclomatic complexity | 10 | Soft (simplify if possible) |
| Nesting depth | 4 levels | Hard (refactor required) |

**Hard limits** trigger blocking:
```
STATUS: BLOCKED
REASON: Class exceeds 300 lines
NEEDED: Split into multiple classes or update STYLEGUIDE.md limit
```

---

## Web UI Specific Rules

The UI is browser-based, served by `engerek.ui.WebServer` (JDK
`com.sun.net.httpserver`). No JavaFX, no external frontend framework.

### Frontend
- **File:** `src/engerek/ui/index.html` — single self-contained file
  (HTML + inline CSS + vanilla JS). No build step, no npm.
- **Theme:** Dark, VS Code inspired; brand red `#D32F2F` for accents.
- **CSS selectors:** Standard web selectors (`#editor`, `#output`, `button#run`).

### Server endpoints
- `GET /` → serves `index.html`
- `POST /calistir` → runs source, returns JSON `{"ok":bool,"cikti":string}`

### Resource loading
- Web assets (`index.html`, `logo.png`) are loaded from the classpath via
  `getResourceAsStream`; `setup.ps1` copies them into `out/engerek/ui/`.

---

## Git Workflow Rules

See detailed rules in `.agent/workflow/git-policy.md`

### Commit Frequency
- **One task = one commit**
- **Exception:** Large features may have multiple commits if task explicitly allows

### Commit Message Format
```
type(scope): short summary [Task-ID]

What changed:
- Bullet points

What was intentionally NOT done:
- Bullet points

Verification:
- Build passes
- Tests pass
```

### Types
- `feat`: New feature
- `refactor`: Code restructuring
- `fix`: Bug fix
- `docs`: Documentation only

---

## Testing Conventions

### Test File Location
- **Future:** `src/test/engerek/`
- **Currently:** No tests required (MVP phase)

### Test Naming
- **Format:** `test<MethodName>_<Scenario>()`
- **Example:** `testParse_IntegerLiteral()`

---

## Forbidden Patterns

### Anti-Patterns (Forbidden)

1. **God Class**
   - Class doing > 3 responsibilities
   - Example: `Engerek.java` containing both UI and interpreter logic

2. **Magic Numbers**
   - Literal numbers without const names
   ```java
   // ✗ WRONG
   if (token == 10) { ... }
   
   // ✓ CORRECT
   if (token == INT_LIT) { ... }
   ```

3. **Null Returns**
   - Returning null instead of empty collections or exceptions
   ```java
   // ✗ WRONG
   public List<Node> getStatements() {
       if (statements == null) return null;
   }
   
   // ✓ CORRECT
   return Collections.emptyList();
   ```

4. **Mutable Public Fields**
   ```java
   // ✗ WRONG
   public List<Node> statements;
   
   // ✓ CORRECT
   private List<Node> statements;
   public List<Node> getStatements() { ... }
   ```

---

## Enforcement

Violations of this guide:
- **Soft rules:** Warning in code review
- **Hard rules:** Blocking, task cannot proceed

Check RULES.md for blocking protocol.
