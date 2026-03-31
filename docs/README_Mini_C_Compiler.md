# Mini C Compiler / Syntax Checker

A clean, modular Java implementation of a Mini C Compiler that performs lexical analysis, syntax checking, and symbol table management.

## Features

### ✅ **Implemented Features**

1. **Lexical Analysis**
   - Tokenizes C source code into identifiers, keywords, operators, numbers, and symbols
   - Handles string literals and character literals
   - Supports escape sequences
   - Line and column tracking for error reporting

2. **Preprocessor Directive Handling**
   - Ignores preprocessor directives: `#include <stdio.h>`, `#define`, etc.

3. **Standard Library Function Support**
   - Recognizes and ignores standard library functions: `printf`, `scanf`, `strlen`, `strcpy`, etc.
   - Prevents false positive undeclared variable errors

4. **Comment Handling**
   - Single-line comments: `// comment`
   - Multi-line comments: `/* comment */`

5. **String Literal Handling**
   - Ignores identifiers inside string literals: `printf("Enter a number:");`

6. **C Keyword Recognition**
   - Properly identifies C keywords: `int`, `char`, `float`, `double`, `if`, `else`, `for`, `while`, `return`, `void`, etc.
   - Does not treat keywords as undeclared variables

7. **Symbol Table Management**
   - Tracks declared variables with scope information
   - Detects variable redeclarations
   - Identifies unused variables

8. **Error Detection**
   - **Undeclared Variables**: Detects variables used before declaration
   - **Syntax Errors**: Basic syntax checking for braces, semicolons, and declarations
   - **Unused Variables**: Warns about declared but unused variables

9. **Brace Matching**
   - Validates matching of opening and closing braces `{ }`
   - Reports unmatched braces with line numbers

## Project Structure

```
src/main/java/com/minicompiler/
├── Token.java              # Token representation and types
├── Lexer.java              # Lexical analyzer (tokenizer)
├── SymbolTable.java        # Symbol table for variable tracking
├── Parser.java              # Syntax analyzer and error detection
└── MainCompiler.java        # Main entry point and coordination
```

## Usage

### **Compile the Project**
```bash
javac -d bin src/main/java/com/minicompiler/*.java
```

### **Run the Compiler**
```bash
java -cp bin com.minicompiler.MainCompiler <source_file.c>
```

### **Example**
```bash
java -cp bin com.minicompiler.MainCompiler test_program.c
```

## Sample Output

### **Input C File:**
```c
#include <stdio.h>

int main() {
    int x = 10;
    int y = 20;
    int z;
    float result;
    
    // Test variable usage
    z = x + y;
    result = z * 2.5;
    
    // Test standard library function (should be ignored)
    printf("Hello World\n");
    
    // Test undeclared variable (should produce error)
    undeclared_var = 5;
    
    // Test unused variable (should produce warning)
    int unused_var = 100;
    
    return 0;
}
```

### **Compiler Output:**
```
=== MINI C COMPILER ===
Starting compilation...

1. LEXICAL ANALYSIS
-------------------
Lexical analysis completed successfully!
Total tokens: 93

First 20 tokens:
  Token[NEWLINE, '\n', line=1, col=19]
  Token[INT, 'int', line=5, col=1]
  Token[IDENTIFIER, 'main', line=5, col=5]
  Token[LPAREN, '(', line=5, col=9]
  Token[RPAREN, ')', line=5, col=10]
  Token[LBRACE, '{', line=5, col=12]
  ...

2. SYNTAX ANALYSIS
-------------------
WARNING: Unused variable 'unused_var' declared at line 49
Syntax analysis completed!

3. COMPILATION RESULTS
======================
SYNTAX ERRORS (1):
  1. Error at line 33: Undeclared variable 'undeclared_var'

4. SYMBOL TABLE
===============
=== SYMBOL TABLE ===
Current scope level: 1

Scope 0:
  Symbol[name='x', type='int', line=7, col=9, scope=1, used=true]
  Symbol[name='y', type='int', line=9, col=9, scope=1, used=true]
  Symbol[name='z', type='int', line=11, col=9, scope=1, used=true]
  Symbol[name='result', type='float', line=13, col=11, scope=1, used=true]
  Symbol[name='unused_var', type='int', line=49, col=9, scope=1, used=false]
==================

5. SUMMARY
==========
Total tokens processed: 93
Syntax errors: 1
Warnings: 0
Declared variables: 5

Compilation failed due to 1 syntax error(s).
```

## Key Features Demonstrated

### ✅ **Correctly Ignores:**
- Preprocessor directives (`#include <stdio.h>`)
- Standard library functions (`printf`)
- String literals (`"Hello World"`)
- Comments (`// comment`, `/* comment */`)

### ✅ **Correctly Detects:**
- C keywords (not treated as variables)
- Variable declarations and usage
- Undeclared variables
- Unused variables
- Function declarations

### ✅ **Provides:**
- Detailed error messages with line numbers
- Complete symbol table with scope information
- Token breakdown for debugging
- Summary statistics

## Supported C Constructs

### **Variable Declarations**
```c
int x = 10;
float y = 3.14;
char c = 'a';
double d;
```

### **Functions**
```c
int main() { ... }
void helper() { ... }
```

### **Control Structures**
```c
if (condition) { ... }
while (condition) { ... }
for (int i = 0; i < 10; i++) { ... }
```

### **Expressions**
```c
x = y + z * 2;
result = func(arg1, arg2);
```

## Error Detection Capabilities

1. **Undeclared Variables**
   - Reports variables used before declaration
   - Provides line and column information

2. **Unused Variables**
   - Warns about variables declared but never used
   - Helps identify dead code

3. **Syntax Errors**
   - Missing semicolons
   - Unmatched braces
   - Invalid declarations

4. **Scope Management**
   - Proper variable scope tracking
   - Nested scope support

## Educational Value

This Mini C Compiler is perfect for:
- **College Compiler Design Courses**
- **Understanding Lexical Analysis**
- **Learning Syntax Parsing**
- **Symbol Table Implementation**
- **Error Detection and Reporting**

## Technical Implementation

### **Lexer (Tokenization)**
- Character-by-character analysis
- Regular expression-based token recognition
- Proper handling of escape sequences
- Line/column tracking

### **Parser (Syntax Analysis)**
- Recursive descent parsing
- Function declaration detection
- Variable declaration parsing
- Expression analysis for variable usage

### **Symbol Table**
- Stack-based scope management
- Variable tracking with metadata
- Usage analysis for unused variable detection

## Future Enhancements

Potential areas for extension:
- Type checking
- More complex expression parsing
- Function parameter validation
- Array declaration support
- Pointer handling
- Preprocessor macro expansion

## Requirements

- **Java 8 or higher**
- **Command line interface**
- **Text editor for C source files**

## Installation and Setup

1. Clone or download the project
2. Navigate to the project directory
3. Compile the Java files
4. Run the compiler with C source files

This Mini C Compiler provides a solid foundation for understanding compiler construction while being clean, modular, and well-documented.
