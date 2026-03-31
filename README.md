# Mini C Compiler

A clean, modular Java implementation of a Mini C Compiler that performs lexical analysis, syntax checking, and symbol table management.

## Quick Start

### Compile the Project
```bash
javac -d bin src/main/java/com/minicompiler/*.java
```

### Run the Compiler
```bash
# File-based analysis
java -cp bin com.minicompiler.MainCompiler examples/test_program.c

# Interactive mode
java -cp bin com.minicompiler.InteractiveCompiler
```

## Project Structure
```
├── src/main/java/com/minicompiler/    # Source code
├── examples/                           # Test C files
├── docs/                              # Documentation
├── bin/                               # Compiled classes
└── README.md                          # This file
```

## Features

- ✅ **Lexical Analysis**: Complete C tokenization
- ✅ **Syntax Checking**: Variable analysis, loop analysis, function analysis
- ✅ **Error Detection**: Undeclared variables, unused variables, infinite loops
- ✅ **Interactive Mode**: Real-time code analysis
- ✅ **Symbol Table**: Variable tracking with scope management

## Documentation

- **[Complete Documentation](docs/README_Mini_C_Compiler.md)** - Detailed feature list and usage
- **[Examples](examples/)** - Test files demonstrating compiler capabilities

## Test Files

- `examples/clean_test.c` - Basic functionality test
- `examples/test_program.c` - Comprehensive test with errors
- `examples/loop_test.c` - Loop analysis demonstration
- `examples/simple_loop_test.c` - Simple loop examples

## Usage Examples

### Interactive Mode
```bash
java -cp bin com.minicompiler.InteractiveCompiler
```
Then type your C code line by line and type `END` to analyze.

### File Analysis
```bash
java -cp bin com.minicompiler.MainCompiler examples/your_file.c
```

Perfect for college compiler design projects and learning C language analysis!
