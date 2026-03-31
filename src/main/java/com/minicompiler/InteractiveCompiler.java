package com.minicompiler;

import java.util.Scanner;
import java.util.List;

/**
 * Interactive Mini C Compiler
 * Takes C code input directly from user and provides real-time analysis
 */
public class InteractiveCompiler {
    private static final Scanner scanner = new Scanner(System.in);
    
    public static void main(String[] args) {
        System.out.println("============================================================");
        System.out.println("          INTERACTIVE MINI C COMPILER");
        System.out.println("          Type your C code and get instant analysis!");
        System.out.println("============================================================");
        System.out.println();
        
        while (true) {
            System.out.println("Enter your C code (or type 'exit' to quit, 'help' for commands):");
            System.out.println();
            
            StringBuilder codeBuilder = new StringBuilder();
            System.out.print(">>> ");
            
            // Read multi-line input until user enters "END" on a new line
            String line;
            while (!(line = scanner.nextLine()).trim().equals("END")) {
                if (line.trim().equalsIgnoreCase("exit")) {
                    System.out.println("Goodbye!");
                    return;
                } else if (line.trim().equalsIgnoreCase("help")) {
                    showHelp();
                    System.out.print(">>> ");
                    continue;
                } else if (line.trim().equalsIgnoreCase("clear")) {
                    codeBuilder = new StringBuilder();
                    System.out.println("Code cleared. Start fresh!");
                    System.out.print(">>> ");
                    continue;
                } else if (line.trim().equalsIgnoreCase("run")) {
                    if (codeBuilder.length() > 0) {
                        analyzeCode(codeBuilder.toString());
                    } else {
                        System.out.println("No code entered. Please enter some C code first.");
                    }
                    System.out.print(">>> ");
                    continue;
                }
                
                codeBuilder.append(line).append("\n");
                System.out.print(">>> ");
            }
            
            String code = codeBuilder.toString().trim();
            
            if (code.isEmpty()) {
                System.out.println("No code entered. Please enter some C code.");
                continue;
            }
            
            System.out.println();
            System.out.println("Analyzing your code...");
            System.out.println();
            
            // Analyze the code
            analyzeCode(code);
            
            System.out.println();
            System.out.println("----------------------------------------------------------------------");
            System.out.println();
        }
    }
    
    private static void showHelp() {
        System.out.println();
        System.out.println("HELP - How to use the Interactive Mini C Compiler:");
        System.out.println();
        System.out.println("USAGE:");
        System.out.println("   1. Type your C code line by line");
        System.out.println("   2. Type 'END' on a new line to finish and analyze");
        System.out.println("   3. View the analysis results");
        System.out.println();
        System.out.println("COMMANDS:");
        System.out.println("   • help  - Show this help message");
        System.out.println("   • clear - Clear current code and start over");
        System.out.println("   • run   - Analyze current code without typing 'END'");
        System.out.println("   • exit  - Exit the compiler");
        System.out.println("   • END   - Finish code input and run analysis");
        System.out.println();
        System.out.println("FEATURES:");
        System.out.println("   • Detects undeclared variables");
        System.out.println("   • Identifies unused variables");
        System.out.println("   • Checks for syntax errors");
        System.out.println("   • Ignores standard library functions (printf, scanf, etc.)");
        System.out.println("   • Handles preprocessor directives (#include)");
        System.out.println("   • Builds symbol table with scope information");
        System.out.println();
        System.out.println("EXAMPLE:");
        System.out.println("   >>> #include <stdio.h>");
        System.out.println("   >>> int main() {");
        System.out.println("   >>>     int x = 5;");
        System.out.println("   >>>     printf(\"Hello\");");
        System.out.println("   >>>     undeclared_var = 10;  // This will show error");
        System.out.println("   >>>     return 0;");
        System.out.println("   >>> }");
        System.out.println("   >>> END");
        System.out.println();
    }
    
    private static void analyzeCode(String code) {
        try {
            // Create and run the compiler
            MainCompiler compiler = new MainCompiler(code);
            
            // Perform analysis
            Lexer lexer = new Lexer(code);
            List<Token> tokens = lexer.tokenize();
            
            Parser parser = new Parser(tokens);
            parser.parse();
            
            // Display results
            displayResults(tokens, parser);
            
        } catch (Exception e) {
            System.out.println("Error during analysis: " + e.getMessage());
        }
    }
    
    private static void displayResults(List<Token> tokens, Parser parser) {
        System.out.println("=== ANALYSIS RESULTS ===");
        System.out.println();
        
        // Token summary
        System.out.println("1. LEXICAL ANALYSIS");
        System.out.println("-------------------");
        System.out.println("Total tokens: " + tokens.size());
        
        // Show first few tokens
        System.out.println("\nFirst 15 tokens:");
        for (int i = 0; i < Math.min(tokens.size(), 15); i++) {
            Token token = tokens.get(i);
            System.out.println("  " + token);
        }
        
        if (tokens.size() > 15) {
            System.out.println("  ... and " + (tokens.size() - 15) + " more tokens");
        }
        System.out.println();
        
        // Syntax analysis results
        System.out.println("2. SYNTAX ANALYSIS");
        System.out.println("-------------------");
        
        List<String> errors = parser.getErrors();
        List<String> warnings = parser.getWarnings();
        
        if (errors.isEmpty()) {
            System.out.println("No syntax errors found!");
        } else {
            System.out.println("SYNTAX ERRORS (" + errors.size() + "):");
            for (int i = 0; i < errors.size(); i++) {
                System.out.println("  " + (i + 1) + ". " + errors.get(i));
            }
        }
        
        if (!warnings.isEmpty()) {
            System.out.println("\nWARNINGS (" + warnings.size() + "):");
            for (int i = 0; i < warnings.size(); i++) {
                System.out.println("  " + (i + 1) + ". " + warnings.get(i));
            }
        }
        System.out.println();
        
        // Symbol table
        System.out.println("3. SYMBOL TABLE");
        System.out.println("===============");
        SymbolTable symbolTable = parser.getSymbolTable();
        List<SymbolTable.Symbol> allSymbols = symbolTable.getAllSymbols();
        
        if (allSymbols.isEmpty()) {
            System.out.println("No variables declared.");
        } else {
            System.out.println("Declared variables (" + allSymbols.size() + "):");
            for (SymbolTable.Symbol symbol : allSymbols) {
                String status = symbol.isUsed() ? "Used" : "Unused";
                System.out.println("  • " + symbol.getName() + " (" + symbol.getType() + 
                                 ") - Line " + symbol.getLine() + " - " + status);
            }
        }
        System.out.println();
        
        // Summary
        System.out.println("4. SUMMARY");
        System.out.println("==========");
        System.out.println("Total tokens: " + tokens.size());
        System.out.println("Syntax errors: " + errors.size());
        System.out.println("Warnings: " + warnings.size());
        System.out.println("Declared variables: " + allSymbols.size());
        
        // Compilation status
        if (errors.isEmpty()) {
            System.out.println("\nCOMPILATION SUCCESSFUL!");
            System.out.println("Your C code is syntactically correct.");
        } else {
            System.out.println("\nCOMPILATION FAILED!");
            System.out.println("Fix " + errors.size() + " syntax error(s) to compile successfully.");
        }
        
        // Recommendations
        if (!warnings.isEmpty()) {
            System.out.println("\nRECOMMENDATIONS:");
            for (String warning : warnings) {
                if (warning.contains("Unused variable")) {
                    System.out.println("• " + warning);
                }
            }
        }
        
        System.out.println("========================");
    }
}
