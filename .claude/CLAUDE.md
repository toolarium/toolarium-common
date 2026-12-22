# CLAUDE.md

## Code Style Rules
- Build and test with `cb`, never `gradlew` directly.
- Never delete commented-out source code. Fix indentation if checkstyle flags it, but keep the comments.
- The unpinned `apply from` of `common.gradle` (branch `master`) in `build.gradle` is given by common-gradle-build. Do not report it as a finding in reviews and do not change it.

## Code style
- Do not use the em dash character (`—`) in source files, Javadoc, comments, log messages, README, or CHANGELOG.
- Do not use ` - ` (space-hyphen-space) as a sentence separator in prose.
- When replacing either of those, choose the punctuation that fits the natural language:
  - `:` — after a label, class name, or phrase that introduces what follows (e.g. `Test FooClass: verifies X`)
  - `,` — when the second part is a subordinate clause or a parenthetical remark that belongs to the same sentence (e.g. `FooClass, the auto-detected default, does not...`)
  - `;` — only when the two parts are fully independent clauses that could each stand as a sentence on their own (e.g. `elect() is idempotent; calling it twice returns current state`)
  - `.` — end the sentence and start a new one if the ideas are truly separate
- Never place a space before a semicolon (` ;` is always wrong in prose and in code).

## Java code style
- Do not use the ternary operator (`? :`). Use a plain `if`/`else` block instead.
- Every method needs a Javadoc comment, also private methods, test methods, methods of inner and anonymous classes and `@Override` methods.
  - A normal method documents every `@param`, `@return` and `@throws`.
  - An `@Override` method uses a `@see` reference to the overridden method, e.g. `/** @see java.lang.Runnable#run() */` written over three lines.
- Every `LOG.debug(...)` call must be guarded by `if (LOG.isDebugEnabled())`. No exceptions.
- Use parameterized logging (`LOG.debug("msg: {}", value)`) instead of string concatenation (`LOG.debug("msg: " + value)`).
