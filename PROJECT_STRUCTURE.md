# Project Structure

```
windsurf-project-2/
├── README.md                           # Main project README
├── PROJECT_STRUCTURE.md                # This file
├── src/                                # Source code directory
│   └── main/java/com/minicompiler/     # Java packages
│       ├── Token.java                  # Token definitions
│       ├── Lexer.java                  # Lexical analyzer
│       ├── SymbolTable.java            # Symbol table management
│       ├── Parser.java                  # Syntax analyzer
│       ├── MainCompiler.java           # File-based compiler
│       └── InteractiveCompiler.java     # Interactive mode
├── examples/                           # Test C files
│   ├── README.md                       # Test file descriptions
│   ├── clean_test.c                    # Basic functionality test
│   ├── test_program.c                  # Comprehensive test
│   ├── loop_test.c                     # Loop analysis test
│   └── simple_loop_test.c              # Simple loop examples
├── docs/                               # Documentation
│   └── README_Mini_C_Compiler.md       # Complete documentation
└── bin/                                # Compiled Java classes
```

## Directory Purposes

### **Root Directory**
- `README.md` - Quick start guide and project overview
- `PROJECT_STRUCTURE.md` - This structure documentation

### **src/** - Source Code
Contains all Java source files organized in packages:
- **Core Components**: Token, Lexer, Parser, SymbolTable
- **Main Applications**: MainCompiler (file-based), InteractiveCompiler (interactive)

### **examples/** - Test Files
C source files for testing and demonstration:
- **Basic Tests**: Simple functionality verification
- **Advanced Tests**: Complex scenarios and edge cases
- **Loop Tests**: Specific loop analysis features

### **docs/** - Documentation
Complete project documentation:
- Feature descriptions
- Usage instructions
- Technical details

### **bin/** - Compiled Code
Generated Java class files (created during compilation)

## File Organization Logic

### **Why This Structure?**

1. **Separation of Concerns**
   - Source code separate from documentation
   - Test files organized separately
   - Clear distinction between different file types

2. **Easy Navigation**
   - Logical grouping of related files
   - Clear directory names
   - README files in each major directory

3. **Professional Layout**
   - Standard Java project structure
   - Common open-source project organization
   - Easy for new users to understand

4. **Maintainability**
   - Easy to add new test files
   - Simple to update documentation
   - Clear where to make changes

## Usage Commands

### **From Root Directory**
```bash
# Compile
javac -d bin src/main/java/com/minicompiler/*.java

# Run tests
java -cp bin com.minicompiler.MainCompiler examples/clean_test.c
java -cp bin com.minicompiler.MainCompiler examples/test_program.c
java -cp bin com.minicompiler.MainCompiler examples/loop_test.c
java -cp bin com.minicompiler.MainCompiler examples/simple_loop_test.c

# Interactive mode
java -cp bin com.minicompiler.InteractiveCompiler
```

This structure follows standard Java project conventions and makes the project easy to navigate and maintain.
