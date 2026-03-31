package com.minicompiler;

import java.io.*;
import java.util.*;
import java.util.regex.Pattern;

/**
 * Lexical Analyzer for C language.
 * Converts source code into a stream of tokens.
 * Handles preprocessor directives, comments, and string literals.
 */
public class Lexer {
    private final String source;
    private int position = 0;
    private int line = 1;
    private int column = 1;
    private final List<Token> tokens = new ArrayList<>();
    
    // C keywords
    private static final Map<String, Token.TokenType> KEYWORDS = new HashMap<>();
    // Standard library functions to ignore
    private static final Set<String> STD_FUNCTIONS = new HashSet<>();
    
    static {
        // Initialize C keywords
        KEYWORDS.put("int", Token.TokenType.INT);
        KEYWORDS.put("char", Token.TokenType.CHAR);
        KEYWORDS.put("float", Token.TokenType.FLOAT);
        KEYWORDS.put("double", Token.TokenType.DOUBLE);
        KEYWORDS.put("long", Token.TokenType.LONG);
        KEYWORDS.put("short", Token.TokenType.SHORT);
        KEYWORDS.put("void", Token.TokenType.VOID);
        KEYWORDS.put("if", Token.TokenType.IF);
        KEYWORDS.put("else", Token.TokenType.ELSE);
        KEYWORDS.put("for", Token.TokenType.FOR);
        KEYWORDS.put("while", Token.TokenType.WHILE);
        KEYWORDS.put("return", Token.TokenType.RETURN);
        KEYWORDS.put("do", Token.TokenType.DO);
        KEYWORDS.put("switch", Token.TokenType.SWITCH);
        KEYWORDS.put("case", Token.TokenType.CASE);
        KEYWORDS.put("default", Token.TokenType.DEFAULT);
        KEYWORDS.put("break", Token.TokenType.BREAK);
        KEYWORDS.put("continue", Token.TokenType.CONTINUE);
        KEYWORDS.put("struct", Token.TokenType.STRUCT);
        KEYWORDS.put("union", Token.TokenType.UNION);
        
        // Initialize standard library functions
        STD_FUNCTIONS.add("printf");
        STD_FUNCTIONS.add("scanf");
        STD_FUNCTIONS.add("strlen");
        STD_FUNCTIONS.add("strcpy");
        STD_FUNCTIONS.add("strcat");
        STD_FUNCTIONS.add("strcmp");
        STD_FUNCTIONS.add("strstr");
        STD_FUNCTIONS.add("malloc");
        STD_FUNCTIONS.add("free");
        STD_FUNCTIONS.add("fopen");
        STD_FUNCTIONS.add("fclose");
        STD_FUNCTIONS.add("fprintf");
        STD_FUNCTIONS.add("fscanf");
    }
    
    public Lexer(String source) {
        this.source = source;
    }
    
    /**
     * Tokenizes the entire source code
     */
    public List<Token> tokenize() {
        tokens.clear();
        position = 0;
        line = 1;
        column = 1;
        
        while (position < source.length()) {
            char current = peek();
            
            // Skip whitespace (except newlines)
            if (Character.isWhitespace(current) && current != '\n') {
                advance();
                continue;
            }
            
            // Handle newlines
            if (current == '\n') {
                tokens.add(new Token(Token.TokenType.NEWLINE, "\\n", line, column));
                advance();
                line++;
                column = 1;
                continue;
            }
            
            // Handle preprocessor directives (ignore them)
            if (current == '#') {
                skipPreprocessorDirective();
                continue;
            }
            
            // Handle single-line comments
            if (current == '/' && peekNext() == '/') {
                skipSingleLineComment();
                continue;
            }
            
            // Handle multi-line comments
            if (current == '/' && peekNext() == '*') {
                skipMultiLineComment();
                continue;
            }
            
            // Handle string literals
            if (current == '"') {
                tokenizeStringLiteral();
                continue;
            }
            
            // Handle character literals
            if (current == '\'') {
                tokenizeCharLiteral();
                continue;
            }
            
            // Handle numbers
            if (Character.isDigit(current)) {
                tokenizeNumber();
                continue;
            }
            
            // Handle identifiers and keywords
            if (Character.isLetter(current) || current == '_') {
                tokenizeIdentifierOrKeyword();
                continue;
            }
            
            // Handle operators and delimiters
            tokenizeOperatorOrDelimiter();
        }
        
        // Add EOF token
        tokens.add(new Token(Token.TokenType.EOF, "", line, column));
        return tokens;
    }
    
    /**
     * Skips preprocessor directives (lines starting with #)
     */
    private void skipPreprocessorDirective() {
        while (position < source.length() && peek() != '\n') {
            advance();
        }
    }
    
    /**
     * Skips single-line comments (// comment)
     */
    private void skipSingleLineComment() {
        advance(); // skip '/'
        advance(); // skip '/'
        while (position < source.length() && peek() != '\n') {
            advance();
        }
    }
    
    /**
     * Skips multi-line comments (/* comment * /)
     */
    private void skipMultiLineComment() {
        advance(); // skip '/'
        advance(); // skip '*'
        while (position < source.length()) {
            if (peek() == '*' && peekNext() == '/') {
                advance(); // skip '*'
                advance(); // skip '/'
                break;
            }
            if (peek() == '\n') {
                line++;
                column = 1;
            }
            advance();
        }
    }
    
    /**
     * Tokenizes string literals ("hello")
     */
    private void tokenizeStringLiteral() {
        int startLine = line;
        int startColumn = column;
        StringBuilder value = new StringBuilder();
        advance(); // skip opening quote
        
        while (position < source.length() && peek() != '"') {
            char current = peek();
            // Handle escape sequences
            if (current == '\\') {
                value.append(peek());
                advance();
                if (position < source.length()) {
                    value.append(peek());
                    advance();
                }
            } else {
                value.append(current);
                advance();
            }
        }
        
        if (position < source.length()) {
            advance(); // skip closing quote
        }
        
        tokens.add(new Token(Token.TokenType.STRING_LITERAL, value.toString(), startLine, startColumn));
    }
    
    /**
     * Tokenizes character literals ('a')
     */
    private void tokenizeCharLiteral() {
        int startLine = line;
        int startColumn = column;
        StringBuilder value = new StringBuilder();
        advance(); // skip opening quote
        
        while (position < source.length() && peek() != '\'') {
            char current = peek();
            // Handle escape sequences
            if (current == '\\') {
                value.append(peek());
                advance();
                if (position < source.length()) {
                    value.append(peek());
                    advance();
                }
            } else {
                value.append(current);
                advance();
            }
        }
        
        if (position < source.length()) {
            advance(); // skip closing quote
        }
        
        tokens.add(new Token(Token.TokenType.CHAR_LITERAL, value.toString(), startLine, startColumn));
    }
    
    /**
     * Tokenizes numbers (integers and floats)
     */
    private void tokenizeNumber() {
        int startLine = line;
        int startColumn = column;
        StringBuilder value = new StringBuilder();
        boolean isFloat = false;
        
        while (position < source.length() && 
               (Character.isDigit(peek()) || peek() == '.')) {
            if (peek() == '.') {
                if (isFloat) break; // Second dot, stop tokenizing
                isFloat = true;
            }
            value.append(peek());
            advance();
        }
        
        Token.TokenType type = isFloat ? Token.TokenType.FLOAT_LITERAL : Token.TokenType.INT_LITERAL;
        tokens.add(new Token(type, value.toString(), startLine, startColumn));
    }
    
    /**
     * Tokenizes identifiers and keywords
     */
    private void tokenizeIdentifierOrKeyword() {
        int startLine = line;
        int startColumn = column;
        StringBuilder value = new StringBuilder();
        
        while (position < source.length() && 
               (Character.isLetterOrDigit(peek()) || peek() == '_')) {
            value.append(peek());
            advance();
        }
        
        String identifier = value.toString();
        
        // Check if it's a keyword
        Token.TokenType type = KEYWORDS.get(identifier);
        if (type != null) {
            tokens.add(new Token(type, identifier, startLine, startColumn));
        } else {
            tokens.add(new Token(Token.TokenType.IDENTIFIER, identifier, startLine, startColumn));
        }
    }
    
    /**
     * Tokenizes operators and delimiters
     */
    private void tokenizeOperatorOrDelimiter() {
        char current = peek();
        int startLine = line;
        int startColumn = column;
        
        switch (current) {
            // Single-character operators
            case '+':
                advance();
                if (position < source.length() && peek() == '=') {
                    advance();
                    tokens.add(new Token(Token.TokenType.PLUS_ASSIGN, "+=", startLine, startColumn));
                } else {
                    tokens.add(new Token(Token.TokenType.PLUS, "+", startLine, startColumn));
                }
                break;
                
            case '-':
                advance();
                if (position < source.length() && peek() == '=') {
                    advance();
                    tokens.add(new Token(Token.TokenType.MINUS_ASSIGN, "-=", startLine, startColumn));
                } else if (position < source.length() && peek() == '>') {
                    advance();
                    tokens.add(new Token(Token.TokenType.ARROW, "->", startLine, startColumn));
                } else {
                    tokens.add(new Token(Token.TokenType.MINUS, "-", startLine, startColumn));
                }
                break;
                
            case '*':
                advance();
                if (position < source.length() && peek() == '=') {
                    advance();
                    tokens.add(new Token(Token.TokenType.MULTIPLY_ASSIGN, "*=", startLine, startColumn));
                } else {
                    tokens.add(new Token(Token.TokenType.MULTIPLY, "*", startLine, startColumn));
                }
                break;
                
            case '/':
                advance();
                if (position < source.length() && peek() == '=') {
                    advance();
                    tokens.add(new Token(Token.TokenType.DIVIDE_ASSIGN, "/=", startLine, startColumn));
                } else {
                    tokens.add(new Token(Token.TokenType.DIVIDE, "/", startLine, startColumn));
                }
                break;
                
            case '%':
                advance();
                tokens.add(new Token(Token.TokenType.MODULO, "%", startLine, startColumn));
                break;
                
            case '=':
                advance();
                if (position < source.length() && peek() == '=') {
                    advance();
                    tokens.add(new Token(Token.TokenType.EQUAL, "==", startLine, startColumn));
                } else {
                    tokens.add(new Token(Token.TokenType.ASSIGN, "=", startLine, startColumn));
                }
                break;
                
            case '!':
                advance();
                if (position < source.length() && peek() == '=') {
                    advance();
                    tokens.add(new Token(Token.TokenType.NOT_EQUAL, "!=", startLine, startColumn));
                } else {
                    tokens.add(new Token(Token.TokenType.NOT, "!", startLine, startColumn));
                }
                break;
                
            case '<':
                advance();
                if (position < source.length() && peek() == '=') {
                    advance();
                    tokens.add(new Token(Token.TokenType.LESS_EQUAL, "<=", startLine, startColumn));
                } else {
                    tokens.add(new Token(Token.TokenType.LESS, "<", startLine, startColumn));
                }
                break;
                
            case '>':
                advance();
                if (position < source.length() && peek() == '=') {
                    advance();
                    tokens.add(new Token(Token.TokenType.GREATER_EQUAL, ">=", startLine, startColumn));
                } else {
                    tokens.add(new Token(Token.TokenType.GREATER, ">", startLine, startColumn));
                }
                break;
                
            case '&':
                advance();
                if (position < source.length() && peek() == '&') {
                    advance();
                    tokens.add(new Token(Token.TokenType.LOGICAL_AND, "&&", startLine, startColumn));
                } else {
                    tokens.add(new Token(Token.TokenType.AND, "&", startLine, startColumn));
                }
                break;
                
            case '|':
                advance();
                if (position < source.length() && peek() == '|') {
                    advance();
                    tokens.add(new Token(Token.TokenType.LOGICAL_OR, "||", startLine, startColumn));
                } else {
                    tokens.add(new Token(Token.TokenType.OR, "|", startLine, startColumn));
                }
                break;
                
            // Delimiters
            case '(':
                advance();
                tokens.add(new Token(Token.TokenType.LPAREN, "(", startLine, startColumn));
                break;
                
            case ')':
                advance();
                tokens.add(new Token(Token.TokenType.RPAREN, ")", startLine, startColumn));
                break;
                
            case '{':
                advance();
                tokens.add(new Token(Token.TokenType.LBRACE, "{", startLine, startColumn));
                break;
                
            case '}':
                advance();
                tokens.add(new Token(Token.TokenType.RBRACE, "}", startLine, startColumn));
                break;
                
            case '[':
                advance();
                tokens.add(new Token(Token.TokenType.LBRACKET, "[", startLine, startColumn));
                break;
                
            case ']':
                advance();
                tokens.add(new Token(Token.TokenType.RBRACKET, "]", startLine, startColumn));
                break;
                
            case ';':
                advance();
                tokens.add(new Token(Token.TokenType.SEMICOLON, ";", startLine, startColumn));
                break;
                
            case ',':
                advance();
                tokens.add(new Token(Token.TokenType.COMMA, ",", startLine, startColumn));
                break;
                
            case '.':
                advance();
                tokens.add(new Token(Token.TokenType.DOT, ".", startLine, startColumn));
                break;
                
            default:
                // Unknown character
                advance();
                tokens.add(new Token(Token.TokenType.UNKNOWN, String.valueOf(current), startLine, startColumn));
                break;
        }
    }
    
    /**
     * Checks if an identifier is a standard library function
     */
    public static boolean isStandardFunction(String identifier) {
        return STD_FUNCTIONS.contains(identifier);
    }
    
    // Helper methods
    private char peek() {
        return source.charAt(position);
    }
    
    private char peekNext() {
        return position + 1 < source.length() ? source.charAt(position + 1) : '\0';
    }
    
    private void advance() {
        if (position < source.length()) {
            if (source.charAt(position) == '\n') {
                line++;
                column = 1;
            } else {
                column++;
            }
            position++;
        }
    }
}
