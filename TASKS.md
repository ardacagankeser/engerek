# TASKS.md - Atomic Task Breakdown

**Last Updated:** 2026-07-25
**Total Tasks:** 30
**Completed:** 26
**In Progress:** 0
**Blocked:** 0
**Pending:** 4

---

## Faz 0 — Temeli Sağlamlaştırma (2026-06-12)

Tam kapsamlı dile giden yolda zemini düzelten temel iyileştirmeler. Tümü
`scripts/test.ps1` altındaki JUnit testleriyle doğrulanmıştır.

### Yapılanlar
- **Çok-deyimli bloklar:** `eğer`/`iken`/`için` blokları artık tek deyimle
  sınırlı değil. Parser'a `parseBlock()` eklendi; gövdeler `son`/`değilse`/
  `yoksa`/EOF'a kadar deyim okur. (AST düğümleri zaten `List<Node>`
  tutuyordu — değişiklik yalnızca `SyntaxAnalyzer`'da.)
- **String'den çalıştırma:** `LexicalAnalyzer`/`SyntaxAnalyzer` artık dosya
  yanında doğrudan kaynak metinden okuyabiliyor (`fromSource`, `Reader`
  constructor). UI'nin editör metnini çalıştırabilmesinin önünü açar.
- **Hata düzeltmesi:** `Interpreter.visit(ProgramNode)` boş bir stub'tı ve
  programdaki deyimleri hiç çalıştırmıyordu (UI bağlı olmadığından fark
  edilmemiş). Artık tüm deyimleri çalıştırıyor.
- **Yorum satırları:** `//` ile satır sonuna kadar yorum desteği (lexer).
- **Tekli eksi:** `-5`, `a * -2` gibi negatif ifadeler (`(0 - x)` olarak).
- **Modülo:** `%` operatörü (lexer token, `Operator.MOD`, `Value.modulo`).
- **`değişken` ↔ `tanım` eş anlamlısı:** README'nin kullandığı `değişken`
  artık `tanım` ile aynı; dokümanlar↔dil tutarsızlığı giderildi.
- **EOF güvenliği:** `getChar` EOF'ta `nextChar='\0'` set ederek olası sonsuz
  boşluk-atlama döngüsünü engeller.
- **Debug temizliği:** Lexer'ın her token için stdout'a bastığı
  "Next token is..." çıktısı kaldırıldı (program çıktısını kirletiyordu).
- **Test altyapısı:** `test/engerek/InterpreterTest.java` (JUnit 5) +
  `scripts/test.ps1` (JUnit standalone jar'ı gerekirse indirir, derler, çalıştırır).
- **Dokümanlar:** README örnekleri gerçek sözdizimine göre düzeltildi
  (koşullarda parantez, doğru `iken`/`için` formu, `yap` kaldırıldı).
  `examples/faz0_ozellikleri.eng` showcase eklendi; bozuk `src/input3.txt` düzeltildi.

### UI — JavaFX'ten tarayıcı tabanlı IDE'ye geçildi (T-026 / T-027 / T-028 — COMPLETED)

UI önce JavaFX ile yazıldı; ancak JavaFX ağır bağımlılık getiriyordu (ayrı SDK,
native DLL, module-path) ve projenin "sıfır bağımlılık" felsefesiyle çelişiyordu.
Bu yüzden UI katmanı **JDK'nın yerleşik `com.sun.net.httpserver`'ı + tarayıcı
tabanlı bir IDE'ye** (HTML/CSS/JS) taşındı. Yorumlayıcı/lexer/parser hiç
değişmedi — yalnızca UI katmanı değişti.

- **`engerek.ui.WebServer`:** Hafif HTTP sunucusu. `GET /` → IDE sayfası;
  `POST /calistir` → editör metni → `SyntaxAnalyzer.fromSource` →
  `Interpreter.execute` → JSON çıktı (hatalar Türkçe mesajla, `{"ok":false,...}`).
- **`src/engerek/ui/index.html`:** Tek dosyalık IDE — koyu tema (VS Code esinli),
  marka kırmızısı `#D32F2F`, monospace editör, Çalıştır butonu, Ctrl+Enter.
- **`Engerek.java`:** Sunucuyu başlatır ve `java.awt.Desktop` ile tarayıcıyı açar.
- **Eski JavaFX dosyaları kaldırıldı:** `MainWindow.java`, `style.css`,
  `scripts/javafx_path.txt`. `setup.ps1`/`run.ps1` artık JavaFX gerektirmiyor.
- **Keyword değişikliği:** `aksihaldeeğer` → **`yoksa`** (daha okunabilir
  else-if). Sabit `LexicalAnalyzer.YOKSA`. README/örnekler/testler güncellendi.

> **Doğrulama:** JUnit testleri (`scripts/test.ps1`) — HTTP endpoint testleri
> test eder (ephemeral port + UTF-8 Türkçe kaynak). Sunucu ayrıca curl ile
> manuel doğrulandı (`POST /calistir` gerçek çıktı döndürür). Bu stack JavaFX'in
> aksine geliştirme ortamında da render edilip test edilebiliyor.

### Render Free Deploy Hazırlığı (2026-07-25 — COMPLETED)

Engerek'in canlı demosu için Java yorumlayıcı çekirdeği korunarak Render Free
Web Service yolu hazırlandı. GitHub Pages kullanılmadı; çünkü Pages server-side
Java process çalıştırmaz ve JS runtime kopyası gerektirirdi.

- **Host/port ayarı:** `Engerek.java` artık CLI port argümanı, Render'ın `PORT`
  env değişkeni ve `ENGEREK_HOST` değerini destekler. Render'da
  `ENGEREK_HOST=0.0.0.0`, lokalde varsayılan `127.0.0.1`.
- **Browser kontrolü:** `ENGEREK_OPEN_BROWSER=false` ile hosted ortamda
  `Desktop.browse()` kapatılır; lokal varsayılan davranış korunur.
- **Health endpoint:** `GET /health` → `OK`.
- **Public endpoint limiti:** `POST /calistir` 64 KB üzeri kaynak metni Türkçe
  hata mesajıyla reddeder.
- **Docker deploy:** `Dockerfile`, `.dockerignore` ve `render.yaml` eklendi.
- **README:** Render deploy rehberi, cold start notu, demo URL alanı ve GitHub
  About/Topics önerileri eklendi.

### Sıradaki: Faz 1
Boolean tipi (`doğru`/`yanlış`), mantıksal operatörler (`ve`/`veya`/`değil`),
satır numaralı hata mesajları.

---

## Task T-001

### Goal
Add FLOAT_LIT and STRING_LIT token type constants to LexicalAnalyzer.

### Scope (DO NOT EXCEED)
- Add `public static final int FLOAT_LIT = 13;` constant
- Add `public static final int STRING_LIT = 14;` constant  
- Add comments describing these token types

### Explicitly Forbidden
- Do NOT implement float/string parsing logic
- Do NOT modify existing token type constant values
- Do NOT add other token types

### Expected Output
- LexicalAnalyzer.java contains `FLOAT_LIT = 13` constant
- LexicalAnalyzer.java contains `STRING_LIT = 14` constant
- Constants placed after `INT_LIT` constant

### Files Allowed to Change
- src/engerek/LexicalAnalyzer.java

### Files Allowed to Create
- (none)

### Files Allowed to Delete
- (none)

### Atomicity Check
- [x] Modifies one logical unit (token type constants)
- [x] Reviewable independently (just constant definitions)
- [x] Revertable independently (no parsing logic depends on these yet)

### Verification Checklist
- [x] Build passes without errors
- [x] No new warnings introduced
- [x] Constants use UPPER_SNAKE_CASE per STYLEGUIDE.md
- [x] Constant names match DOMAIN.md entries (FLOAT_LIT, STRING_LIT)
- [x] FLOAT_LIT has value 13
- [x] STRING_LIT has value 14
- [x] Constants have descriptive comments

### Dependencies
- Requires: (none)
- Blocks: T-002, T-003

### Status
COMPLETED

---

## Task T-002

### Goal
Add float literal parsing logic to LexicalAnalyzer.lex() method.

### Scope (DO NOT EXCEED)
- Modify DIGIT case in lex() to detect decimal point
- Add decimal number validation (requires digit after '.')
- Return FLOAT_LIT token for numbers containing decimal point
- Add Turkish error message for invalid float format (e.g., ".5")

### Explicitly Forbidden
- Do NOT add scientific notation support (e.g., 1e10)
- Do NOT refactor existing INT_LIT handling
- Do NOT modify other token types

### Expected Output
- Input "3.14" produces token FLOAT_LIT (13)
- Input "0.5" produces token FLOAT_LIT (13)
- Input ".5" throws `RuntimeException` with message "Hata: Ondalık sayı formatı geçersiz"
- Input "42" still produces INT_LIT (no regression)

### Files Allowed to Change
- src/engerek/LexicalAnalyzer.java

### Files Allowed to Create
- (none)

### Files Allowed to Delete
- (none)

### Atomicity Check
- [x] Modifies one logical unit (float parsing)
- [x] Reviewable independently (standalone feature)
- [x] Revertable independently (no other features depend on float)

### Verification Checklist
- [x] Build passes without errors
- [x] No new warnings introduced
- [x] Follows STYLEGUIDE.md indentation (4 spaces)
- [x] Error message in Turkish
- [x] Input "3.14" → FLOAT_LIT
- [x] Input "0.5" → FLOAT_LIT
- [x] Input ".5" → throws error
- [x] Input "42" → INT_LIT (no regression)

### Dependencies
- Requires: T-001
- Blocks: T-008

### Status
COMPLETED

---

## Task T-003

### Goal
Add string literal parsing logic to LexicalAnalyzer.lex() method.

### Scope (DO NOT EXCEED)
- Add '"' character case to lex() method
- Parse characters until closing '"'
- Support basic escape sequences (\\", \\n, \\t, \\\\)
- Return STRING_LIT token
- Add Turkish error message for unclosed strings

### Explicitly Forbidden
- Do NOT add multi-line string support
- Do NOT add string interpolation
- Do NOT refactor existing cases

### Expected Output
- Input `"merhaba"` produces token STRING_LIT (14)
- Input `"test\\"quotes\\""` handles escapes correctly
- Input `"unclosed` throws `RuntimeException` with message "Hata: Sonlandırılmamış metin sabiti"

### Files Allowed to Change
- src/engerek/LexicalAnalyzer.java

### Files Allowed to Create
- (none)

### Files Allowed to Delete
- (none)

### Atomicity Check
- [x] Modifies one logical unit (string parsing)
- [x] Reviewable independently (standalone feature)
- [x] Revertable independently (no dependencies)

### Verification Checklist
- [x] Build passes without errors
- [x] No new warnings introduced
- [x] Follows STYLEGUIDE.md
- [x] Error message in Turkish
- [x] Input `"merhaba"` → STRING_LIT
- [x] Input `"test\\"quote\\""` → STRING_LIT with escapes
- [x] Input `"unclosed` → throws error
- [x] Existing token types still work (no regression)

### Dependencies
- Requires: T-001
- Blocks: T-009

### Status
COMPLETED

---

## Task T-004

### Goal
Create Node base class for AST.

### Scope (DO NOT EXCEED)
- Create `src/engerek/ast/Node.java`
- Define as abstract class
- Add abstract method `<T> T accept(NodeVisitor<T> visitor)`
- Add package `engerek.ast`

### Explicitly Forbidden
- Do NOT add concrete node implementations
- Do NOT add execution logic
- Do NOT add NodeVisitor interface (separate task)

### Expected Output
- File `src/engerek/ast/Node.java` exists
- Class is `public abstract`
- Contains abstract `accept(NodeVisitor)` method signature

### Files Allowed to Change
- (none)

### Files Allowed to Create
- src/engerek/ast/Node.java

### Files Allowed to Delete
- (none)

### Atomicity Check
- [x] Modifies one logical unit (base class)
- [x] Reviewable independently (simple interface)
- [x] Revertable independently (no implementations yet)

### Verification Checklist
- [x] Build passes without errors
- [x] Class is public and abstract
- [x] Package is `engerek.ast`
- [x] accept() method is abstract
- [x] Follows STYLEGUIDE.md class structure
- [x] Class name matches DOMAIN.md

### Dependencies
- Requires: (none)
- Blocks: T-005, T-007, T-011

### Status
COMPLETED

---

## Task T-005

### Goal
Create ProgramNode class to represent root of AST.

### Scope (DO NOT EXCEED)
- Create `src/engerek/ast/ProgramNode.java`
- Class extends Node
- Add `List<Node> statements` field
- Add constructor taking `List<Node>`
- Add `getStatements()` getter
- Implement `accept()` method

### Explicitly Forbidden
- Do NOT add execution logic
- Do NOT add other node types
- Do NOT modify Node.java

### Expected Output
- File `src/engerek/ast/ProgramNode.java` exists
- Class extends `Node`
- Has `statements` field and getter
- Implements `accept(NodeVisitor)` method

### Files Allowed to Change
- (none)

### Files Allowed to Create
- src/engerek/ast/ProgramNode.java

### Files Allowed to Delete
- (none)

### Atomicity Check
- [x] Modifies one logical unit (root node type)
- [x] Reviewable independently (simple data holder)
- [x] Revertable independently

### Verification Checklist
- [x] Build passes without errors
- [x] Class extends Node
- [x] Package is `engerek.ast`
- [x] Field is private, getter is public
- [x] Constructor initializes statements list
- [x] Follows STYLEGUIDE.md
- [x] Class name matches DOMAIN.md

### Dependencies
- Requires: T-004
- Blocks: T-015

### Status
COMPLETED

---

## Task T-006

### Goal
Create expressions package and NumberNode class.

### Scope (DO NOT EXCEED)
- Create directory `src/engerek/ast/expressions/`
- Create `NumberNode.java` in expressions package
- Add `Object value` field (stores Integer or Double)
- Add `boolean isFloat` field
- Add two constructors: `NumberNode(int)` and `NumberNode(double)`
- Add getters for `value` and `isFloat`
- Implement `accept()` method

### Explicitly Forbidden
- Do NOT add arithmetic logic
- Do NOT add type conversion logic
- Do NOT create other expression node types

### Expected Output
- Directory `src/engerek/ast/expressions/` exists
- File `NumberNode.java` exists in that directory
- Class has two constructors (int and double)
- `isFloat` correctly set based on constructor used

### Files Allowed to Change
- (none)

### Files Allowed to Create
- src/engerek/ast/expressions/NumberNode.java

### Files Allowed to Delete
- (none)

### Atomicity Check
- [x] Modifies one logical unit (number literal node)
- [x] Reviewable independently
- [x] Revertable independently

### Verification Checklist
- [x] Build passes without errors
- [x] Class extends Node
- [x] Package is `engerek.ast.expressions`
- [x] Two constructors exist (int and double)
- [x] Fields are private, getters public
- [x] `isFloat` is true for double constructor, false for int
- [x] Follows STYLEGUIDE.md
- [x] Class name matches DOMAIN.md

### Dependencies
- Requires: T-004
- Blocks: T-015

### Status
COMPLETED

---

## Task T-007

### Goal
Create StringNode class for string literals.

### Scope (DO NOT EXCEED)
- Create `src/engerek/ast/expressions/StringNode.java`
- Add `String value` field
- Add constructor taking String value
- Add `getValue()` getter
- Implement `accept()` method

### Explicitly Forbidden
- Do NOT add string manipulation logic
- Do NOT create other node types

### Expected Output
- File `StringNode.java` exists in `expressions` package
- Class has String field and getter
- Constructor initializes value

### Files Allowed to Change
- (none)

### Files Allowed to Create
- src/engerek/ast/expressions/StringNode.java

### Files Allowed to Delete
- (none)

### Atomicity Check
- [x] Modifies one logical unit (string literal node)
- [x] Reviewable independently
- [x] Revertable independently

### Verification Checklist
- [x] Build passes without errors
- [x] Class extends Node
- [x] Package is `engerek.ast.expressions`
- [x] Field is private, getter is public
- [x] Constructor initializes value
- [x] Follows STYLEGUIDE.md
- [x] Class name matches DOMAIN.md

### Dependencies
- Requires: T-004
- Blocks: T-015

### Status
COMPLETED

---

## Task T-008

### Goal
Create IdentifierNode class for variable references.

### Scope (DO NOT EXCEED)
- Create `src/engerek/ast/expressions/IdentifierNode.java`
- Add `String name` field
- Add constructor taking String name
- Add `getName()` getter
- Implement `accept()` method

### Explicitly Forbidden
- Do NOT add variable lookup logic
- Do NOT store variable values

### Expected Output
- File `IdentifierNode.java` exists in `expressions` package
- Class holds variable name as String
- Constructor initializes name

### Files Allowed to Change
- (none)

### Files Allowed to Create
- src/engerek/ast/expressions/IdentifierNode.java

### Files Allowed to Delete
- (none)

### Atomicity Check
- [x] Modifies one logical unit (identifier node)
- [x] Reviewable independently
- [x] Revertable independently

### Verification Checklist
- [x] Build passes without errors
- [x] Class extends Node
- [x] Package is `engerek.ast.expressions`
- [x] Field is private, getter is public
- [x] Constructor initializes name
- [x] Follows STYLEGUIDE.md
- [x] Class name matches DOMAIN.md

### Dependencies
- Requires: T-004
- Blocks: T-015

### Status
COMPLETED

---

## Task T-009

### Goal
Create BinaryOpNode class for binary operations.

### Scope (DO NOT EXCEED)
- Create `src/engerek/ast/expressions/BinaryOpNode.java`
- Define enum `Operator` with values: ADD, SUB, MULT, DIV, EQ, NEQ, LT, GT, LTE, GTE
- Add fields: `Node left`, `Operator operator`, `Node right`
- Add constructor taking (Node, Operator, Node)
- Add getters for all fields
- Implement `accept()` method

### Explicitly Forbidden
- Do NOT add operator execution logic
- Do NOT add type checking

### Expected Output
- File `BinaryOpNode.java` exists
- Enum `Operator` defined with 10 values
- Class holds left operand, operator, right operand

### Files Allowed to Change
- (none)

### Files Allowed to Create
- src/engerek/ast/expressions/BinaryOpNode.java

### Files Allowed to Delete
- (none)

### Atomicity Check
- [x] Modifies one logical unit (binary operation node)
- [x] Reviewable independently
- [x] Revertable independently

### Verification Checklist
- [x] Build passes without errors
- [x] Class extends Node
- [x] Enum has all 10 operators
- [x] Fields are private, getters public
- [x] Constructor initializes all fields
- [x] Follows STYLEGUIDE.md
- [x] Names match DOMAIN.md

### Dependencies
- Requires: T-004
- Blocks: T-015

### Status
COMPLETED

---

## Task T-010

### Goal
Create statements package and VarDeclNode class.

### Scope (DO NOT EXCEED)
- Create directory `src/engerek/ast/statements/`
- Create `VarDeclNode.java` for variable declarations
- Add fields: `String name`, `Node value`
- Add constructor and getters
- Implement `accept()` method

### Explicitly Forbidden
- Do NOT add variable storage logic
- Do NOT create other statement types

### Expected Output
- Directory `src/engerek/ast/statements/` exists
- `VarDeclNode.java` represents `tanım x = value`
- Class holds variable name and initializer expression

### Files Allowed to Change
- (none)

### Files Allowed to Create
- src/engerek/ast/statements/VarDeclNode.java

### Files Allowed to Delete
- (none)

### Atomicity Check
- [x] Modifies one logical unit (variable declaration)
- [x] Reviewable independently
- [x] Revertable independently

### Verification Checklist
- [x] Build passes without errors
- [x] Class extends Node
- [x] Package is `engerek.ast.statements`
- [x] Fields are private, getters public
- [x] Constructor initializes both fields
- [x] Follows STYLEGUIDE.md
- [x] Class name matches DOMAIN.md

### Dependencies
- Requires: T-004
- Blocks: T-015

### Status
COMPLETED

---

## Task T-011

### Goal
Create AssignmentNode class for variable assignment.

### Scope (DO NOT EXCEED)
- Create `src/engerek/ast/statements/AssignmentNode.java`
- Add fields: `String name`, `Node value`
- Add constructor and getters
- Implement `accept()` method

### Explicitly Forbidden
- Do NOT add execution logic
- Do NOT validate variable existence

### Expected Output
- File `AssignmentNode.java` exists
- Represents `x = value` statements
- Holds variable name and new value expression

### Files Allowed to Change
- (none)

### Files Allowed to Create
- src/engerek/ast/statements/AssignmentNode.java

### Files Allowed to Delete
- (none)

### Atomicity Check
- [x] Modifies one logical unit (assignment statement)
- [x] Reviewable independently
- [x] Revertable independently

### Verification Checklist
- [x] Build passes without errors
- [x] Class extends Node
- [x] Package is `engerek.ast.statements`
- [x] Fields are private, getters public
- [x] Constructor initializes both fields
- [x] Follows STYLEGUIDE.md
- [x] Class name matches DOMAIN.md

### Dependencies
- Requires: T-004
- Blocks: T-015

### Status
COMPLETED

---

## Task T-012

### Goal
Create PrintNode class for print statements.

### Scope (DO NOT EXCEED)
- Create `src/engerek/ast/statements/PrintNode.java`
- Add field: `Node expression`
- Add constructor and getter
- Implement `accept()` method

### Explicitly Forbidden
- Do NOT add output logic
- Do NOT add formatting logic

### Expected Output
- File `PrintNode.java` exists
- Represents `yazdır(expression)` statements
- Holds expression to print

### Files Allowed to Change
- (none)

### Files Allowed to Create
- src/engerek/ast/statements/PrintNode.java

### Files Allowed to Delete
- (none)

### Atomicity Check
- [x] Modifies one logical unit (print statement)
- [x] Reviewable independently
- [x] Revertable independently

### Verification Checklist
- [x] Build passes without errors
- [x] Class extends Node
- [x] Package is `engerek.ast.statements`
- [x] Field is private, getter public
- [x] Constructor initializes expression
- [x] Follows STYLEGUIDE.md
- [x] Class name matches DOMAIN.md

### Dependencies
- Requires: T-004
- Blocks: T-015

### Status
COMPLETED

---

## Task T-013

### Goal
Create IfNode class for conditional statements.

### Scope (DO NOT EXCEED)
- Create `src/engerek/ast/statements/IfNode.java`
- Add fields: `Node condition`, `List<Node> thenBody`, `List<Node> elseBody`
- Add constructor and getters
- Implement `accept()` method
- `elseBody` can be null (no else branch)

### Explicitly Forbidden
- Do NOT add condition evaluation logic
- Do NOT add control flow logic

### Expected Output
- File `IfNode.java` exists
- Represents `eğer...ise...değilse` structure
- Holds condition and both branches

### Files Allowed to Change
- (none)

### Files Allowed to Create
- src/engerek/ast/statements/IfNode.java

### Files Allowed to Delete
- (none)

### Atomicity Check
- [x] Modifies one logical unit (if statement)
- [x] Reviewable independently
- [x] Revertable independently

### Verification Checklist
- [x] Build passes without errors
- [x] Class extends Node
- [x] Package is `engerek.ast.statements`
- [x] All fields private, getters public
- [x] Constructor allows null elseBody
- [x] Follows STYLEGUIDE.md
- [x] Class name matches DOMAIN.md

### Dependencies
- Requires: T-004
- Blocks: T-015

### Status
COMPLETED

---

## Task T-014

### Goal
Create WhileNode and ForNode classes for loops.

### Scope (DO NOT EXCEED)
- Create `src/engerek/ast/statements/WhileNode.java`
  - Fields: `Node condition`, `List<Node> body`
- Create `src/engerek/ast/statements/ForNode.java`
  - Fields: `Node init`, `Node condition`, `Node update`, `List<Node> body`
- Add constructors, getters, accept() for both

### Explicitly Forbidden
- Do NOT add loop execution logic
- Do NOT add iteration logic

### Expected Output
- `WhileNode.java` represents `iken` loops
- `ForNode.java` represents `için` loops
- Both classes hold condition and body

### Files Allowed to Change
- (none)

### Files Allowed to Create
- src/engerek/ast/statements/WhileNode.java
- src/engerek/ast/statements/ForNode.java

### Files Allowed to Delete
- (none)

### Atomicity Check
- [x] Modifies one logical unit (loop statements)
- [x] Reviewable independently
- [x] Revertable independently

### Verification Checklist
- [x] Build passes without errors
- [x] Both classes extend Node
- [x] Package is `engerek.ast.statements`
- [x] All fields private, getters public
- [x] WhileNode has condition and body
- [x] ForNode has init, condition, update, body
- [x] Follows STYLEGUIDE.md
- [x] Class names match DOMAIN.md

### Dependencies
- Requires: T-004
- Blocks: T-015

### Status
COMPLETED

---

## Task T-015

### Goal
Refactor SyntaxAnalyzer to build and return AST instead of printing.

### Scope (DO NOT EXCEED)
- Change `parse()` to return `ProgramNode` instead of void
- Change all statement methods to return Node types
- Change expression methods to return Node types
- Build and return AST nodes instead of System.out.println
- Remove all System.out.println statements from parser

### Explicitly Forbidden
- Do NOT add execution logic
- Do NOT modify LexicalAnalyzer
- Do NOT add new parsing features

### Expected Output
- `SyntaxAnalyzer.parse()` returns ProgramNode
- `ifStatement()` returns IfNode
- `expression()` returns Node (NumberNode, BinaryOpNode, etc.)
- No System.out.println in SyntaxAnalyzer

### Files Allowed to Change
- src/engerek/SyntaxAnalyzer.java

### Files Allowed to Create
- (none)

### Files Allowed to Delete
- (none)

### Atomicity Check
- [x] Modifies one logical unit (parser refactor)
- [x] Reviewable independently (pure structural change)
- [x] Revertable independently

### Verification Checklist
- [x] Build passes without errors
- [x] parse() returns ProgramNode
- [x] All statement methods return Node types
- [x] All expression methods return Node types
- [x] No System.out.println statements remain
- [x] Existing parsing logic unchanged (structure only)
- [x] Follows STYLEGUIDE.md
- [x] No layer violations (check ARCHITECTURE.md)

### Dependencies
- Requires: T-005, T-006, T-007, T-008, T-009, T-010, T-011, T-012, T-013, T-014
- Blocks: T-020

### Status
COMPLETED

---

## Task T-016

### Goal
Create NodeVisitor interface for visitor pattern.

### Scope (DO NOT EXCEED)
- Create `src/engerek/ast/NodeVisitor.java`
- Define as generic interface `NodeVisitor<T>`
- Add visit methods for all node types (9 total)
- Place in `engerek.ast` package (Layer 1)

### Explicitly Forbidden
- Do NOT add implementation
- Do NOT add execution logic

### Expected Output
- File `NodeVisitor.java` in `engerek.ast` package
- Interface has visit methods for: NumberNode, StringNode, IdentifierNode, BinaryOpNode, VarDeclNode, AssignmentNode, PrintNode, IfNode, WhileNode, ForNode, ProgramNode

### Files Allowed to Change
- (none)

### Files Allowed to Create
- src/engerek/ast/NodeVisitor.java

### Files Allowed to Delete
- (none)

### Atomicity Check
- [x] Modifies one logical unit (visitor interface)
- [x] Reviewable independently
- [x] Revertable independently

### Verification Checklist
- [x] Build passes without errors
- [x] Interface is public
- [x] Package is `engerek.ast`
- [x] Has 11 visit methods (one per node type)
- [x] All methods return type T
- [x] Follows STYLEGUIDE.md
- [x] Interface name matches DOMAIN.md

### Dependencies
- Requires: T-005, T-006, T-007, T-008, T-009, T-010, T-011, T-012, T-013, T-014
- Blocks: T-018

### Status
COMPLETED

---

## Task T-017

### Goal
Create Value class for runtime type system.

### Scope (DO NOT EXCEED)
- Create `src/engerek/interpreter/Value.java`
- Define enum `Type` with values: INTEGER, FLOAT, STRING
- Add fields: `Type type`, `Object value`
- Add three constructors: `Value(int)`, `Value(double)`, `Value(String)`
- Add conversion methods: `asInt()`, `asFloat()`, `asString()`
- Add arithmetic methods: `add()`, `subtract()`, `multiply()`, `divide()`
- Add comparison method: `compare()`
- Throw Turkish error messages for type mismatches

### Explicitly Forbidden
- Do NOT add variable storage
- Do NOT add execution logic

### Expected Output
- File `Value.java` exists
- Supports three types: INTEGER, FLOAT, STRING
- Type conversions work (int to float, etc.)
- Arithmetic follows type promotion rules
- String concatenation via add()
- Turkish error messages

### Files Allowed to Change
- (none)

### Files Allowed to Create
- src/engerek/interpreter/Value.java

### Files Allowed to Delete
- (none)

### Atomicity Check
- [x] Modifies one logical unit (runtime value wrapper)
- [x] Reviewable independently
- [x] Revertable independently

### Verification Checklist
- [x] Build passes without errors
- [x] Package is `engerek.interpreter`
- [x] Three constructors exist
- [x] Type enum has 3 values
- [x] asInt() converts float to int
- [x] asFloat() converts int to float
- [x] add() concatenates strings
- [x] add() promotes int+float to float
- [x] Error messages in Turkish
- [x] Follows STYLEGUIDE.md
- [x] Class name matches DOMAIN.md

### Dependencies
- Requires: (none)
- Blocks: T-018

### Status
COMPLETED

---

## Task T-018

### Goal
Create Interpreter class skeleton with NodeVisitor implementation.

### Scope (DO NOT EXCEED)
- Create `src/engerek/interpreter/Interpreter.java`
- Implement `NodeVisitor<Value>` interface
- Add `Map<String, Value> variables` field (symbol table)
- Add `StringBuilder output` field
- Add stub implementation for all visit methods (return null for now)
- Add `execute(ProgramNode)` method returning String

### Explicitly Forbidden
- Do NOT implement full execution logic (separate tasks)
- Do NOT add UI integration

### Expected Output
- File `Interpreter.java` exists
- Implements all NodeVisitor methods
- Has symbol table and output fields
- Compiles without errors (stubs only)

### Files Allowed to Change
- (none)

### Files Allowed to Create
- src/engerek/interpreter/Interpreter.java

### Files Allowed to Delete
- (none)

### Atomicity Check
- [x] Modifies one logical unit (interpreter skeleton)
- [x] Reviewable independently
- [x] Revertable independently

### Verification Checklist
- [x] Build passes without errors
- [x] Class implements NodeVisitor<Value>
- [x] Package is `engerek.interpreter`
- [x] Has variables Map field
- [x] Has output StringBuilder field
- [x] All visit methods present (may return null)
- [x] execute() method signature correct
- [x] Follows STYLEGUIDE.md
- [x] Class name matches DOMAIN.md

### Dependencies
- Requires: T-016, T-017
- Blocks: T-019, T-020, T-021, T-022, T-023

### Status
COMPLETED

---

## Task T-019

### Goal
Implement Interpreter visit methods for expressions.

### Scope (DO NOT EXCEED)
- Implement `visit(NumberNode)` - return Value with number
- Implement `visit(StringNode)` - return Value with string
- Implement `visit(IdentifierNode)` - lookup in symbol table, throw error if undefined
- Implement `visit(BinaryOpNode)` - evaluate left and right, apply operator
- Add Turkish error message for undefined variables

### Explicitly Forbidden
- Do NOT implement statement visitors
- Do NOT add new methods

### Expected Output
- Expression evaluation works
- `visit(NumberNode)` returns Value(int) or Value(double)
- `visit(IdentifierNode)` throws "Hata: 'x' tanımlanmamış" if not found
- `visit(BinaryOpNode)` handles +, -, *, /, ==, <, etc.

### Files Allowed to Change
- src/engerek/interpreter/Interpreter.java

### Files Allowed to Create
- (none)

### Files Allowed to Delete
- (none)

### Atomicity Check
- [x] Modifies one logical unit (expression evaluation)
- [x] Reviewable independently
- [x] Revertable independently

### Verification Checklist
- [x] Build passes without errors
- [x] visit(NumberNode) returns correct Value type
- [x] visit(StringNode) returns Value(String)
- [x] visit(IdentifierNode) looks up variables correctly
- [x] visit(IdentifierNode) throws Turkish error for undefined
- [x] visit(BinaryOpNode) handles all 10 operators
- [x] Type promotion works (int + float = float)
- [x] Follows STYLEGUIDE.md

### Dependencies
- Requires: T-018
- Blocks: (none)

### Status
COMPLETED

---

## Task T-020

### Goal
Implement Interpreter visit methods for variable statements.

### Scope (DO NOT EXCEED)
- Implement `visit(VarDeclNode)` - evaluate expression, store in symbol table
- Implement `visit(AssignmentNode)` - evaluate expression, update symbol table
- Throw Turkish error if assigning to undeclared variable

### Explicitly Forbidden
- Do NOT implement other statement types
- Do NOT add variable scoping

### Expected Output
- Variable declaration stores value
- Assignment updates existing variables
- Assigning to non-existent variable throws "Hata: 'x' tanımlanmamış"

### Files Allowed to Change
- src/engerek/interpreter/Interpreter.java

### Files Allowed to Create
- (none)

### Files Allowed to Delete
- (none)

### Atomicity Check
- [x] Modifies one logical unit (variable operations)
- [x] Reviewable independently
- [x] Revertable independently

### Verification Checklist
- [x] Build passes without errors
- [x] visit(VarDeclNode) stores variable in symbol table
- [x] visit(AssignmentNode) updates variable value
- [x] Assignment to undefined throws Turkish error
- [x] Variables can be retrieved via visit(IdentifierNode)
- [x] Follows STYLEGUIDE.md

### Dependencies
- Requires: T-018
- Blocks: (none)

### Status
COMPLETED

---

## Task T-021

### Goal
Implement Interpreter visit method for print statements.

### Scope (DO NOT EXCEED)
- Implement `visit(PrintNode)` - evaluate expression, append to output StringBuilder
- Add newline after each print
- Convert Value to string automatically

### Explicitly Forbidden
- Do NOT add formatting options
- Do NOT add console output (only StringBuilder)

### Expected Output
- Print statements append output to internal StringBuilder
- `execute()` method returns accumulated output
- Each print adds newline

### Files Allowed to Change
- src/engerek/interpreter/Interpreter.java

### Files Allowed to Create
- (none)

### Files Allowed to Delete
- (none)

### Atomicity Check
- [x] Modifies one logical unit (print functionality)
- [x] Reviewable independently
- [x] Revertable independently

### Verification Checklist
- [x] Build passes without errors
- [x] visit(PrintNode) appends to output
- [x] Newline added after each print
- [x] All types (int, float, string) print correctly
- [x] Follows STYLEGUIDE.md

### Dependencies
- Requires: T-018
- Blocks: (none)

### Status
COMPLETED

---

## Task T-022

### Goal
Implement Interpreter visit method for if statements.

### Scope (DO NOT EXCEED)
- Implement `visit(IfNode)` - evaluate condition, execute appropriate branch
- Treat 0 as false, non-zero as true
- Handle null elseBody (no else branch)

### Explicitly Forbidden
- Do NOT add switch/case support
- Do NOT optimize condition evaluation

### Expected Output
- If condition is true (non-zero), then branch executes
- If condition is false (0), else branch executes (if exists)
- Nested ifs work correctly

### Files Allowed to Change
- src/engerek/interpreter/Interpreter.java

### Files Allowed to Create
- (none)

### Files Allowed to Delete
- (none)

### Atomicity Check
- [x] Modifies one logical unit (if statement)
- [x] Reviewable independently
- [x] Revertable independently

### Verification Checklist
- [x] Build passes without errors
- [x] Condition evaluation works
- [x] Then branch executes when true
- [x] Else branch executes when false
- [x] Null elseBody handled correctly
- [x] Nested ifs work
- [x] Follows STYLEGUIDE.md

### Dependencies
- Requires: T-018
- Blocks: (none)

### Status
COMPLETED

---

## Task T-023

### Goal
Implement Interpreter visit methods for loop statements.

### Scope (DO NOT EXCEED)
- Implement `visit(WhileNode)` - execute body while condition is true
- Implement `visit(ForNode)` - execute init, check condition, run body, execute update, repeat
- Limit iterations to prevent infinite loops (max 10000)
- Throw Turkish error if limit exceeded

### Explicitly Forbidden
- Do NOT add break/continue support
- Do NOT optimize loops

### Expected Output
- While loops execute correctly
- For loops execute correctly
- Infinite loops throw "Hata: Döngü limiti aşıldı (10000 iterasyon)"

### Files Allowed to Change
- src/engerek/interpreter/Interpreter.java

### Files Allowed to Create
- (none)

### Files Allowed to Delete
- (none)

### Atomicity Check
- [x] Modifies one logical unit (loop execution)
- [x] Reviewable independently
- [x] Revertable independently

### Verification Checklist
- [x] Build passes without errors
- [x] While loops work correctly
- [x] For loops work correctly
- [x] Infinite loop protection works
- [x] Turkish error message for limit
- [x] Follows STYLEGUIDE.md

### Dependencies
- Requires: T-018
- Blocks: (none)

### Status
COMPLETED

---

## Task T-024

### Goal
Update Engerek.java main entry point to prepare for UI.

### Scope (DO NOT EXCEED)
- Change main method to prepare for JavaFX launch
- Remove file reading logic
- Add comment: "// UI will be launched in T-025"
- Keep class simple

### Explicitly Forbidden
- Do NOT add JavaFX code yet
- Do NOT add UI logic

### Expected Output
- Engerek.java is minimal
- Ready for JavaFX integration
- Compiles without errors

### Files Allowed to Change
- src/engerek/Engerek.java

### Files Allowed to Create
- (none)

### Files Allowed to Delete
- (none)

### Atomicity Check
- [x] Modifies one logical unit (entry point prep)
- [x] Reviewable independently
- [x] Revertable independently

### Verification Checklist
- [x] Build passes without errors
- [x] File reading code removed
- [x] Comment indicates UI launch coming
- [x] Follows STYLEGUIDE.md

### Dependencies
- Requires: (none)
- Blocks: T-025

### Status
COMPLETED

---

## Task T-025

### Goal
Create MainWindow JavaFX class with basic layout.

### Scope (DO NOT EXCEED)
- Create `src/engerek/ui/MainWindow.java`
- Extend `javafx.application.Application`
- Create BorderPane layout: toolbar (top), split pane (center), status bar (bottom)
- Add code editor TextArea (left)
- Add output TextArea (right, read-only)
- Add "Çalıştır" button
- Button does nothing yet (System.out.println placeholder)
- **Logo Integration:**
  - Set `logo.png` as application window icon
  - Display logo (32x32) at left side of toolbar

### Explicitly Forbidden
- Do NOT connect to interpreter yet
- Do NOT add file operations
- Do NOT add complex styling yet

### Expected Output
- Window opens with 2-panel layout
- Left panel is editable
- Right panel is read-only
- Button exists but doesn't execute code

### Files Allowed to Change
- (none)

### Files Allowed to Create
- src/engerek/ui/MainWindow.java

### Files Allowed to Delete
- (none)

### Atomicity Check
- [x] Modifies one logical unit (UI skeleton)
- [x] Reviewable independently
- [x] Revertable independently

### Verification Checklist
- [x] Build passes without errors (requires JavaFX in classpath)
- [x] Class extends Application
- [x] Package is `engerek.ui`
- [x] Window opens when launched
- [x] Left TextArea is editable
- [x] Right TextArea is read-only
- [x] Çalıştır button exists
- [x] SplitPane divides at 50%
- [x] Logo displayed in toolbar (32x32)
- [x] Logo set as window icon
- [x] Follows STYLEGUIDE.md
- [x] Class name matches DOMAIN.md

### Dependencies
- Requires: T-024
- Blocks: T-026, T-027

### Status
COMPLETED

---

## Task T-026

### Goal
Connect MainWindow run button to interpreter.

### Scope (DO NOT EXCEED)
- Import Interpreter, LexicalAnalyzer, SyntaxAnalyzer
- Implement button action handler
- Read text from code editor
- Parse and execute code
- Display output in output panel
- Display errors in output panel with Turkish messages

### Explicitly Forbidden
- Do NOT add file operations
- Do NOT add syntax highlighting
- Do NOT add advanced error formatting

### Expected Output
- Clicking "Çalıştır" executes code
- Output appears in right panel
- Errors show Turkish messages
- Status bar updates

### Files Allowed to Change
- src/engerek/ui/MainWindow.java

### Files Allowed to Create
- (none)

### Files Allowed to Delete
- (none)

### Atomicity Check
- [x] Modifies one logical unit (execution integration)
- [x] Reviewable independently
- [x] Revertable independently

### Verification Checklist
- [ ] Build passes without errors
- [ ] Button executes code from editor
- [ ] Output appears in output panel
- [ ] Errors display with Turkish messages
- [ ] Status bar shows "Çalıştırılıyor..." then "Hazır"
- [ ] No layer violations (check ARCHITECTURE.md)
- [ ] Follows STYLEGUIDE.md

### Dependencies
- Requires: T-025, T-019, T-020, T-021, T-022, T-023
- Blocks: (none)

### Status
PENDING

---

## Task T-027

### Goal
Add CSS styling to MainWindow.

### Scope (DO NOT EXCEED)
- Create `src/engerek/ui/style.css`
- Define dark theme (VS Code inspired)
- Style: toolbar, buttons, text areas, status bar
- Set monospace font for text areas
- Apply CSS to scene in MainWindow
- **Brand Colors:** Use `#D32F2F` (Engerek red) for accent elements (button hover, active states)

### Explicitly Forbidden
- Do NOT add syntax highlighting CSS
- Do NOT add line numbers styling

### Expected Output
- Dark theme applied
- Code editor has monospace font
- Button has hover effect
- Status bar has colored background

### Files Allowed to Change
- src/engerek/ui/MainWindow.java (to load CSS)

### Files Allowed to Create
- src/engerek/ui/style.css

### Files Allowed to Delete
- (none)

### Atomicity Check
- [x] Modifies one logical unit (visual styling)
- [x] Reviewable independently
- [x] Revertable independently

### Verification Checklist
- [ ] CSS file exists
- [ ] Dark theme applied
- [ ] Code editor uses monospace font
- [ ] Button has hover state using brand red (#D32F2F)
- [ ] Status bar has background color
- [ ] All JavaFX selectors valid
- [ ] MainWindow loads CSS successfully
- [ ] Brand colors applied per STYLEGUIDE.md
- [ ] Follows STYLEGUIDE.md

### Dependencies
- Requires: T-025
- Blocks: (none)

### Status
PENDING

---

## Task T-028

### Goal
Update Engerek.java to launch JavaFX application.

### Scope (DO NOT EXCEED)
- Modify main method to call `Application.launch(MainWindow.class, args)`
- Remove placeholder code from T-024

### Explicitly Forbidden
- Do NOT add command line argument parsing
- Do NOT add configuration loading

### Expected Output
- Running Engerek.java launches MainWindow
- Application starts without errors

### Files Allowed to Change
- src/engerek/Engerek.java

### Files Allowed to Create
- (none)

### Files Allowed to Delete
- (none)

### Atomicity Check
- [x] Modifies one logical unit (launch integration)
- [x] Reviewable independently
- [x] Revertable independently

### Verification Checklist
- [ ] Build passes without errors
- [ ] Application launches MainWindow
- [ ] No console errors
- [ ] Follows STYLEGUIDE.md

### Dependencies
- Requires: T-025
- Blocks: (none)

### Status
PENDING

---

## Task T-029

### Goal
Test complete system with all input files.

### Scope (DO NOT EXCEED)
- Run input1.txt through input4.txt in the IDE
- Verify outputs match expected behavior
- Document results in verification

### Explicitly Forbidden
- Do NOT modify code
- Do NOT add new features

### Expected Output
- All input files execute without errors
- Outputs are correct
- UI remains responsive

### Files Allowed to Change
- (none - testing only)

### Files Allowed to Create
- (none)

### Files Allowed to Delete
- (none)

### Atomicity Check
- [x] Modifies one logical unit (system test)
- [x] Reviewable independently
- [x] Revertable independently

### Verification Checklist
- [ ] input1.txt executes correctly
- [ ] input2.txt executes correctly
- [ ] input3.txt executes correctly
- [ ] input4.txt executes correctly
- [ ] UI does not crash
- [ ] Turkish error messages work

### Dependencies
- Requires: T-026
- Blocks: (none)

### Status
PENDING

---

## Task T-030

### Goal
Update .gitignore to exclude compiled files.

### Scope (DO NOT EXCEED)
- Add `*.class` exclusion
- Add `out/` directory exclusion
- Add `.idea/` and `.vscode/` exclusions (IDE metadata)

### Explicitly Forbidden
- Do NOT remove existing .gitignore entries
- Do NOT add project-specific paths

### Expected Output
- .gitignore includes Java and IDE exclusions
- Compiled files not tracked

### Files Allowed to Change
- .gitignore

### Files Allowed to Create
- (none)

### Files Allowed to Delete
- (none)

### Atomicity Check
- [x] Modifies one logical unit (git configuration)
- [x] Reviewable independently
- [x] Revertable independently

### Verification Checklist
- [x] .gitignore contains *.class
- [x] .gitignore contains out/
- [x] .gitignore contains IDE folders
- [x] Existing entries preserved
- [x] Follows STYLEGUIDE.md format

### Dependencies
- Requires: (none)
- Blocks: (none)

### Status
COMPLETED

---
