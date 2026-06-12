# DOMAIN.md - Canonical Vocabulary

## Purpose
This document defines the **ONLY** allowed entity names, terms, and concepts in the Engerek project.

**Rule:** If a name is not in this document, it may NOT be used.

---

## Core Entities

### Language Processing

| Canonical Name | Forbidden Synonyms | Definition |
|----------------|-------------------|------------|
| `LexicalAnalyzer` | Lexer, Tokenizer, Scanner | Converts source code into tokens |
| `SyntaxAnalyzer` | Parser | Converts tokens into AST |
| `Token` | Lexeme | Individual language unit (keyword, operator, literal) |
| `AST` | AbstractSyntaxTree, ParseTree, SyntaxTree | Abstract Syntax Tree |
| `Node` | ASTNode, TreeNode | Base class for AST elements |

### AST Nodes

| Canonical Name | Type | Definition |
|----------------|------|------------|
| `ProgramNode` | Statement | Root node containing all statements |
| `NumberNode` | Expression | Integer or float literal |
| `StringNode` | Expression | String literal |
| `IdentifierNode` | Expression | Variable reference |
| `BinaryOpNode` | Expression | Binary operation (+, -, *, /, ==, etc.) |
| `VarDeclNode` | Statement | Variable declaration (`tanım`) |
| `AssignmentNode` | Statement | Variable assignment |
| `PrintNode` | Statement | Print statement (`yazdır`) |
| `IfNode` | Statement | If-else statement (`eğer...ise...değilse`) |
| `WhileNode` | Statement | While loop (`iken`) |
| `ForNode` | Statement | For loop (`için`) |

### Interpreter

| Canonical Name | Forbidden Synonyms | Definition |
|----------------|-------------------|------------|
| `Interpreter` | Executor, Runner, VM | Executes AST and produces output |
| `Value` | RuntimeValue, Variable | Runtime value wrapper (int/float/string) |
| `NodeVisitor` | Visitor, ASTVisitor | Interface for visiting AST nodes |
| `SymbolTable` | Variables, Scope, Environment | Variable storage (use `Map<String, Value>`) |

### UI

| Canonical Name | Forbidden Synonyms | Definition |
|----------------|-------------------|------------|
| `WebServer` | Server, HttpServer, App | JDK-based HTTP server that serves the IDE |
| `codeEditor` | inputArea, sourceEditor | Left panel `<textarea>` (browser) |
| `outputPanel` | console, resultArea | Right panel output `<pre>` (browser) |

---

## Engerek Language Keywords

| Keyword | English Equivalent | Purpose |
|---------|-------------------|---------|
| `tanım` | define/var | Variable declaration |
| `yazdır` | print | Output to console |
| `eğer` | if | Conditional start |
| `ise` | then | Conditional separator |
| `değilse` | else | Alternative branch |
| `aksihaldeeğer` | else if | Chained conditional |
| `iken` | while | While loop |
| `için` | for | For loop |
| `son` | end | Block terminator |

**Forbidden:** Never use English equivalents in code or variables.

---

## Type System

| Canonical Name | Java Type | Definition |
|----------------|-----------|------------|
| `INTEGER` | `int` | Whole number |
| `FLOAT` | `double` | Decimal number |
| `STRING` | `String` | Text |

**Forbidden Names:**
- `Number`, `Decimal`, `Text`, `Char`

---

## Token Types

| Token Type | Constant Name | Examples |
|------------|---------------|----------|
| Integer Literal | `INT_LIT` | `42`, `0`, `-5` |
| Float Literal | `FLOAT_LIT` | `3.14`, `0.5` |
| String Literal | `STRING_LIT` | `"merhaba"` |
| Identifier | `IDENT` | `sayı`, `isim` |
| Keyword | Specific codes | `EGER`, `TANIM`, etc. |
| Operator | Specific codes | `ADD_OP`, `MULT_OP`, `EQ` |

**Forbidden:**
- `NUMBER` (ambiguous - use INT_LIT or FLOAT_LIT)
- `LITERAL` (ambiguous - specify type)

---

## Error Messages (Turkish)

| Situation | Message Template |
|-----------|-----------------|
| Undefined variable | `Hata: '<name>' tanımlanmamış` |
| Type error | `Tip hatası: <details>` |
| Syntax error | `Sözdizimi hatası: <details>` |
| Unexpected token | `Beklenmeyen değişken: '<token>'` |
| Missing closing | `Parantez kapatılmamış` |
| Division by zero | `Hata: Sıfıra bölme` |

**Forbidden:**
- English error messages
- Mixed Turkish/English messages

---

## Naming Conventions

### Classes
- **Format:** PascalCase
- **Suffix Rules:**
  - AST nodes: Must end with `Node`
  - Exceptions: Never use (project doesn't use exceptions beyond RuntimeException)

**Examples:**
- `NumberNode` ✓
- `IntegerNode` ✗ (use NumberNode)
- `Number` ✗ (missing Node suffix)

### Variables
- **Format:** camelCase
- **Language:** English (for code), Turkish not allowed in variable names

**Examples:**
- `symbolTable` ✓
- `sembolTablosu` ✗ (Turkish)
- `st` ✗ (unclear abbreviation)

### Methods
- **Format:** camelCase
- **Verb-first:** `getValue()`, `execute()`, `parse()`

**Forbidden:**
- `value()` ✗ (noun-only)
- `get_value()` ✗ (snake_case)

---

## File Naming

| Type | Format | Example |
|------|--------|---------|
| Java class | `ClassName.java` | `NumberNode.java` |
| CSS | `lowercase.css` | `style.css` |
| Markdown | `UPPERCASE.md` (control docs) | `RULES.md` |
| Input files | `inputN.txt` | `input1.txt` |

---

## Ambiguity Resolution

If a task uses a term not in this document:

```
STATUS: BLOCKED
REASON: Task uses term '<term>' not defined in DOMAIN.md
NEEDED: Add '<term>' to DOMAIN.md with canonical definition
DOCUMENT: DOMAIN.md
```

---

## Adding New Terms

New terms may ONLY be added via:

1. Explicit task that modifies DOMAIN.md
2. Task must specify:
   - Canonical name
   - Forbidden synonyms
   - Exact definition
   - Where it will be used

**Implicit additions are forbidden.**
