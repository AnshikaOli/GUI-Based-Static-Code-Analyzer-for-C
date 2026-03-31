package com.minicompiler;

/**
 * Represents a token in the C language.
 * A token is the basic unit of lexical analysis.
 */
public class Token {
    public enum TokenType {
        // Keywords
        INT, CHAR, FLOAT, DOUBLE, LONG, SHORT, VOID, IF, ELSE, FOR, WHILE, RETURN, 
        DO, SWITCH, CASE, DEFAULT, BREAK, CONTINUE, STRUCT, UNION,
        
        // Literals
        INT_LITERAL, FLOAT_LITERAL, CHAR_LITERAL, STRING_LITERAL,
        
        // Identifiers
        IDENTIFIER,
        
        // Operators
        PLUS, MINUS, MULTIPLY, DIVIDE, MODULO,
        ASSIGN, PLUS_ASSIGN, MINUS_ASSIGN, MULTIPLY_ASSIGN, DIVIDE_ASSIGN,
        EQUAL, NOT_EQUAL, LESS, GREATER, LESS_EQUAL, GREATER_EQUAL,
        AND, OR, NOT, LOGICAL_AND, LOGICAL_OR,
        
        // Delimiters
        LPAREN, RPAREN, LBRACE, RBRACE, LBRACKET, RBRACKET,
        SEMICOLON, COMMA, DOT, ARROW,
        
        // Special
        NEWLINE, EOF, UNKNOWN
    }
    
    private TokenType type;
    private String value;
    private int line;
    private int column;
    
    public Token(TokenType type, String value, int line, int column) {
        this.type = type;
        this.value = value;
        this.line = line;
        this.column = column;
    }
    
    // Getters
    public TokenType getType() { return type; }
    public String getValue() { return value; }
    public int getLine() { return line; }
    public int getColumn() { return column; }
    
    @Override
    public String toString() {
        return String.format("Token[%s, '%s', line=%d, col=%d]", 
                           type, value, line, column);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Token token = (Token) obj;
        return type == token.type && 
               (value != null ? value.equals(token.value) : token.value == null);
    }
    
    @Override
    public int hashCode() {
        int result = type.hashCode();
        result = 31 * result + (value != null ? value.hashCode() : 0);
        return result;
    }
}
