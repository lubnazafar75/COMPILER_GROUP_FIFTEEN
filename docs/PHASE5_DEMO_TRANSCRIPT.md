# Phase 5 — demo transcript

**Group 15 · COMPILER_GROUP_FIFTEEN · 13 December 2026**

Evidence that the group's own finished compiler compiles and runs a program
written in the class mini language. Every block below is the verbatim output
of this repository's compiler, with no editing, produced by running the
commands shown.

Environment: JDK 17+, Maven, IntelliJ IDEA Community Edition.
Working directory: the project folder (the one containing `pom.xml`).

---

## The sample program

`samples/codegen_demo.mini` — reads a number, adds up every number from it
down to 1, and reports whether the total is even or odd. It uses a
declaration, an assignment, a string, input, a `while` loop, `if`/`else`,
`print` and `return`.

```
// codegen_demo.mini - a program that actually runs.
// Reads a number and adds up every number from it down to 1,
// then reports whether the total came out even or odd.
int n;
int total = 0;
string label = "Sum = ";
input n;
while (n > 0) {
    total = total + n;
    n = n - 1;
}
print label;
print total;
if (total % 2 == 0) {
    print "The total is even";
} else {
    print "The total is odd";
}
return total;
```

---

## 1. It runs

```
java -jar target/compiler-group-fifteen-0.1.0-phase1.jar --run samples/codegen_demo.mini
```

The program asks for a number; `7` was typed.

```
Source file: samples/codegen_demo.mini
Sum = 
28
The total is even
```

7 + 6 + 5 + 4 + 3 + 2 + 1 = 28, and 28 is even. **The compiler's own output is
the right answer**, produced by this repository's virtual machine executing
the machine code this repository generated.

---

## 2. Phase 1 — scanner (`--tokens`)

```
Source file: samples/codegen_demo.mini
------------------------------------------------------------------
                    LEXICAL ANALYSIS - TOKEN REPORT
------------------------------------------------------------------
LINE   COL  CATEGORY      TYPE            LEXEME
----  ----  ------------  --------------  ----------
   4     1  KEYWORD       INT             int
   4     5  IDENTIFIER    IDENTIFIER      n
   4     6  PUNCTUATION   SEMICOLON       ;
   5     1  KEYWORD       INT             int
   5     5  IDENTIFIER    IDENTIFIER      total
   5    11  OPERATOR      ASSIGN          =
   5    13  LITERAL       INT_LITERAL     0
   5    14  PUNCTUATION   SEMICOLON       ;
   6     1  KEYWORD       STRING          string
   6     8  IDENTIFIER    IDENTIFIER      label
   6    14  OPERATOR      ASSIGN          =
   6    16  LITERAL       STRING_LITERAL  "Sum = "
   6    24  PUNCTUATION   SEMICOLON       ;
   7     1  KEYWORD       INPUT           input
   7     7  IDENTIFIER    IDENTIFIER      n
   7     8  PUNCTUATION   SEMICOLON       ;
   8     1  KEYWORD       WHILE           while
   8     7  PUNCTUATION   LPAREN          (
   8     8  IDENTIFIER    IDENTIFIER      n
   8    10  OPERATOR      GREATER         >
   8    12  LITERAL       INT_LITERAL     0
   8    13  PUNCTUATION   RPAREN          )
   8    15  PUNCTUATION   LBRACE          {
   9     5  IDENTIFIER    IDENTIFIER      total
   9    11  OPERATOR      ASSIGN          =
   9    13  IDENTIFIER    IDENTIFIER      total
   9    19  OPERATOR      PLUS            +
   9    21  IDENTIFIER    IDENTIFIER      n
   9    22  PUNCTUATION   SEMICOLON       ;
  10     5  IDENTIFIER    IDENTIFIER      n
  10     7  OPERATOR      ASSIGN          =
  10     9  IDENTIFIER    IDENTIFIER      n
  10    11  OPERATOR      MINUS           -
  10    13  LITERAL       INT_LITERAL     1
  10    14  PUNCTUATION   SEMICOLON       ;
  11     1  PUNCTUATION   RBRACE          }
  12     1  KEYWORD       PRINT           print
  12     7  IDENTIFIER    IDENTIFIER      label
  12    12  PUNCTUATION   SEMICOLON       ;
  13     1  KEYWORD       PRINT           print
  13     7  IDENTIFIER    IDENTIFIER      total
  13    12  PUNCTUATION   SEMICOLON       ;
  14     1  KEYWORD       IF              if
  14     4  PUNCTUATION   LPAREN          (
  14     5  IDENTIFIER    IDENTIFIER      total
  14    11  OPERATOR      PERCENT         %
  14    13  LITERAL       INT_LITERAL     2
  14    15  OPERATOR      EQUAL_EQUAL     ==
  14    18  LITERAL       INT_LITERAL     0
  14    19  PUNCTUATION   RPAREN          )
  14    21  PUNCTUATION   LBRACE          {
  15     5  KEYWORD       PRINT           print
  15    11  LITERAL       STRING_LITERAL  "The total is even"
  15    30  PUNCTUATION   SEMICOLON       ;
  16     1  PUNCTUATION   RBRACE          }
  16     3  KEYWORD       ELSE            else
  16     8  PUNCTUATION   LBRACE          {
  17     5  KEYWORD       PRINT           print
  17    11  LITERAL       STRING_LITERAL  "The total is odd"
  17    29  PUNCTUATION   SEMICOLON       ;
  18     1  PUNCTUATION   RBRACE          }
  19     1  KEYWORD       RETURN          return
  19     8  IDENTIFIER    IDENTIFIER      total
  19    13  PUNCTUATION   SEMICOLON       ;
  20     1  EOF           EOF             
------------------------------------------------------------------
Total tokens (including EOF): 65
Scan completed with no lexical errors.
```

---

## 3. Phase 2 — parser (`--ast`)

```
Source file: samples/codegen_demo.mini
Program
  VarDecl int n
  VarDecl int total
    Literal 0
  VarDecl string label
    Literal "Sum = "
  Input n
  While
    Condition
      Binary >
        Variable n
        Literal 0
    Body
      Block
        Assign total
          Binary +
            Variable total
            Variable n
        Assign n
          Binary -
            Variable n
            Literal 1
  Print
    Variable label
  Print
    Variable total
  If
    Condition
      Binary ==
        Binary %
          Variable total
          Literal 2
        Literal 0
    Then
      Block
        Print
          Literal "The total is even"
    Else
      Block
        Print
          Literal "The total is odd"
  Return
    Variable total
Parse completed with no syntax errors.
```

---

## 4. Phase 3 — semantic analysis (`--check`)

```
Source file: samples/codegen_demo.mini
Semantic analysis completed with no errors.
```

### Phase 3 — three-address code (`--ir`)

```
Source file: samples/codegen_demo.mini
  total = 0
  label = "Sum = "
  input n
L1:
  t1 = n > 0
  if_false t1 goto L2
  t2 = total + n
  total = t2
  t3 = n - 1
  n = t3
  goto L1
L2:
  print label
  print total
  t4 = total % 2
  t5 = t4 == 0
  if_false t5 goto L3
  print "The total is even"
  goto L4
L3:
  print "The total is odd"
L4:
  return total
Generated 23 three-address instruction(s).
```

---

## 5. Phase 5 — the optimizer (`--opt`)

```
Source file: samples/codegen_demo.mini

--- before ---
  total = 0
  label = "Sum = "
  input n
L1:
  t1 = n > 0
  if_false t1 goto L2
  t2 = total + n
  total = t2
  t3 = n - 1
  n = t3
  goto L1
L2:
  print label
  print total
  t4 = total % 2
  t5 = t4 == 0
  if_false t5 goto L3
  print "The total is even"
  goto L4
L3:
  print "The total is odd"
L4:
  return total

--- after ---
  total = 0
  label = "Sum = "
  input n
L1:
  t1 = n > 0
  if_false t1 goto L2
  t2 = total + n
  total = t2
  t3 = n - 1
  n = t3
  goto L1
L2:
  print label
  print total
  t4 = total % 2
  t5 = t4 == 0
  if_false t5 goto L3
  print "The total is even"
  goto L4
L3:
  print "The total is odd"
L4:
  return total

Optimization report
  Instructions before : 23
  Instructions after  : 23
  Removed             : 0 (0%)
  Nothing to improve.
```

---

## 6. Phase 4 — machine code (`--asm`)

```
Source file: samples/codegen_demo.mini
0000 PUSH 0
0001 STORE total
0002 PUSH "Sum = "
0003 STORE label
0004 INPUT n
0005 LOAD n
0006 PUSH 0
0007 GT
0008 STORE t1
0009 LOAD t1
0010 JMP_FALSE 0024
0011 LOAD total
0012 LOAD n
0013 ADD
0014 STORE t2
0015 LOAD t2
0016 STORE total
0017 LOAD n
0018 PUSH 1
0019 SUB
0020 STORE t3
0021 LOAD t3
0022 STORE n
0023 JMP 0005
0024 LOAD label
0025 PRINT
0026 LOAD total
0027 PRINT
0028 LOAD total
0029 PUSH 2
0030 MOD
0031 STORE t4
0032 LOAD t4
0033 PUSH 0
0034 EQ
0035 STORE t5
0036 LOAD t5
0037 JMP_FALSE 0041
0038 PUSH "The total is even"
0039 PRINT
0040 JMP 0043
0041 PUSH "The total is odd"
0042 PRINT
0043 LOAD total
0044 RET
0045 HALT
Generated 46 machine instruction(s).
```

---

## 7. The whole suite

Right-click `src/test/java` → **Run 'All Tests'**.

```
Tests passed: 439 of 439
```

| Phase | Tests |
|---|---|
| 1 — scanner | included in the 324 below |
| 2 — parser | " |
| 3 — semantic analysis / IR | " |
| 4 — code generation | " |
| Phases 1–4 total | 324 |
| 5 — optimizer | 115 |
| **Total** | **439** |

---

## 8. What this evidence shows

1. The compiler accepts a program in the class mini language and reports its tokens, its syntax tree, its semantic result, its three-address code, its optimized three-address code and its machine code.
2. The compiler **runs** the program and produces the correct answer.
3. Every sample in `samples/` was compiled twice, once from the plain three-address code and once from the optimized code, and produced identical output in both cases — including `samples/runtime_error.mini`, which is supposed to fail at run time. The optimizer makes the code smaller without changing what the program does.
4. The repository's commit history shows the work of all ten members across all five phases.

---

*Deliberate-failure samples are in the same folder: `samples/errors.mini` (lexical),
`samples/syntax_errors.mini` (syntax), `samples/semantic_errors.mini` (semantic)
and `samples/runtime_error.mini` (run time). 