package com.minicompiler;

import java.util.*;

/**
 * Parser for C language.
 * Performs syntax checking and builds symbol table.
 * Detects syntax errors and undeclared variables.
 */
public class Parser {
    private List<Token> tokens;
    private int current = 0;
    private SymbolTable symbolTable;
    private List<String> errors;
    private List<String> warnings;
    
    // For brace matching
    private Stack<Integer> braceStack;
    
    // For loop analysis
    private int loopDepth = 0;
    private List<LoopInfo> loops = new ArrayList<>();
    
    /**
     * Represents information about a loop for analysis
     */
    private static class LoopInfo {
        String type; // "while", "for", "do"
        int line;
        int depth;
        boolean isInfinite;
        boolean hasBreak;
        boolean hasReturn;
        
        LoopInfo(String type, int line, int depth) {
            this.type = type;
            this.line = line;
            this.depth = depth;
            this.isInfinite = false;
            this.hasBreak = false;
            this.hasReturn = false;
        }
    }
    
    public Parser(List<Token> tokens) {
        this.tokens = tokens;
        this.symbolTable = new SymbolTable();
        this.errors = new ArrayList<>();
        this.warnings = new ArrayList<>();
        this.braceStack = new Stack<>();
    }
    
    /**
     * Parses the token list and performs syntax checking
     */
    public void parse() {
        while (!isAtEnd() && !check(Token.TokenType.EOF)) {
            try {
                // Skip newlines
                if (check(Token.TokenType.NEWLINE)) {
                    advance();
                    continue;
                }
                
                // Handle preprocessor directives (already skipped by lexer, but just in case)
                if (check(Token.TokenType.UNKNOWN) && peek().getValue().startsWith("#")) {
                    advance();
                    continue;
                }
                
                // Check for function declaration: type identifier ( ... ) { ... }
                if (isFunctionDeclaration()) {
                    parseFunctionDeclaration();
                } else if (isDeclarationStart()) {
                    parseDeclaration();
                } else if (isStatementStart()) {
                    parseStatement();
                } else {
                    // Unknown construct
                    errors.add("Syntax error at line " + peek().getLine() + 
                              ": Unexpected token '" + peek().getValue() + "'");
                    advance();
                }
            } catch (Exception e) {
                errors.add("Parse error at line " + peek().getLine() + ": " + e.getMessage());
                synchronize(); // Skip to next semicolon or brace
            }
        }
        
        // Check for unmatched braces
        while (!braceStack.isEmpty()) {
            int line = braceStack.pop();
            errors.add("Syntax error: Unmatched opening brace '{' at line " + line);
        }
        
        // Check for unused variables
        List<SymbolTable.Symbol> unusedVars = symbolTable.getUnusedVariables();
        for (SymbolTable.Symbol var : unusedVars) {
            warnings.add("Unused variable '" + var.getName() + "' declared at line " + var.getLine());
        }
    }
    
    /**
     * Parses function declarations
     */
    private void parseFunctionDeclaration() {
        Token typeToken = advance(); // Return type
        String returnType = typeToken.getValue();
        
        if (!check(Token.TokenType.IDENTIFIER)) {
            errors.add("Syntax error at line " + peek().getLine() + ": Expected function name");
            return;
        }
        
        Token nameToken = advance(); // Function name
        String functionName = nameToken.getValue();
        
        // Skip standard library functions
        if (Lexer.isStandardFunction(functionName)) {
            // Skip the entire function declaration
            skipUntilSemicolonOrBrace();
            return;
        }
        
        if (!check(Token.TokenType.LPAREN)) {
            errors.add("Syntax error at line " + peek().getLine() + ": Expected '(' after function name");
            return;
        }
        advance(); // Skip '('
        
        // Skip parameters (simplified)
        while (!check(Token.TokenType.RPAREN) && !isAtEnd()) {
            advance();
        }
        
        if (!check(Token.TokenType.RPAREN)) {
            errors.add("Syntax error at line " + peek().getLine() + ": Expected ')' after function parameters");
            return;
        }
        advance(); // Skip ')'
        
        // Parse function body
        if (check(Token.TokenType.LBRACE)) {
            parseCompoundStatement();
        } else if (check(Token.TokenType.SEMICOLON)) {
            // Function prototype
            advance(); // Skip ';'
        }
    }
    
    /**
     * Checks if the current tokens form a function declaration
     */
    private boolean isFunctionDeclaration() {
        int savedCurrent = current;
        
        // Check for return type
        if (!isDeclarationStart()) {
            current = savedCurrent;
            return false;
        }
        advance(); // Skip type
        
        // Check for identifier
        if (!check(Token.TokenType.IDENTIFIER)) {
            current = savedCurrent;
            return false;
        }
        advance(); // Skip identifier
        
        // Check for opening parenthesis
        if (!check(Token.TokenType.LPAREN)) {
            current = savedCurrent;
            return false;
        }
        
        current = savedCurrent;
        return true;
    }
    
    /**
     * Skips tokens until semicolon or opening brace
     */
    private void skipUntilSemicolonOrBrace() {
        while (!isAtEnd() && !check(Token.TokenType.SEMICOLON) && !check(Token.TokenType.LBRACE)) {
            advance();
        }
        if (check(Token.TokenType.SEMICOLON) || check(Token.TokenType.LBRACE)) {
            advance();
        }
    }
    
    /**
     * Parses variable declarations
     */
    private void parseDeclaration() {
        Token typeToken = advance(); // Type token (int, char, etc.)
        String type = typeToken.getValue();
        
        // Parse multiple declarators
        do {
            if (!check(Token.TokenType.IDENTIFIER)) {
                errors.add("Syntax error at line " + peek().getLine() + 
                          ": Expected identifier after type '" + type + "'");
                return;
            }
            
            Token identifierToken = advance();
            String varName = identifierToken.getValue();
            
            // Check if it's a standard library function call (should be ignored)
            if (Lexer.isStandardFunction(varName)) {
                // Skip this declaration as it's likely a function prototype
                return;
            }
            
            // Declare variable in symbol table
            if (!symbolTable.declareVariable(varName, type, identifierToken.getLine(), 
                                            identifierToken.getColumn())) {
                errors.add("Error at line " + identifierToken.getLine() + 
                          ": Variable '" + varName + "' already declared in current scope");
            }
            
            // Check for array declaration
            if (check(Token.TokenType.LBRACKET)) {
                advance(); // Skip '['
                // Skip array size
                while (!check(Token.TokenType.RBRACKET) && !isAtEnd()) {
                    advance();
                }
                if (check(Token.TokenType.RBRACKET)) {
                    advance(); // Skip ']'
                } else {
                    errors.add("Syntax error at line " + peek().getLine() + 
                              ": Expected ']' after array declaration");
                }
            }
            
            // Check for initialization
            if (check(Token.TokenType.ASSIGN)) {
                advance(); // Skip '='
                parseExpression(); // Parse initializer expression
            }
            
        } while (check(Token.TokenType.COMMA) && advance() != null);
        
        // Expect semicolon
        if (!check(Token.TokenType.SEMICOLON)) {
            errors.add("Syntax error at line " + peek().getLine() + 
                      ": Expected ';' after declaration");
        } else {
            advance(); // Skip ';'
        }
    }
    
    /**
     * Parses statements
     */
    private void parseStatement() {
        if (check(Token.TokenType.LBRACE)) {
            parseCompoundStatement();
        } else if (check(Token.TokenType.IF)) {
            parseIfStatement();
        } else if (check(Token.TokenType.WHILE)) {
            parseWhileStatement();
        } else if (check(Token.TokenType.FOR)) {
            parseForStatement();
        } else if (check(Token.TokenType.RETURN)) {
            parseReturnStatement();
        } else if (check(Token.TokenType.BREAK)) {
            parseBreakStatement();
        } else if (check(Token.TokenType.CONTINUE)) {
            parseContinueStatement();
        } else {
            parseExpressionStatement();
        }
    }
    
    /**
     * Parses compound statements (blocks)
     */
    private void parseCompoundStatement() {
        if (!check(Token.TokenType.LBRACE)) {
            errors.add("Syntax error: Expected '{' at line " + peek().getLine());
            return;
        }
        
        int braceLine = peek().getLine();
        advance(); // Skip '{'
        braceStack.push(braceLine);
        
        symbolTable.enterScope(); // Enter new scope
        
        while (!check(Token.TokenType.RBRACE) && !isAtEnd() && !check(Token.TokenType.EOF)) {
            // Skip newlines
            if (check(Token.TokenType.NEWLINE)) {
                advance();
                continue;
            }
            
            if (isDeclarationStart()) {
                parseDeclaration();
            } else if (isStatementStart()) {
                parseStatement();
            } else {
                errors.add("Syntax error at line " + peek().getLine() + 
                          ": Unexpected token '" + peek().getValue() + "' in block");
                advance();
            }
        }
        
        if (!check(Token.TokenType.RBRACE)) {
            errors.add("Syntax error: Expected '}' to close block started at line " + braceLine);
        } else {
            advance(); // Skip '}'
            if (!braceStack.isEmpty() && braceStack.peek() == braceLine) {
                braceStack.pop();
            }
        }
        
        symbolTable.exitScope(); // Exit scope
    }
    
    /**
     * Parses if statements
     */
    private void parseIfStatement() {
        advance(); // Skip 'if'
        
        if (!check(Token.TokenType.LPAREN)) {
            errors.add("Syntax error at line " + peek().getLine() + ": Expected '(' after 'if'");
            return;
        }
        advance(); // Skip '('
        
        parseExpression(); // Parse condition
        
        if (!check(Token.TokenType.RPAREN)) {
            errors.add("Syntax error at line " + peek().getLine() + ": Expected ')' after if condition");
            return;
        }
        advance(); // Skip ')'
        
        parseStatement(); // Parse then branch
        
        // Parse else branch if present
        if (check(Token.TokenType.ELSE)) {
            advance(); // Skip 'else'
            parseStatement(); // Parse else branch
        }
    }
    
    /**
     * Parses while statements
     */
    private void parseWhileStatement() {
        advance(); // Skip 'while'
        
        if (!check(Token.TokenType.LPAREN)) {
            errors.add("Syntax error at line " + peek().getLine() + ": Expected '(' after 'while'");
            return;
        }
        advance(); // Skip '('
        
        // Check for infinite loop patterns
        checkForInfiniteLoop("while");
        
        parseExpression(); // Parse condition
        
        if (!check(Token.TokenType.RPAREN)) {
            errors.add("Syntax error at line " + peek().getLine() + ": Expected ')' after while condition");
            return;
        }
        advance(); // Skip ')'
        
        // Enter loop scope for depth tracking
        symbolTable.enterScope();
        loopDepth++;
        
        parseStatement(); // Parse loop body
        
        // Exit loop scope
        symbolTable.exitScope();
        loopDepth--;
    }
    
    /**
     * Parses for statements
     */
    private void parseForStatement() {
        advance(); // Skip 'for'
        
        if (!check(Token.TokenType.LPAREN)) {
            errors.add("Syntax error at line " + peek().getLine() + ": Expected '(' after 'for'");
            return;
        }
        advance(); // Skip '('
        
        // Check for infinite loop patterns in for loop
        checkForInfiniteLoop("for");
        
        // Parse initialization (can be declaration or expression)
        if (isDeclarationStart()) {
            parseDeclaration();
        } else if (!check(Token.TokenType.SEMICOLON)) {
            parseExpression();
        }
        
        if (!check(Token.TokenType.SEMICOLON)) {
            errors.add("Syntax error at line " + peek().getLine() + ": Expected ';' in for statement");
            return;
        }
        advance(); // Skip ';'
        
        // Parse condition
        if (!check(Token.TokenType.SEMICOLON)) {
            parseExpression();
        }
        
        if (!check(Token.TokenType.SEMICOLON)) {
            errors.add("Syntax error at line " + peek().getLine() + ": Expected ';' in for statement");
            return;
        }
        advance(); // Skip ';'
        
        // Parse increment
        if (!check(Token.TokenType.RPAREN)) {
            parseExpression();
        }
        
        if (!check(Token.TokenType.RPAREN)) {
            errors.add("Syntax error at line " + peek().getLine() + ": Expected ')' after for clauses");
            return;
        }
        advance(); // Skip ')'
        
        // Enter loop scope for depth tracking
        symbolTable.enterScope();
        loopDepth++;
        
        // Check for deep nesting
        if (loopDepth > 3) {
            warnings.add("Deep loop nesting detected (" + loopDepth + " levels) at line " + peek().getLine() + 
                         ". Consider refactoring for better readability.");
        }
        
        parseStatement(); // Parse loop body
        
        // Exit loop scope
        symbolTable.exitScope();
        loopDepth--;
    }
    
    /**
     * Checks for infinite loop patterns
     */
    private void checkForInfiniteLoop(String loopType) {
        int conditionStart = current;
        boolean isAlwaysTrue = false;
        boolean hasControlVar = false;
        
        // Analyze the condition for infinite loop patterns
        while (!check(Token.TokenType.RPAREN) && !isAtEnd()) {
            Token token = peek();
            
            // Check for common infinite loop patterns
            if (token.getType() == Token.TokenType.INT_LITERAL && token.getValue().equals("1")) {
                isAlwaysTrue = true;
            }
            
            // Check for true literal
            if (token.getType() == Token.TokenType.IDENTIFIER && token.getValue().equals("true")) {
                isAlwaysTrue = true;
            }
            
            // Check if condition involves variables (might not be infinite)
            if (token.getType() == Token.TokenType.IDENTIFIER) {
                hasControlVar = true;
            }
            
            advance();
        }
        
        // Create loop info record
        LoopInfo loopInfo = new LoopInfo(loopType, peek().getLine(), loopDepth);
        
        // Determine if loop might be infinite
        if (isAlwaysTrue && !hasControlVar) {
            loopInfo.isInfinite = true;
            warnings.add("Possible infinite loop detected at line " + loopInfo.line + 
                         ": " + loopType + " loop with always-true condition");
        }
        
        loops.add(loopInfo);
    }
    
    /**
     * Parses break statements and updates loop info
     */
    private void parseBreakStatement() {
        advance(); // Skip 'break'
        
        // Mark the innermost loop as having a break
        if (!loops.isEmpty()) {
            for (int i = loops.size() - 1; i >= 0; i--) {
                if (loops.get(i).depth == loopDepth) {
                    loops.get(i).hasBreak = true;
                    break;
                }
            }
        }
        
        if (!check(Token.TokenType.SEMICOLON)) {
            errors.add("Syntax error at line " + peek().getLine() + ": Expected ';' after break");
            return;
        }
        advance(); // Skip ';'
    }
    
    /**
     * Parses continue statements and updates loop info
     */
    private void parseContinueStatement() {
        advance(); // Skip 'continue'
        
        // Continue doesn't prevent infinite loops, but we track it
        if (!check(Token.TokenType.SEMICOLON)) {
            errors.add("Syntax error at line " + peek().getLine() + ": Expected ';' after continue");
            return;
        }
        advance(); // Skip ';'
    }
    
    /**
     * Gets loop analysis results
     */
    public List<String> getLoopAnalysis() {
        List<String> analysis = new ArrayList<>();
        
        if (loops.isEmpty()) {
            analysis.add("No loops found in the code.");
        } else {
            analysis.add("Loop Analysis Summary:");
            analysis.add("-------------------");
            
            for (LoopInfo loop : loops) {
                analysis.add(String.format("%s loop at line %d:", 
                    loop.type.substring(0, 1).toUpperCase() + loop.type.substring(1), loop.line));
                analysis.add("  • Nesting depth: " + loop.depth);
                analysis.add("  • Infinite loop risk: " + (loop.isInfinite ? "HIGH" : "LOW"));
                analysis.add("  • Has break statement: " + (loop.hasBreak ? "Yes" : "No"));
                analysis.add("");
            }
            
            // Maximum depth calculation
            int maxDepth = 0;
            for (LoopInfo loop : loops) {
                maxDepth = Math.max(maxDepth, loop.depth);
            }
            
            analysis.add("Maximum loop nesting depth: " + maxDepth);
            
            if (maxDepth > 3) {
                analysis.add("WARNING: Deep nesting detected! Consider refactoring.");
            }
        }
        
        return analysis;
    }
    private void parseReturnStatement() {
        advance(); // Skip 'return'
        
        if (!check(Token.TokenType.SEMICOLON)) {
            parseExpression(); // Parse return value
        }
        
        if (!check(Token.TokenType.SEMICOLON)) {
            errors.add("Syntax error at line " + peek().getLine() + ": Expected ';' after return statement");
            return;
        }
        advance(); // Skip ';'
    }
    
    /**
     * Parses expression statements
     */
    private void parseExpressionStatement() {
        parseExpression();
        
        if (!check(Token.TokenType.SEMICOLON)) {
            errors.add("Syntax error at line " + peek().getLine() + ": Expected ';' after expression");
            return;
        }
        advance(); // Skip ';'
    }
    
    /**
     * Parses expressions (simplified - just checks for variable usage)
     */
    private void parseExpression() {
        while (!isAtEnd() && !check(Token.TokenType.SEMICOLON) && 
               !check(Token.TokenType.RPAREN) && !check(Token.TokenType.RBRACE)) {
            
            // Skip newlines
            if (check(Token.TokenType.NEWLINE)) {
                advance();
                continue;
            }
            
            Token token = peek();
            
            // Check for variable usage
            if (token.getType() == Token.TokenType.IDENTIFIER) {
                String varName = token.getValue();
                
                // Skip standard library functions
                if (!Lexer.isStandardFunction(varName)) {
                    SymbolTable.Symbol symbol = symbolTable.useVariable(varName);
                    if (symbol == null) {
                        errors.add("Error at line " + token.getLine() + 
                                  ": Undeclared variable '" + varName + "'");
                    }
                }
                
                // If it's followed by '(', it's a function call
                if (current + 1 < tokens.size() && tokens.get(current + 1).getType() == Token.TokenType.LPAREN) {
                    // Skip function arguments
                    advance(); // Skip function name
                    advance(); // Skip '('
                    int parenCount = 1;
                    while (!isAtEnd() && parenCount > 0) {
                        if (check(Token.TokenType.LPAREN)) {
                            parenCount++;
                        } else if (check(Token.TokenType.RPAREN)) {
                            parenCount--;
                        }
                        advance();
                    }
                } else {
                    advance(); // Skip variable name
                }
            } else {
                advance(); // Skip other tokens
            }
        }
    }
    
    /**
     * Checks if the current token starts a declaration
     */
    private boolean isDeclarationStart() {
        return check(Token.TokenType.INT) || check(Token.TokenType.CHAR) || 
               check(Token.TokenType.FLOAT) || check(Token.TokenType.DOUBLE) || 
               check(Token.TokenType.LONG) || check(Token.TokenType.SHORT) ||
               check(Token.TokenType.VOID) || check(Token.TokenType.STRUCT);
    }
    
    /**
     * Checks if the current token starts a statement
     */
    private boolean isStatementStart() {
        return check(Token.TokenType.IF) || check(Token.TokenType.WHILE) || 
               check(Token.TokenType.FOR) || check(Token.TokenType.RETURN) ||
               check(Token.TokenType.BREAK) || check(Token.TokenType.CONTINUE) ||
               check(Token.TokenType.LBRACE) || check(Token.TokenType.IDENTIFIER) ||
               check(Token.TokenType.INT_LITERAL) || check(Token.TokenType.FLOAT_LITERAL) ||
               check(Token.TokenType.CHAR_LITERAL) || check(Token.TokenType.STRING_LITERAL);
    }
    
    /**
     * Synchronization - skip to next semicolon or brace after error
     */
    private void synchronize() {
        advance();
        
        while (!isAtEnd()) {
            if (previous().getType() == Token.TokenType.SEMICOLON) return;
            if (previous().getType() == Token.TokenType.RBRACE) return;
            if (check(Token.TokenType.SEMICOLON) || check(Token.TokenType.RBRACE)) return;
            
            advance();
        }
    }
    
    // Token handling methods
    private boolean isAtEnd() {
        return peek().getType() == Token.TokenType.EOF;
    }
    
    private Token peek() {
        return tokens.get(current);
    }
    
    private Token previous() {
        return tokens.get(current - 1);
    }
    
    private Token advance() {
        if (!isAtEnd()) current++;
        return previous();
    }
    
    private boolean check(Token.TokenType type) {
        if (isAtEnd()) return false;
        return peek().getType() == type;
    }
    
    // Getters for results
    public List<String> getErrors() { return errors; }
    public List<String> getWarnings() { return warnings; }
    public SymbolTable getSymbolTable() { return symbolTable; }
}
