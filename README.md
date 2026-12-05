# MyLang → Java Compiler

MyLang is a small custom programming language with its own syntax. This compiler translates MyLang source code into executable Java code.

The project is organized into separate files so that each compiler stage can be developed independently.

## Project Files

| File | Responsibility |
|---|---|
| `Program.java` | Main entry point and shared definitions, including tokens and AST structures |
| `lexer.java` | Reads source code and converts it into tokens |
| `parser.java` | Parses tokens and builds the Abstract Syntax Tree (AST) |
| `semantice_analyzer.java` | Checks variable declarations and usage |
| `CodeGenerator.java` | Converts the AST into Java source code |
| `example.lang` | Example program written in MyLang |
| `README.md` | Project documentation |

## Compiler Architecture

The compiler processes a MyLang program through four main stages:

```text
MyLang Source Code
        |
        v
      Lexer
        |
        v
      Tokens
        |
        v
      Parser
        |
        v
       AST
        |
        v
 Semantic Analyzer
        |
        v
   Code Generator
        |
        v
    Java Source
```

### Compiler Stages

#### 1. Lexer

The lexer reads the source code character by character and converts keywords, identifiers, numbers, operators, and other symbols into tokens.

Examples of token types:

- `ID`
- `NUMBER`
- `STRING`
- `IS`
- `PRINT`
- `IF`
- `ELSE`
- `WHILE`
- `INDENT`
- `DEDENT`

#### 2. Parser

The parser receives the tokens, checks that they follow the language grammar, and builds an AST representing the program.

#### 3. Semantic Analyzer

The semantic analyzer checks the meaning and validity of the program. Current checks include:

- A variable must be declared before it is used.
- A variable cannot be declared more than once.
- An assignment target must refer to a declared variable.

#### 4. Code Generator

The code generator receives the AST and converts its statements and expressions into Java code, including conditionals, loops, assignments, and output statements.

## MyLang Syntax

| Operation | Syntax |
|---|---|
| Declare a variable | `x is 10` |
| Assign a new value | `x = x + 1` |
| Print a value | `say x + 1` |
| Conditional statement | `when x > 5:` |
| Else branch | `otherwise:` |
| Loop | `loop x > 0:` |
| Comment | `# comment` |

### Supported Operators

**Arithmetic operators**

```text
+   Addition
-   Subtraction
*   Multiplication
/   Division
```

Parentheses can be used to group expressions:

```text
result is (10 + 5) * 2
```

**Comparison operators**

```text
==   Equal
!=   Not equal
<    Less than
<=   Less than or equal to
>    Greater than
>=   Greater than or equal to
```

## Language Rules

1. Each statement ends at the end of its line. MyLang statements do not use semicolons (`;`).
2. Declare variables using `is`.
3. Assign a new value to an existing variable using `=`.
4. A variable cannot be declared more than once.
5. Put `:` after `when`, `otherwise`, and `loop` headers.
6. Write the body of a conditional or loop on the following lines, using indentation.
7. `otherwise` must be aligned with its matching `when`.
8. Comments start with `#`.
9. The current implementation supports integer literals.

## Example Program

```python
n is 5
total is 0
i is 1

loop i <= n:
    total = total + i
    i = i + 1

say total

when total > 10:
    say 1
otherwise:
    say 0
```

**Output**

```text
15
1
```

## Project Setup

Keep the five Java source files in the same directory and, unless the implementation is changed to use packages, in the same Java package.

```text
MyLang/
│
├── Program.java
├── lexer.java
├── parser.java
├── semantice_analyzer.java
├── CodeGenerator.java
│
├── example.lang
└── README.md
```

## How to Compile and Run

You need a Java Development Kit (JDK).

Check that Java and the Java compiler are installed:

```bash
javac -version
java -version
```

### 1. Compile the Compiler

Open a terminal in the project directory and run:

```bash
javac Program.java lexer.java parser.java semantice_analyzer.java CodeGenerator.java
```

This compiles the five Java source files.

### 2. Generate Java Source Code

```bash
java Program example.lang > generated.java
```

This runs the MyLang compiler and writes the generated Java source to `generated.java`.

### 3. Compile the Generated Java Code

```bash
javac generated.java
```

### 4. Run the Generated Program

```bash
java GeneratedProgram
```

## Common Errors

| Error message | Meaning |
|---|---|
| `Lexical error ... unexpected character` | The source contains an unsupported character |
| `Lexical error ... inconsistent indentation` | The indentation levels are inconsistent |
| `Parser error ... expected ':'` | A required `:` is missing after a conditional or loop header |
| `Parser error ... expected an indented block` | The body of a conditional or loop is not indented |
| `Semantic error: variable 'x' is not declared` | A variable is used before it has been declared |
| `Semantic error: variable 'x' is declared twice` | The same variable is declared more than once |

## Current Limitations

This is an early version of MyLang. Several language features are not implemented yet:

- Functions are not supported.
- Arrays and objects are not supported.
- Variable declarations generated by the current code generator use the Java type `int`.
- String literals can be used in expressions and printed, but declaring String variables is not currently supported.
- Boolean variables and logical operators are not supported.
- Unary operators such as `-x` are not supported.
- Variable scope and declarations inside nested blocks have not been fully developed.

## Possible Future Improvements

1. Add data types such as `int`, `string`, and `boolean`.
2. Add logical operators such as `and`, `or`, and `not`.
3. Improve the semantic analyzer with scope management.
4. Add functions, parameters, and return values.
5. Add arrays.
6. Improve error handling and diagnostic messages.
7. Extend the code generator to support additional data types.

---

**MyLang Compiler**  
A custom programming language that compiles into Java.
