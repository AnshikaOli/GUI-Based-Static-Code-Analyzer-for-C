# Test Examples

This directory contains C test files to demonstrate the Mini C Compiler capabilities.

## Test Files

### `clean_test.c`
**Purpose**: Basic functionality demonstration
**Features**:
- Variable declarations and usage
- Standard library function calls (printf)
- Undeclared variable error detection
- Unused variable warnings

### `test_program.c`
**Purpose**: Comprehensive error detection
**Features**:
- Multiple variable declarations
- Undeclared variable errors
- Standard library function handling
- Control structure analysis
- Unused variable detection

### `loop_test.c`
**Purpose**: Loop and complexity analysis
**Features**:
- Infinite loop detection
- Nested loop depth calculation
- Break/continue statement analysis
- Deep nesting warnings

### `simple_loop_test.c`
**Purpose**: Simple loop examples
**Features**:
- Basic infinite loop patterns
- Nested loop demonstration
- True literal detection

## Running Tests

### Compile and Run All Tests
```bash
# Compile the compiler
javac -d bin src/main/java/com/minicompiler/*.java

# Test each file
java -cp bin com.minicompiler.MainCompiler examples/clean_test.c
java -cp bin com.minicompiler.MainCompiler examples/test_program.c
java -cp bin com.minicompiler.MainCompiler examples/loop_test.c
java -cp bin com.minicompiler.MainCompiler examples/simple_loop_test.c
```

### Expected Results

Each test file demonstrates different aspects of the compiler:

1. **clean_test.c** - Should show 1 syntax error (undeclared variable)
2. **test_program.c** - Should show multiple syntax errors and warnings
3. **loop_test.c** - Should show loop analysis with infinite loop warnings
4. **simple_loop_test.c** - Should show basic infinite loop detection

## Creating Your Own Tests

Create new `.c` files in this directory and test them with:

```bash
java -cp bin com.minicompiler.MainCompiler examples/your_test.c
```

Good test cases include:
- Undeclared variables
- Unused variables
- Infinite loops
- Deep loop nesting
- Function declarations
- Control structures
