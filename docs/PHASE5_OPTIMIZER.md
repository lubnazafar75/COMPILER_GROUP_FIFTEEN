
# Phase 5 — Optimization

Phase 4 produced code that runs. Phase 5 produces code that runs **doing less work**, without changing what the program does.

```text
source --> Scanner --> Parser --> Checker --> IR generator --> OPTIMIZER --> Code generator --> VM
 (P1)       (P1)       (P2)       (P3)          (P3)            (P5)            (P4)          (P4)
```

The optimizer works on the three-address code from Phase 3, not on the machine code. That is deliberate: the IR is simple and regular, so a pass is a short loop over a list, and anything improved there is improved for every back end that might come later.

**The one rule that matters: an optimizer that changes the answer is a bug, not an optimization.** Every pass below is written to be obviously safe, and several deliberately refuse chances to be clever.

## The passes

| Pass | What it does | Example |
|---|---|---|
| Constant folding | Works out at compile time anything already known | `t1 = 2 + 3` → `t1 = 5` |
| Algebraic simplification | Uses the rules of arithmetic on unknown values | `t1 = x + 0` → `t1 = x` |
| Copy propagation | Uses the original name instead of a copy of it | `x = t1; y = x + 1` → `y = t1 + 1` |
| Dead code elimination | Removes work whose answer nobody reads | `t2 = t1` with no reader → gone |
| Jump optimization | Removes useless jumps, unreachable code and unused labels | `goto L1; L1:` → `L1:` |

### Constant folding

Folds the five arithmetic operations and prefix `-` when every operand is a number written in the program, and joins two string literals. The folded instruction becomes a `COPY`, which later passes can often remove entirely.

It deliberately does **not** fold:

- **Division or remainder by zero.** The program is supposed to fail when it runs. Folding it would move the error to compile time, or crash the compiler.
- **Comparisons and `!`.** Their answer is a bool, and the machine has no way to write a bool as a constant: `PUSH true` is not something `VirtualMachine.parseConstant` can read. Folding them would produce code the machine cannot run.

### Algebraic simplification

`x + 0`, `0 + x`, `x - 0`, `x * 1`, `1 * x`, `x / 1` all become a copy of `x`. `x * 0` and `0 * x` become `0`.

The point is that **constant folding cannot do any of these**, because `x` is still unknown. This pass works on the *shape* of the expression rather than on its value.

Only whole-number `0` and `1` count. `0.0` and `1.0` are left alone, because an int mixed with a float gives a float, and the type was settled back in Phase 3.

### Copy propagation

When one name has simply been copied into another, later instructions can use the original:

```text
t1 = a + b          t1 = a + b
t2 = t1        -->  t2 = t1
x  = t2 * 2         x  = t1 * 2
```

A constant counts as a copy too, which is where most of the gain comes from:

```text
t1 = 6              t1 = 6
base = t1      -->  base = 6
x = base * 2        x = 6 * 2      <-- constant folding then finishes the job
```

The copy itself is left behind for dead code elimination to sweep up on the next round. **Each pass does one job.**

This pass only runs **inside a basic block**. Across a label the copy cannot be trusted, because a jump may land there with the names holding anything. A mapping is also dropped as soon as either name is written to again.

A jump's operand is a label, not a slot, so it is never replaced.

### Dead code elimination

An instruction goes only if it writes to a name and **that name is never read anywhere in the program**.

"Anywhere", not "later", because a loop jumps backwards: an instruction near the end may well be read by one near the start.

```text
L1:
  print n          <-- reads n
  n = n - 1        <-- writes n; the read above comes AFTER it in the program
  goto L1              but BEFORE it in time
```

`print`, `input`, `return` and the jumps are never removed. `input` in particular writes a slot but also consumes a line of the program's input, which is something you can observe.

### Jump optimization

Three jobs, in order:

1. A jump to the instruction that comes next anyway is removed.
2. Code between an unconditional jump and the next label can never be reached, so it is removed.
3. A label that no jump mentions is only a marker, so it is removed.

Phase 3's `if`/`else` and short-circuit `&&`/`||` code leaves exactly these shapes behind, so this pass pays for itself on almost any program with a condition in it. A **conditional** jump is never removed, because control can still fall through it.

## Basic blocks

A basic block is a run of instructions that always executes together: no way in except at the top, no way out except at the bottom. A new block starts at the first instruction, at every label, and straight after a jump or a return.

```text
  t1 = a + 1
  x  = t1          <-- here x and t1 certainly hold the same value
L1:                <-- a jump can land here from anywhere,
  print x              so nothing above can be assumed any more
```

Copy propagation is the pass that needs this. Without blocks it would be wrong.

## Why the passes run more than once

The passes feed each other. One round of this:

```text
t1 = 2 + 3        constant folding     t1 = 5
t2 = t1           copy propagation     t2 = 5
x  = t2 * 1       algebraic rule       x  = t2
```

leaves `t1` and `t2` with nobody reading them, which only the **next** round's dead code elimination can see. Two rounds do far more than twice one.

The `Optimizer` loops until a whole round makes no change at all, which is the proof that nothing more is to be had. `MAX_ROUNDS` guards against a pair of passes that might otherwise undo each other for ever.

## Classes

| Class | Package | Job |
|---|---|---|
| `Optimization` | `compiler.opt` | What a pass is: a name, and `apply` returning a new program and a change count |
| `Operands` | `compiler.opt` | Is this operand a number, a string, a name, a temporary? |
| `OptimizationReport` | `compiler.opt` | What the passes did, for `--opt` to print |
| `BasicBlocks` | `compiler.opt` | Splits a program into runs that always execute together |
| `ConstantFolder` | `compiler.opt` | Pass 1 |
| `AlgebraicSimplifier` | `compiler.opt` | Pass 2 |
| `CopyPropagator` | `compiler.opt` | Pass 3 |
| `DeadCodeEliminator` | `compiler.opt` | Pass 4 |
| `JumpOptimizer` | `compiler.opt` | Pass 5 |
| `Optimizer` | `compiler.opt` | Runs them all to a fixed point and builds the report |

No pass ever changes the program it is given; each builds a new list. That makes a pass easy to test on its own, and it means the order can be changed without one pass spoiling another's input.

## Usage

```text
java -jar target/compiler-group-fifteen-0.1.0-phase1.jar --opt samples/optimizer_demo.mini
```

In IntelliJ: **Run > Edit Configurations > Program arguments**: `--opt samples/optimizer_demo.mini`.

`--opt` prints the three-address code before, the three-address code after, and the report. Exit codes are unchanged from Phase 4.

The Phase 4 modes `--asm` and `--run` still compile the **unoptimized** IR. Wiring the optimizer into them is a one-line change (`Backend.compile(new Optimizer().optimize(ir))`), and worth showing live at the demo, but it is left out of the committed code so that the Phase 4 tests keep checking Phase 4's own output.

## Sample program

`samples/optimizer_demo.mini` is written so that every pass has something to do: a constant expression, an `+ 0`, an unused variable, a `* 1` inside a loop, and an `&&` whose spare labels the jump pass clears up.

## Tests

115 new JUnit 5 tests in `src/test/java/compiler/opt` and the top-level package. Each pass is tested on its own with three-address code written **by hand**, so a failure points at one pass rather than at the whole compiler.

The tests that matter most are the ones checking what a pass refuses to do: division by zero left unfolded, comparisons left alone, a copy not carried across a label, a backward-jump read keeping an instruction alive. Those are the places where an optimizer goes wrong quietly.

## Known limitations (what we would do next)

- Comparisons are not folded, because the IR has no bool constant. Adding one to `IrOp`/`VirtualMachine.parseConstant` would unlock `if (1 < 2)` entirely.
- Copy propagation stops at block boundaries. A proper data-flow analysis across the whole control-flow graph would carry values through a loop.
- No common subexpression elimination: `a + b` computed twice is still computed twice.
- No loop-invariant code motion: work inside a loop that never changes is still done every round.
- The optimizer is not yet wired into `--asm` and `--run`.
