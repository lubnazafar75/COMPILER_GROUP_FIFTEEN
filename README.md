# COMPILER_GROUP_FIFTEEN — Mini-Language Compiler

Group Members
1. philipessel177-ctr : PS/CSC/23/0157
2. kwadwofokuo88 : PS/CSC/23/0158
3. michael-addo-0x1 : PS/CSC/23/0159
4. Alexxes : PS/CSC/23/0160
5. LightenStar13 : PS/CSC/23/0161
6. egminejames5-creat : PS/CSC/23/0163
7. missAttaGyamfi : PS/CSC/23/0164
8. lubnazafar75 : PS/CSC/23/0167
9. bariamahmood : PS/CSC/23/0169
10. Oliversedinam : PS/CSC/23/0170

Term project (Group 15): a compiler for the class mini language, built in five phases in this one repository.

| Phase | Deliverable | Status | Deadline |
|---|---|---|---|
| 1 | Scanner (lexical analysis) | Done | 25 Oct 2026 |
| 2 | Parser (syntax analysis) | Done | 8 Nov 2026 |
| 3 | Semantic analysis / IR | Done | 22 Nov 2026 |
| 4 | Code generation | Done | 6 Dec 2026 |
| 5 | Optimizer + final demo | Done | 13 Dec 2026 |

A complete compiler: it reads a program, checks it in three different ways, turns it into machine instructions, improves them, and runs the result.

---

## Quick start

**Requirements:** JDK 17 or newer. Maven is bundled with IntelliJ IDEA Community Edition, so no separate install is needed.

### In IntelliJ IDEA (recommended)

1. **File → Open** and select the project folder. IntelliJ detects `pom.xml` and loads it as a Maven project.
2. If prompted, set the SDK: **File → Project Structure → Project → SDK** → Java 17 or newer.
3. Open `src/main/java/compiler/Main.java` and click the green Run arrow beside `main`. It prints a usage message and stops — this is expected, because no file was given.
4. Click the **Main** dropdown at the top right → **Edit Configurations…** and set:
   - **Program arguments:** `--run samples/codegen_demo.mini`
   - **Working directory:** the project folder (the one containing `pom.xml`)
5. Click **OK**, then the green Run arrow. The program asks for a number: type one in the Run panel and press Enter.
6. To try the other modes, change only **Program arguments** and run again.

### From a terminal

```
mvn package
java -jar target/compiler-group-fifteen-0.1.0-phase1.jar --run samples/codegen_demo.mini
```

Run the commands from the project folder. The exact jar file name is whatever appears in `target/` after `mvn package`.

---

## The seven modes

```
--tokens <file.mini>     Phase 1: print the token report
--ast    <file.mini>     Phase 2: print the syntax tree
--check  <file.mini>     Phase 3: check that the program makes sense
--ir     <file.mini>     Phase 3: print the three-address code
--opt    <file.mini>     Phase 5: optimize it, and show what changed
--asm    <file.mini>     Phase 4: print the machine code listing
--run    <file.mini>     Phase 4: compile and run the program
```

Each mode runs every earlier phase first and stops at the first phase that fails. There is no sense generating code for a program that does not parse, or does not make sense.

| Exit code | Meaning |
|---|---|
| 0 | Success |
| 1 | Lexical errors |
| 2 | Wrong arguments |
| 3 | File could not be read |
| 4 | Syntax errors |
| 5 | Semantic errors |
| 6 | Runtime error |

| Sample file | Phase | Purpose |
|---|---|---|
| `samples/hello.mini` | 1 | Valid program |
| `samples/errors.mini` | 1 | Deliberate lexical errors |
| `samples/parser_valid.mini` | 2 | Valid program using every construct |
| `samples/syntax_errors.mini` | 2 | Five deliberate syntax errors |
| `samples/semantic_valid.mini` | 3 | Parses and makes sense |
| `samples/semantic_errors.mini` | 3 | Six deliberate semantic errors |
| `samples/codegen_demo.mini` | 4 | A program that runs and produces output |
| `samples/runtime_error.mini` | 4 | Passes every check, then divides by zero |
| `samples/optimizer_demo.mini` | 5 | Written so every optimization pass has something to do |

---

## Phase 5 — the sample run

```
--opt samples/optimizer_demo.mini
```

Prints the three-address code before, the three-address code after, and a report of what changed. Exit code **0**.

```
Optimization report
  Instructions before : 30
  Instructions after  : 24
  Removed             : 6 (20%)

  Constant folding           1
  Algebraic simplification   2
  Copy propagation           6
  Dead code elimination      5
  Jump optimization          1
  Rounds                     2
```

What to look for in the "after" listing:

| Pass | What it did |
|---|---|
| Constant folding | `t1 = 2 * 3` became `6` — worked out at compile time |
| Algebraic simplification | `total = base + 0` became a copy — the value was unknown, only the shape mattered |
| Copy propagation | a temporary was replaced by the name it was copied from |
| Dead code elimination | `unused = 99` is gone entirely |
| Jump optimization | the `print` written after the `return` is gone — nothing could ever reach it |

**The program still does exactly the same thing.** An optimizer that changes the answer is a bug, not an optimization. That is why several passes deliberately refuse chances to be clever: division by zero is never folded, because the program is supposed to fail when it runs; comparisons are never folded, because the machine has no way to write a bool as a constant.

The optimizer runs its passes over and over until a whole round makes no change, because the passes feed each other: folding creates copies, propagating copies creates dead code, and only the next round can see it.

---

## Phase 4 — the sample runs

```
--run samples/codegen_demo.mini
```

Reads a number, adds up every number from it down to 1, and reports whether the total is even or odd. With `5` typed at the prompt it prints `Sum = `, `15`, `The total is odd`. Exit code **0**.

```
--run samples/runtime_error.mini
```

This file passes the scanner, the parser **and** the checker. The checker knows `count / divisor` has two int operands, which is allowed; it cannot know that `divisor` will become zero. Only Phase 4 finds out, and only at the moment the division happens.

```
Dividing:
2
Dividing again:
Runtime error: divide by zero
```

Exit code **6**. The line after the division is never reached.

```
--asm samples/codegen_demo.mini
```

A numbered listing. The number on the left is the **address**, which is what a jump operand refers to. A `while` loop is a pair of jumps — one forward past the body, one backward to the test.

---

## Phases 1 to 3 — the sample runs

```
--tokens samples/hello.mini           token report, exit 0
--tokens samples/errors.mini          lexical errors, exit 1
--ast    samples/parser_valid.mini    syntax tree, exit 0
--ast    samples/syntax_errors.mini   five syntax errors, exit 4
--check  samples/semantic_valid.mini  no errors, exit 0
--check  samples/semantic_errors.mini six semantic errors, exit 5
--ir     samples/semantic_valid.mini  three-address code, exit 0
```

`--check samples/semantic_errors.mini` reports all six mistakes in one run, each with its line and column:

```
6 semantic error(s) found:
Semantic Error [Line 5, Col 5]: Variable 'x' is already declared in this scope as int x (declared on line 4)
Semantic Error [Line 7, Col 1]: Variable 'y' is used but never declared
Semantic Error [Line 10, Col 1]: Cannot store a string value in 'x', which is declared as int
Semantic Error [Line 12, Col 9]: Operator '+' cannot be used with int and string
Semantic Error [Line 14, Col 1]: The condition of 'if' must be a bool, but it is int
Semantic Error [Line 15, Col 11]: Variable 'total' is used but never declared
```

`--ast samples/syntax_errors.mini` reports five syntax errors, recovering after each so one run finds them all.

---

## Running the tests

In IntelliJ: right-click `src/test/java` → **Run 'All Tests'**.
From a terminal: `mvn test`.

Expected: **439 tests, all passing** — 32 scanner, 83 parser, 111 semantic analysis and IR, 103 code generation, 115 optimization.

They cover every token kind, every syntax tree node, operator precedence, each kind of lexical, syntax and semantic error with its message and position, error recovery, scoping and type rules, the three-address code for every construct, the machine code for every three-address instruction, label resolution, the virtual machine's arithmetic and control flow, runtime errors, every optimization pass including the cases each pass must refuse, and all seven command-line modes.

---

## Project layout

```
src/main/java/compiler/
    Main.java                 CLI entry point (seven modes)
    lexer/                    Phase 1: scanner
    ast/                      Phase 2: syntax tree nodes
    parser/                   Phase 2: recursive-descent parser
    semantic/                 Phase 3: types, symbol table, checkers
    ir/                       Phase 3: three-address code
    opt/                      Phase 5: optimization passes
    codegen/                  Phase 4: label resolution and code generation
    vm/                       Phase 4: the virtual machine
    error/                    Lexical, syntax and semantic error collection
    util/                     Token, syntax tree, IR and machine code printers
src/test/java/compiler/       JUnit 5 tests
samples/                      Example .mini programs
docs/                         Phase documentation and the demo script
```

## Documentation

- `docs/PHASE1_SCANNER.md` — token specification
- `docs/PHASE2_PARSER.md` — grammar, operator precedence, syntax tree, error recovery
- `docs/PHASE3_SEMANTIC.md` — types, scopes, semantic rules, three-address code
- `docs/PHASE4_CODEGEN.md` — the virtual machine, the instruction set, two-pass code generation
- `docs/PHASE5_OPTIMIZER.md` — the optimization passes and why each one is safe
- `docs/DEMO_SCRIPT.md` — running order for the final demo
- `docs/PHASE5_DEMO_TRANSCRIPT.md` — **the Phase 5 evidence**: a sample program in the mini language and the verbatim output of this compiler compiling and running it

## Team (Group 15)

| Member | Index | Phase 1 | Phase 2 | Phase 3 | Phase 4 | Phase 5 |
|---|---|---|---|---|---|---|
| Mercy Atta Gyamfi | 0164 | Team lead — repo, build, `Main` | Grammar doc, `Main --ast` | Design doc, `Main --check/--ir` | Design doc, `Main --asm/--run` | Design doc, `Main --opt` |
| Philip Essel | 0157 | `Token`, `TokenType`, `SourceReader`, `Lexer` | `Program`, `Parser` | `SemanticAnalyzer` | `Backend` | `Optimizer`, demo script |
| Osei Yeboah | 0158 | `StringScanner`, `CommentSkipper` | `StatementParser` | `DeclarationChecker` | `LabelResolver` | `DeadCodeEliminator` |
| Michael Addo | 0159 | `KeywordTable` | `TokenStream` | `TypeChecker` | `VirtualMachine` | `JumpOptimizer` |
| Kessina Alex | 0160 | `NumberScanner`, `OperatorScanner` | `ExpressionParser` | `TypeRules`, `IrGenerator` | `CodeGenerator` | `CopyPropagator` |
| Wrightner Owusu Ansah | 0161 | `LexicalError`, `ErrorReporter` | Node and printer tests | IR instruction types | `Instruction`, `VmProgram` | `BasicBlocks` |
| Egmine James | 0163 | Tests part A | Expression nodes | `Type`, `Symbol` | `OpCode` | `Optimization`, `Operands`, report |
| Lubna Zafar | 0167 | Tests part B, docs | `ParserErrorTest` | `IrBuilder`, error tests | `AsmPrinter` | Test helpers, pipeline test; merges into `draft` |
| Baria Mahmood | 0169 | `TokenPrinter` | Statement nodes, `AstPrinter` | `SymbolTable`, `IrPrinter` | `Value` | `ConstantFolder` |
| Oliver Sedinam Agbenyadzi | 0170 | `TestUtil`, samples | Syntax error classes | Semantic error classes | `VmException`, test helpers | `AlgebraicSimplifier` |

## Use of AI assistance

This project was developed with the help of an AI assistant (Claude). Commits that used it are tagged `[AI: Claude-assisted]` in the commit message. Each member is responsible for understanding and being able to explain the code committed under their name.
