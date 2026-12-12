# Final Demo — running order for Group 15

Fifteen minutes, ten people, one compiler built over five phases. The aim is to show that **each phase catches something the one before it cannot**, and to finish by running a real program.

Everything below runs from the project folder in IntelliJ: **Run → Edit Configurations → Program arguments**, working directory the project folder.

---

## Before the demo

| Check | Who | When |
|---|---|---|
| `main` is up to date and tagged `v5.0-phase5` | Mercy | the night before |
| **Rebuild Project** is clean, **Run 'All Tests'** is green | Lubna | the night before |
| Six run configurations saved (see below) | Mercy | the night before |
| Every member has read their own two commits | everyone | the night before |
| Laptop plugged in, screen mirroring tested, font size up | Mercy | 15 minutes before |

Save these run configurations so nobody types paths while the room watches:

```
1  --tokens samples/errors.mini
2  --ast    samples/syntax_errors.mini
3  --check  samples/semantic_errors.mini
4  --ir     samples/semantic_valid.mini
5  --opt    samples/optimizer_demo.mini
6  --run    samples/codegen_demo.mini
7  --run    samples/runtime_error.mini
```

Have the project open on `src/main/java/compiler` so the package list is visible when you talk about structure.

---

## Running order

### 0. Opening — Mercy (1 minute)

One sentence on what was built: a compiler for the class mini language, in five phases, in one repository, by ten people. Show the GitHub **Commits** page: about 100 commits, every member's name on it, five tags from `v1.0-phase1` to `v5.0-phase5`.

Then the structure, in one breath: `lexer` → `parser` → `semantic` → `ir` → `codegen`/`vm` → `opt`.

### 1. Phase 1, the scanner — Philip and Egmine (2 minutes)

Run **config 1**. `samples/errors.mini` is deliberately full of lexical mistakes.

Say: the scanner turns text into tokens, and it is the only phase that can see a character that belongs to no token at all. Point at one error message with its line and column.

### 2. Phase 2, the parser — Osei and Kessina (2 minutes)

Run **config 2**. Five syntax errors, five messages, no cascade.

The point to make: **the parser recovers.** After each mistake it skips to a safe place and carries on, which is why one run finds all five rather than stopping at the first. Mention that a missing `;` is reported at the end of the previous line, where you would actually type it.

### 3. Phase 3, the checker — Michael and Baria (3 minutes)

Run **config 3**. Six semantic errors.

This is the first big "the earlier phase cannot do this" moment. Say it plainly: **`samples/semantic_errors.mini` scans perfectly and parses perfectly.** Every one of those six mistakes is invisible to Phases 1 and 2. Pick two to read out — the duplicate declaration and the `int + string` — and say why only a symbol table and a type table can catch them.

Then run **config 4** to show the three-address code: the tree flattened, `if` and `while` turned into labels and jumps.

### 4. Phase 4, code generation — Wrightner and Oliver (3 minutes)

Run **config 6** and type `5` at the prompt. The compiler runs a program.

Then run **config 7**. This is the second "cannot do this" moment, and the strongest one in the whole demo:

> This file passes the scanner, the parser **and** the checker. The checker knows `count / divisor` has two int operands, which is allowed. It cannot know that `divisor` will become zero. Only Phase 4 finds out, and only at the moment the division happens.

Exit code 6, and the line after the division never runs.

If there is time, run `--asm samples/codegen_demo.mini` and point at one forward jump and one backward jump: that pair **is** the `while` loop.

### 5. Phase 5, the optimizer — Lubna and Mercy (3 minutes)

Run **config 5**. Show the before, the after, and the report.

Walk through one example of each pass on screen:

| Pass | What to point at |
|---|---|
| Constant folding | `t1 = 2 * 3` became `6` — worked out at compile time |
| Algebraic simplification | `total = base + 0` became a copy — the value was never known, only the shape |
| Copy propagation | a temporary replaced by the name it was copied from |
| Dead code elimination | `unused = 99` is gone entirely |
| Jump optimization | a spare label from the `&&` is gone |

Then the line that matters: **the program still does exactly the same thing.** An optimizer that changes the answer is a bug.

### 6. Tests and close — Lubna (1 minute)

Right-click `src/test/java` → **Run 'All Tests'**. Leave the green bar on screen while you say the last sentence.

Close with what each phase contributed, in one line each, and what you would do next (fold comparisons, wire the optimizer into `--run`, register allocation).

---

## Questions to expect, and who answers

| Question | Who |
|---|---|
| Why recursive descent rather than a parser generator? | Osei |
| How does the parser recover from an error? | Kessina |
| What is in the symbol table, and what happens at a `{`? | Baria |
| Why is `int x = 2.5;` an error rather than a rounding? | Michael |
| What does "three-address" mean? | Wrightner |
| Why does code generation need two passes? | Osei |
| Why a virtual machine rather than real assembly? | Michael |
| Why does the optimizer run its passes more than once? | Philip |
| Why is division by zero not folded at compile time? | Baria |
| How did you split the work? | Mercy |
| How was AI used, and how is that recorded? | Mercy |

On the last one, answer straight: an AI assistant was used, every commit that used it is tagged `[AI: Claude-assisted]`, and each member can explain the code committed under their name. Then offer to open any file and explain it. That offer is the answer.

---

## If something breaks

- **A run configuration fails:** move on to the next one and come back. Do not debug in front of the room.
- **The build is red:** show the tagged release on GitHub instead, and say the working tree has an in-progress change.
- **A question nobody can answer:** say so, say where in the code the answer lives, and offer to follow up. That lands better than guessing.
