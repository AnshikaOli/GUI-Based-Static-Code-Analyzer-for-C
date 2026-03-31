package com.minicompiler;

import java.util.*;

/**
 * Symbol Table for tracking declared variables.
 * Manages variable scope and detects undeclared variables.
 */
public class SymbolTable {
    /**
     * Represents a symbol (variable) in the symbol table
     */
    public static class Symbol {
        private String name;
        private String type;  // int, char, float, etc.
        private int line;
        private int column;
        private boolean used;
        private int scopeLevel;
        
        public Symbol(String name, String type, int line, int column, int scopeLevel) {
            this.name = name;
            this.type = type;
            this.line = line;
            this.column = column;
            this.used = false;
            this.scopeLevel = scopeLevel;
        }
        
        // Getters
        public String getName() { return name; }
        public String getType() { return type; }
        public int getLine() { return line; }
        public int getColumn() { return column; }
        public boolean isUsed() { return used; }
        public int getScopeLevel() { return scopeLevel; }
        
        public void setUsed(boolean used) { this.used = used; }
        
        @Override
        public String toString() {
            return String.format("Symbol[name='%s', type='%s', line=%d, col=%d, scope=%d, used=%b]",
                               name, type, line, column, scopeLevel, used);
        }
    }
    
    // Stack of scopes - each scope is a map of symbol name to symbol
    private Stack<Map<String, Symbol>> scopes;
    private int currentScopeLevel;
    // List to keep track of all declared variables across all scopes
    private List<Symbol> allDeclaredVariables;
    
    public SymbolTable() {
        this.scopes = new Stack<>();
        this.currentScopeLevel = 0;
        this.allDeclaredVariables = new ArrayList<>();
        // Create global scope
        enterScope();
    }
    
    /**
     * Enters a new scope (e.g., when entering a function or block)
     */
    public void enterScope() {
        scopes.push(new HashMap<>());
        currentScopeLevel++;
    }
    
    /**
     * Exits the current scope
     */
    public void exitScope() {
        if (scopes.size() > 1) {
            Map<String, Symbol> currentScope = scopes.pop();
            currentScopeLevel--;
            
            // Check for unused variables in this scope
            for (Symbol symbol : currentScope.values()) {
                if (!symbol.isUsed()) {
                    System.out.println("WARNING: Unused variable '" + symbol.getName() + 
                                     "' declared at line " + symbol.getLine());
                }
            }
        }
    }
    
    /**
     * Declares a new variable in the current scope
     */
    public boolean declareVariable(String name, String type, int line, int column) {
        // Check if variable already exists in current scope
        if (isDeclaredInCurrentScope(name)) {
            return false; // Redeclaration
        }
        
        Symbol symbol = new Symbol(name, type, line, column, currentScopeLevel);
        scopes.peek().put(name, symbol);
        // Add to the master list of all declared variables
        allDeclaredVariables.add(symbol);
        
        // Debug print to verify variable detection
        System.out.println("DEBUG: Declared variable '" + name + "' of type '" + type + "' at line " + line);
        
        return true;
    }
    
    /**
     * Uses a variable - marks it as used and checks if it's declared
     */
    public Symbol useVariable(String name) {
        Symbol symbol = lookup(name);
        if (symbol != null) {
            symbol.setUsed(true);
        }
        return symbol;
    }
    
    /**
     * Looks up a variable in all scopes (from current to global)
     */
    public Symbol lookup(String name) {
        for (int i = scopes.size() - 1; i >= 0; i--) {
            Symbol symbol = scopes.get(i).get(name);
            if (symbol != null) {
                return symbol;
            }
        }
        return null; // Not found
    }
    
    /**
     * Checks if a variable is declared in the current scope
     */
    public boolean isDeclaredInCurrentScope(String name) {
        return scopes.peek().containsKey(name);
    }
    
    /**
     * Gets all symbols in the current scope
     */
    public Collection<Symbol> getCurrentScopeSymbols() {
        return scopes.peek().values();
    }
    
    /**
     * Gets all symbols in all scopes
     */
    public List<Symbol> getAllSymbols() {
        return new ArrayList<>(allDeclaredVariables);
    }
    
    /**
     * Gets the current scope level
     */
    public int getCurrentScopeLevel() {
        return currentScopeLevel;
    }
    
    /**
     * Prints the symbol table for debugging
     */
    public void printSymbolTable() {
        System.out.println("\n=== SYMBOL TABLE ===");
        System.out.println("Current scope level: " + currentScopeLevel);
        
        // Print all declared variables in the requested format
        if (allDeclaredVariables.isEmpty()) {
            System.out.println("No variables declared in symbol table");
        } else {
            System.out.println("Symbol Table:");
            for (Symbol symbol : allDeclaredVariables) {
                System.out.println(symbol.getName());
            }
        }
        
        // Also show scope details for debugging
        System.out.println("\nScope Details:");
        for (int i = 0; i < scopes.size(); i++) {
            System.out.println("Scope " + i + ":");
            Map<String, Symbol> scope = scopes.get(i);
            if (scope.isEmpty()) {
                System.out.println("  (empty)");
            } else {
                for (Symbol symbol : scope.values()) {
                    System.out.println("  " + symbol);
                }
            }
        }
        System.out.println("==================\n");
    }
    
    /**
     * Gets unused variables in all scopes
     */
    public List<Symbol> getUnusedVariables() {
        List<Symbol> unused = new ArrayList<>();
        for (Symbol symbol : allDeclaredVariables) {
            if (!symbol.isUsed()) {
                unused.add(symbol);
            }
        }
        return unused;
    }
}
