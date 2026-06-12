package engerek;

import java.io.*;

public class LexicalAnalyzer {
    // Token codes
    public static final int INT_LIT = 10;
    public static final int IDENT = 11;
    public static final int KEYWORD = 12;
    public static final int FLOAT_LIT = 13; // Float literal (e.g., 3.14)
    public static final int STRING_LIT = 14; // String literal (e.g., "merhaba")
    public static final int ASSIGN_OP = 20;
    public static final int ADD_OP = 21;
    public static final int SUB_OP = 22;
    public static final int MULT_OP = 23;
    public static final int DIV_OP = 24;
    public static final int LEFT_PAREN = 25;
    public static final int RIGHT_PAREN = 26;
    public static final int COMMA = 27;
    public static final int EQ = 28; // ==
    public static final int NEQ = 29; // !=
    public static final int LT = 30; // <
    public static final int GT = 31; // >
    public static final int LTE = 32; // <=
    public static final int GTE = 33; // >=
    public static final int PRINT = 34; // print keyword
    public static final int MOD_OP = 35; // %
    public static final int EOF = -1;

    // Keyword codes
    public static final int EGER = 101;
    public static final int YOKSA = 102;
    public static final int ISE = 103;
    public static final int DEGILSE = 104;
    public static final int TANIM = 105;
    public static final int ICIN = 106;
    public static final int IKEN = 107;
    public static final int SON = 108;

    // Character classes
    private static final int LETTER = 0;
    private static final int DIGIT = 1;
    private static final int UNKNOWN = 99;

    private int charClass;
    private char[] lexeme = new char[100];
    private char nextChar;
    private int lexLen;
    private int nextToken;
    private PushbackReader reader;

    // Constructor: read source from a file path
    public LexicalAnalyzer(String filePath) throws IOException {
        try {
            init(new FileReader(filePath));
        } catch (FileNotFoundException e) {
            System.err.println("File not found: " + filePath);
            throw e; // Rethrow the exception
        }
    }

    // Constructor: read source from any character stream (e.g. editor text)
    public LexicalAnalyzer(Reader source) throws IOException {
        init(source);
    }

    /** Creates a lexer that reads directly from a source string. */
    public static LexicalAnalyzer fromSource(String source) throws IOException {
        return new LexicalAnalyzer(new StringReader(source));
    }

    private void init(Reader source) throws IOException {
        reader = new PushbackReader(source);
        getChar();
    }

    // Add character to lexeme
    private void addChar() {
        if (lexLen <= 98) {
            lexeme[lexLen++] = nextChar;
            lexeme[lexLen] = 0;
        } else {
            System.out.println("Error - lexeme is too long");
        }
    }

    // Get the next character of input and determine its character class
    private void getChar() throws IOException {
        int i = reader.read();
        if (i != -1) {
            nextChar = (char) i;
            if (Character.isLetter(nextChar))
                charClass = LETTER;
            else if (Character.isDigit(nextChar))
                charClass = DIGIT;
            else
                charClass = UNKNOWN;
        } else {
            nextChar = '\0'; // sentinel so whitespace/comment skip loops terminate at EOF
            charClass = -1; // EOF
        }
    }

    // Call getChar until it returns a non-whitespace character
    private void getNonBlank() throws IOException {
        while (Character.isWhitespace(nextChar)) {
            getChar();
        }
    }

    // Lexical analyzer for arithmetic expressions
    public int lex() throws IOException {
        lexLen = 0;
        skipWhitespaceAndComments();

        switch (charClass) {
            // Parse identifiers and keywords
            case LETTER:
                addChar();
                getChar();
                while (charClass == LETTER || charClass == DIGIT) {
                    addChar();
                    getChar();
                }
                String lexemeStr = new String(lexeme, 0, lexLen).trim(); // Trim to remove trailing null characters
                nextToken = identifyKeywordOrIdentifier(lexemeStr);
                break;
            // Parse integer and float literals
            case DIGIT:
                addChar();
                getChar();
                while (charClass == DIGIT) {
                    addChar();
                    getChar();
                }
                // Check for decimal point (float literal)
                if (nextChar == '.') {
                    addChar();
                    getChar();
                    if (charClass != DIGIT) {
                        throw new RuntimeException("Hata: Ondalık sayı formatı geçersiz");
                    }
                    while (charClass == DIGIT) {
                        addChar();
                        getChar();
                    }
                    nextToken = FLOAT_LIT;
                } else {
                    nextToken = INT_LIT;
                }
                break;
            // Parse string literals and handle operators/parentheses
            case UNKNOWN:
                if (nextChar == '"') {
                    addChar();
                    getChar();
                    while (nextChar != '"' && charClass != -1) {
                        if (nextChar == '\\') { // Escape sequence
                            addChar();
                            getChar();
                        }
                        addChar();
                        getChar();
                    }
                    if (nextChar == '"') {
                        addChar();
                        nextToken = STRING_LIT;
                        getChar();
                    } else {
                        throw new RuntimeException("Hata: Sonlandırılmamış metin sabiti");
                    }
                } else if (nextChar == ' ' || nextChar == '\t' || nextChar == '\n') {
                    // Check if the character is a part of a multi-word keyword
                    while (nextChar == ' ' || nextChar == '\t' || nextChar == '\n') {
                        addChar();
                        getChar();
                    }
                    String multiWordLexemeStr = new String(lexeme, 0, lexLen).trim(); // Trim to remove trailing null
                                                                                      // characters
                    nextToken = identifyKeywordOrIdentifier(multiWordLexemeStr);
                } else {
                    lookup(nextChar);
                    getChar();
                }
                break;
            // EOF
            case -1:
                nextToken = EOF; // EOF
                break;
        } // End of switch

        return nextToken;
    }

    // Skip whitespace and // line comments before the next token
    private void skipWhitespaceAndComments() throws IOException {
        getNonBlank();
        while (charClass != -1 && nextChar == '/') {
            int peek = reader.read();
            if (peek == '/') {
                // Line comment: consume until end of line or EOF
                getChar();
                while (charClass != -1 && nextChar != '\n') {
                    getChar();
                }
                getNonBlank();
            } else {
                if (peek != -1) {
                    reader.unread((char) peek);
                }
                break; // a lone '/' is a division operator
            }
        }
    }

    // Lookup operators and parentheses and return the token
    private int lookup(char ch) throws IOException {
        switch (ch) {
            case '(':
                addChar();
                nextToken = LEFT_PAREN;
                break;
            case ')':
                addChar();
                nextToken = RIGHT_PAREN;
                break;
            case '+':
                addChar();
                nextToken = ADD_OP;
                break;
            case '-':
                addChar();
                nextToken = SUB_OP;
                break;
            case '*':
                addChar();
                nextToken = MULT_OP;
                break;
            case '/':
                addChar();
                nextToken = DIV_OP;
                break;
            case '%':
                addChar();
                nextToken = MOD_OP;
                break;
            case '=':
                addChar();
                getChar();
                if (nextChar == '=') {
                    addChar();
                    nextToken = EQ;
                } else {
                    reader.unread(nextChar);
                    nextToken = ASSIGN_OP;
                }
                break;
            case '!':
                addChar();
                getChar();
                if (nextChar == '=') {
                    addChar();
                    nextToken = NEQ;
                } else {
                    reader.unread(nextChar);
                    nextToken = UNKNOWN;
                }
                break;
            case '<':
                addChar();
                getChar();
                if (nextChar == '=') {
                    addChar();
                    nextToken = LTE;
                } else {
                    reader.unread(nextChar);
                    nextToken = LT;
                }
                break;
            case '>':
                addChar();
                getChar();
                if (nextChar == '=') {
                    addChar();
                    nextToken = GTE;
                } else {
                    reader.unread(nextChar);
                    nextToken = GT;
                }
                break;
            case ',':
                addChar();
                nextToken = COMMA;
                break;
            default:
                addChar();
                nextToken = UNKNOWN;
                break;
        }
        return nextToken;
    }

    // Identify if lexeme is a keyword or identifier
    private int identifyKeywordOrIdentifier(String lexeme) {
        switch (lexeme) {
            case "eğer":
                return EGER;
            case "yoksa":
                return YOKSA;
            case "ise":
                return ISE;
            case "değilse":
                return DEGILSE;
            case "tanım":
            case "değişken":
                return TANIM;
            case "için":
                return ICIN;
            case "iken":
                return IKEN;
            case "son":
                return SON;
            case "yazdır":
                return PRINT;
            default:
                return IDENT;
        }
    }

    // Getters and setters

    public int getCharClass() {
        return charClass;
    }

    public void setCharClass(int charClass) {
        this.charClass = charClass;
    }

    public char[] getLexeme() {
        return lexeme;
    }

    public void setLexeme(char[] lexeme) {
        this.lexeme = lexeme;
    }

    public char getNextChar() {
        return nextChar;
    }

    public void setNextChar(char nextChar) {
        this.nextChar = nextChar;
    }

    public int getLexLen() {
        return lexLen;
    }

    public void setLexLen(int lexLen) {
        this.lexLen = lexLen;
    }

    public int getNextToken() {
        return nextToken;
    }

    public void setNextToken(int nextToken) {
        this.nextToken = nextToken;
    }

    public PushbackReader getReader() {
        return reader;
    }

    public void setReader(PushbackReader reader) {
        this.reader = reader;
    }
}