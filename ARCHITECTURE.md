# ARCHITECTURE.md - System Structure Definition

## System Overview

Engerek is a **3-layer interpreted language system** with a browser-based UI
served by the JDK's built-in HTTP server (zero external dependencies).

```
┌─────────────────────────────────────┐
│     UI Layer (Browser + HTTP)       │
│      engerek.ui.WebServer           │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│      Interpreter Layer              │
│   engerek.interpreter.Interpreter   │
└──────────────┬──────────────────────┘
               │
               ▼
┌─────────────────────────────────────┐
│    Language Processing Layer        │
│  LexicalAnalyzer → SyntaxAnalyzer   │
│         + AST Nodes                 │
└─────────────────────────────────────┘
```

---

## Layer Definitions

### Layer 1: Language Processing

**Package:** `engerek` and `engerek.ast`

**Responsibilities:**
- Tokenize source code (LexicalAnalyzer)
- Parse tokens into AST (SyntaxAnalyzer)
- Define AST node structures

**May Depend On:**
- Java standard library
- Nothing else

**Must NOT Depend On:**
- Interpreter layer
- UI layer

**Files:**
- `src/engerek/LexicalAnalyzer.java`
- `src/engerek/SyntaxAnalyzer.java`
- `src/engerek/ast/Node.java`
- `src/engerek/ast/ProgramNode.java`
- `src/engerek/ast/expressions/*.java`
- `src/engerek/ast/statements/*.java`
- `src/engerek/ast/NodeVisitor.java`

---

### Layer 2: Interpreter

**Package:** `engerek.interpreter`

**Responsibilities:**
- Execute AST nodes
- Manage variable storage (symbol table)
- Handle type conversions
- Generate output text

**May Depend On:**
- Language Processing Layer (AST nodes)
- Java standard library

**Must NOT Depend On:**
- UI layer

**Files:**
- `src/engerek/interpreter/Interpreter.java`
- `src/engerek/interpreter/Value.java`

---

### Layer 3: User Interface

**Package:** `engerek.ui`

**Responsibilities:**
- Serve the IDE page (HTML/CSS/JS) over HTTP
- Expose a `POST /calistir` endpoint that runs source code
- Expose a `GET /health` endpoint for deployment health checks
- Return output / Turkish error messages as JSON

**May Depend On:**
- Interpreter layer
- Language Processing layer
- JDK built-in HTTP server (`com.sun.net.httpserver`)

**Must NOT Depend On:**
- Internal interpreter implementation details

**Files:**
- `src/engerek/ui/WebServer.java`
- `src/engerek/ui/index.html`
- `Dockerfile`
- `render.yaml`

---

## Entry Point

**File:** `src/engerek/Engerek.java`

**Responsibility:**
- Start the WebServer (UI layer)
- Read host/port/browser settings from CLI args and environment variables
- Open the IDE in the default browser when enabled

**May Depend On:**
- UI layer
- JDK standard library (`java.awt.Desktop` for browser launch)

---

## Dependency Direction Rules

### Rule 1: Unidirectional Layer Dependencies
```
UI → Interpreter → Language Processing
```
- UI may call Interpreter
- Interpreter may call Language Processing
- Language Processing may NOT call Interpreter
- Interpreter may NOT call UI

**Violation Example:**
```java
// FORBIDDEN: Language Processing depending on Interpreter
public class SyntaxAnalyzer {
    private Interpreter interpreter; // ❌ VIOLATION
}
```

### Rule 2: AST Nodes Are Pure Data
- AST nodes must NOT contain execution logic
- AST nodes must NOT import interpreter classes
- AST nodes must only hold structural information

**Allowed:**
```java
public class NumberNode extends Node {
    private final Object value; // ✓ OK
}
```

**Forbidden:**
```java
public class NumberNode extends Node {
    private Interpreter interpreter; // ❌ VIOLATION
    public void execute() { ... }    // ❌ VIOLATION
}
```

### Rule 3: Visitor Pattern for Execution
- Interpreter uses Visitor pattern on AST
- AST nodes accept NodeVisitor
- Execution logic lives in Interpreter, NOT in nodes

---

## Package Structure (Immutable)

```
src/
└── engerek/
    ├── Engerek.java              (Entry point)
    ├── LexicalAnalyzer.java      (Layer 1)
    ├── SyntaxAnalyzer.java       (Layer 1)
    ├── ast/                      (Layer 1)
    │   ├── Node.java
    │   ├── ProgramNode.java
    │   ├── NodeVisitor.java
    │   ├── expressions/
    │   │   ├── NumberNode.java
    │   │   ├── StringNode.java
    │   │   ├── IdentifierNode.java
    │   │   └── BinaryOpNode.java
    │   └── statements/
    │       ├── VarDeclNode.java
    │       ├── AssignmentNode.java
    │       ├── PrintNode.java
    │       ├── IfNode.java
    │       ├── WhileNode.java
    │       └── ForNode.java
    ├── interpreter/              (Layer 2)
    │   ├── Interpreter.java
    │   ├── Value.java
    └── ui/                       (Layer 3)
        ├── WebServer.java
        ├── index.html
        └── logo.png
```

**This structure is IMMUTABLE.**
Tasks may NOT:
- Add new packages outside this structure
- Move files between packages
- Merge packages

---

## Architecture Violation Detection

If a task requires:

1. **Layer dependency violation** → STOP
   ```
   STATUS: BLOCKED
   REASON: Task requires LexicalAnalyzer to import Interpreter
   NEEDED: Redesign task to respect layer boundaries
   ```

2. **Package structure modification** → STOP
   ```
   STATUS: BLOCKED
   REASON: Task creates new package 'engerek.utils'
   NEEDED: Use existing packages or update ARCHITECTURE.md
   ```

3. **AST node with execution logic** → STOP
   ```
   STATUS: BLOCKED
   REASON: Task adds execute() method to IfNode
   NEEDED: Move logic to Interpreter.visit(IfNode)
   ```

---

## Data Flow

### Compilation Pipeline
```
Source Code (String)
    ↓
LexicalAnalyzer.lex()
    ↓
Token Stream
    ↓
SyntaxAnalyzer.parse()
    ↓
AST (ProgramNode)
    ↓
Interpreter.execute(ProgramNode)
    ↓
Output (String)
```

Each stage is **isolated** and **testable**.

---

## Testing Boundaries

Tests must respect layer boundaries:

- **LexicalAnalyzer tests**: Input = String, Output = Tokens
- **SyntaxAnalyzer tests**: Input = Tokens, Output = AST
- **Interpreter tests**: Input = AST, Output = String
- **UI tests**: Input = User actions, Output = Visual state

**No cross-layer integration tests** during task execution.
