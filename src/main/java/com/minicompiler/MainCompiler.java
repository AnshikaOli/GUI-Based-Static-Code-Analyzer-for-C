package com.minicompiler;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

/**
 * Main Compiler class.
 * Coordinates lexical analysis, parsing, and error reporting.
 */
public class MainCompiler {
    private String sourceCode;
    private List<Token> tokens;
    private Parser parser;
    
    public MainCompiler(String sourceCode) {
        this.sourceCode = sourceCode;
    }
    
    /**
     * Compiles the source code and performs all analysis
     */
    public void compile() {
        System.out.println("=== MINI C COMPILER ===");
        System.out.println("Starting compilation...\n");
        
        // Step 1: Lexical Analysis
        System.out.println("1. LEXICAL ANALYSIS");
        System.out.println("-------------------");
        performLexicalAnalysis();
        
        // Step 2: Parsing and Syntax Analysis
        System.out.println("\n2. SYNTAX ANALYSIS");
        System.out.println("-------------------");
        performSyntaxAnalysis();
        
        // Step 3: Display Results
        displayResults();
    }
    
    /**
     * Performs lexical analysis
     */
    private void performLexicalAnalysis() {
        try {
            Lexer lexer = new Lexer(sourceCode);
            tokens = lexer.tokenize();
            
            System.out.println("Lexical analysis completed successfully!");
            System.out.println("Total tokens: " + tokens.size());
            
            // Display first few tokens for verification
            System.out.println("\nFirst 20 tokens:");
            for (int i = 0; i < Math.min(tokens.size(), 20); i++) {
                Token token = tokens.get(i);
                System.out.println("  " + token);
            }
            
            if (tokens.size() > 20) {
                System.out.println("  ... and " + (tokens.size() - 20) + " more tokens");
            }
            
        } catch (Exception e) {
            System.out.println("Lexical analysis failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Performs syntax analysis and builds symbol table
     */
    private void performSyntaxAnalysis() {
        if (tokens == null || tokens.isEmpty()) {
            System.out.println("No tokens to parse. Lexical analysis may have failed.");
            return;
        }
        
        try {
            parser = new Parser(tokens);
            parser.parse();
            
            System.out.println("Syntax analysis completed!");
            
        } catch (Exception e) {
            System.out.println("Syntax analysis failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Displays compilation results
     */
    private void displayResults() {
        if (parser == null) {
            System.out.println("Parser not initialized. Cannot display results.");
            return;
        }
        
        System.out.println("\n3. COMPILATION RESULTS");
        System.out.println("======================");
        
        // Display errors
        List<String> errors = parser.getErrors();
        if (errors.isEmpty()) {
            System.out.println("No syntax errors found!");
        } else {
            System.out.println("SYNTAX ERRORS (" + errors.size() + "):");
            for (int i = 0; i < errors.size(); i++) {
                System.out.println("  " + (i + 1) + ". " + errors.get(i));
            }
        }
        
        // Display warnings
        List<String> warnings = parser.getWarnings();
        if (!warnings.isEmpty()) {
            System.out.println("\nWARNINGS (" + warnings.size() + "):");
            for (int i = 0; i < warnings.size(); i++) {
                System.out.println("  " + (i + 1) + ". " + warnings.get(i));
            }
        }
        
        // Display symbol table
        System.out.println("\n4. SYMBOL TABLE");
        System.out.println("===============");
        SymbolTable symbolTable = parser.getSymbolTable();
        symbolTable.printSymbolTable();
        
        // Display loop analysis
        System.out.println("\n5. LOOP & COMPLEXITY ANALYSIS");
        System.out.println("=============================");
        List<String> loopAnalysis = parser.getLoopAnalysis();
        for (String analysis : loopAnalysis) {
            System.out.println(analysis);
        }
        
        // Display summary
        System.out.println("\n6. SUMMARY");
        System.out.println("==========");
        System.out.println("Total tokens processed: " + (tokens != null ? tokens.size() : 0));
        System.out.println("Syntax errors: " + errors.size());
        System.out.println("Warnings: " + warnings.size());
        System.out.println("Declared variables: " + symbolTable.getAllSymbols().size());
        
        if (errors.isEmpty()) {
            System.out.println("\nCompilation successful! Your C code is syntactically correct.");
        } else {
            System.out.println("\nCompilation failed due to " + errors.size() + " syntax error(s).");
        }
    }
    
    /**
     * Reads source code from a file
     */
    public static String readSourceFile(String filename) {
        try {
            return new String(Files.readAllBytes(Paths.get(filename)));
        } catch (IOException e) {
            System.err.println("Error reading file '" + filename + "': " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Main method - entry point for the compiler
     */
    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Usage: java MainCompiler <source_file.c>");
            System.out.println("Example: java MainCompiler program.c");
            return;
        }
        
        String filename = args[0];
        String sourceCode = readSourceFile(filename);
        
        if (sourceCode == null) {
            System.err.println("Failed to read source file: " + filename);
            return;
        }
        
        MainCompiler compiler = new MainCompiler(sourceCode);
        compiler.compile();
    }
}
