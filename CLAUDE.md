# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this repo is

LeetCode solutions for Java interview prep. Each solution is rewritten with beginner-friendly comments and a step-by-step visualization trace (`print` / `System.out.println`), so running it shows how the algorithm works. There is no build system, package, or test framework.

## Running

Every file runs on its own, with no compile step:

```
java two_pointers_java/Lc15_3Sum.java       # Java 17+
python3 two_pointers_python/lc_15_3sum.py   # Python 3.10
```

"Tests" are the hand-written calls in `main` / `if __name__ == "__main__":`. Only Test 1 is active; the others are commented out with their expected output in a trailing comment. To run another test, uncomment it. After writing or changing a solution, run it and check that each result matches its expected-output comment.

## Layout

- `<topic>_java/` and `<topic>_python/` folders (e.g. `two_pointers_java/` + `two_pointers_python/`) hold the same problems in each language. Not every topic has both yet.
- Naming: `Lc<num>_<PascalCaseName>.java` (public class name = file name) and `lc_<num>_<snake_case_name>.py`. A `_2` / `_v2` / `_TwoArrays`-style suffix marks an alternative solution to the same problem. Tree (and graph / grid) solutions end with the search and the style: `_DFS_Recursive` / `_DFS_Iterative` / `_BFS_Iterative` in Java, `_dfs_recursive` / `_dfs_iterative` / `_bfs_iterative` in Python (e.g. `Lc104_MaximumDepthOfBinaryTree_DFS_Recursive.java`, `lc_104_maximum_depth_of_binary_tree_dfs_recursive.py`). A `_2` for another way of writing the same search and style goes after that, at the very end (`Lc145_BinaryTreePostorderTraversal_DFS_Iterative_2.java`).
- `prompts/` holds the specs for producing solutions. These are the source of truth for style and visualization rules:
  - `prompt_java_extract_img.txt`: creating a Java solution (from a screenshot or pasted code in any language).
  - `prompt_python_extract_img.txt`: creating a Python solution (from a screenshot or pasted code in any language).
  - `prompt_java_wrong_attempt.txt`: turning one of my own wrong attempts into a Java file that keeps the attempt unchanged and shows why it fails. These go in `<topic>_java/my_wrong_attempts/` as `Lc<num>_<PascalCaseName>_WrongAttempt<n>.java`, numbered from 1 (tree problems put the search and style first: `..._BFS_Iterative_WrongAttempt1.java`).
  - `debug_direct_prompt.txt`: the terse bug-review style to use when asked to find a bug.
- `archive_prompt/` holds dated snapshots of older prompt versions (`...YYMMDD.txt`). Don't edit or follow them.
- `z_test_file/`, `basic_python_ops/`, `z_claude_suggestions/` are personal scratch folders.

## Writing a new solution

When asked to create a solution file, read the matching prompt in `prompts/` and follow it fully. It covers comments, log format, test layout and file structure. The rules that matter most across the repo:

- **Never change the original algorithm.** Translate, comment and add prints only. Don't "fix" quirks: keep the code as it is and add an `Original-code quirk:` comment that explains why it still works and writes out the usual interview form as code.
- **Every file is self-contained.** Never import from another file in this repo, even when an identical helper exists elsewhere: copy it in. Standard-library imports only.
- **Java files** have one top-level `public class <FileName>`, with `Solution`, node classes and helpers nested as `static` members (every file has a `Solution`, so nesting avoids duplicate-class clashes in a folder). The first line is `// Run: java <FileName>.java`.
- **Print-only loops** (e.g. the `indexedView` index-labelled array view) go in private print-only helpers, never inside the solution method. Print-only code must never feed back into the solution logic.
- **Java code follows Java naming conventions**: camelCase for variables, parameters, fields and methods; PascalCase for classes, interfaces, enums and records; UPPER_SNAKE_CASE only for `static final` constants; never lower snake_case, no matter how the original writes the name (`max_val`, `maxval` → `maxVal`). The outer public class keeps the `Lc<num>_<PascalCaseName>` file-name form.
- **Python code follows Python conventions (PEP 8)**: snake_case for variables, parameters, functions and methods; PascalCase for classes; UPPER_SNAKE_CASE only for module-level constants; never camelCase, even when the original (Java or Python) uses it (`maxVal`, `maxval` → `max_val`). This also covers the Python shown inside Java files (`// Python:` comments and the Python block). Short names such as `l`, `r`, `res` are kept. The exception is the LeetCode signature: method and parameter names of `Solution` (and design-problem classes) stay exactly as in LeetCode's Python template (`checkInclusion`, `numCourses`).
- When one file is a translation of the other (Java of Python, or Python of Java), match it line for line and keep the original variable names, converted to the target language's case (`time_to_target` ↔ `timeToTarget`, `s1Count` ↔ `s1_count`). Comments that show the original code (`// Python:`, `# Java:`) and the block comment / docstring holding the other language use that language's case.

## Updating the prompts

When the user asks for a rule change, update both `prompts/prompt_java_extract_img.txt` and `prompts/prompt_python_extract_img.txt` where the rule applies to both languages. Existing solution files are not regenerated automatically; change them only when asked.
