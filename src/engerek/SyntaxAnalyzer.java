package engerek;

import java.io.IOException;

public class SyntaxAnalyzer {

    private LexicalAnalyzer lexer;
    private int nextToken;

    public SyntaxAnalyzer(String filePath) throws IOException {
        lexer = new LexicalAnalyzer(filePath);
        nextToken = lexer.lex();
    }

    public void parse() throws IOException {
        program();
        if (nextToken != LexicalAnalyzer.EOF) {
            error("Unexpected token at the end of the program");
        }
    }

    private void program() throws IOException {
        while (nextToken != LexicalAnalyzer.EOF) {
            statement();
        }
    }

    private void statement() throws IOException {
        switch (nextToken) {
            case LexicalAnalyzer.EGER:
                ifStatement();
                break;
            case LexicalAnalyzer.AKSI_HALDE_EGER:
                alternativeIfStatement();
                break;
            case LexicalAnalyzer.TANIM:
                variableDeclaration();
                break;
            case LexicalAnalyzer.IDENT:
                assignment();
                break;
            case LexicalAnalyzer.ICIN:
                forStatement();
                break;
            case LexicalAnalyzer.IKEN:
                whileStatement();
                break;
            case LexicalAnalyzer.PRINT:
                printStatement();
                break;
            default:
                error("Invalid statement");
        }
    }

    private void ifStatement() throws IOException {
        System.out.println("If statement");
        match(LexicalAnalyzer.EGER);
        match(LexicalAnalyzer.LEFT_PAREN);
        condition();
        System.out.println("If clause condition");
        match(LexicalAnalyzer.RIGHT_PAREN);
        System.out.println("If clause");
        match(LexicalAnalyzer.ISE);
        statement();
        while (nextToken == LexicalAnalyzer.AKSI_HALDE_EGER || nextToken == LexicalAnalyzer.DEGILSE) {
            if (nextToken == LexicalAnalyzer.AKSI_HALDE_EGER) {
                match(LexicalAnalyzer.AKSI_HALDE_EGER);
                match(LexicalAnalyzer.LEFT_PAREN);
                condition();
                System.out.println("Else if clause condition");
                match(LexicalAnalyzer.RIGHT_PAREN);
                System.out.println("Else if clause");
                match(LexicalAnalyzer.ISE);
                statement();
            } else if (nextToken == LexicalAnalyzer.DEGILSE) {
                System.out.println("Else clause");
                match(LexicalAnalyzer.DEGILSE);
                statement();
                break;
            }
        }
        System.out.println("End of if statement");
        match(LexicalAnalyzer.SON);
    }

    private void alternativeIfStatement() throws IOException {
        match(LexicalAnalyzer.AKSI_HALDE_EGER);
        match(LexicalAnalyzer.LEFT_PAREN);
        condition();
        match(LexicalAnalyzer.RIGHT_PAREN);
        match(LexicalAnalyzer.ISE);
        System.out.println("Else if clause");
        statement();
    }

    private void variableDeclaration() throws IOException {
        match(LexicalAnalyzer.TANIM);
        match(LexicalAnalyzer.IDENT);
        match(LexicalAnalyzer.ASSIGN_OP);
        System.out.println("Variable declaration");
        expression();
    }

    private void assignment() throws IOException {
        match(LexicalAnalyzer.IDENT);
        match(LexicalAnalyzer.ASSIGN_OP);
        expression();
        System.out.println("Assignment");
    }

    private void forStatement() throws IOException {
        System.out.println("For statement");
        match(LexicalAnalyzer.ICIN);
        match(LexicalAnalyzer.LEFT_PAREN);
        assignment();
        match(LexicalAnalyzer.COMMA);
        condition();
        match(LexicalAnalyzer.COMMA);
        modification();
        System.out.println("For statement assignment, condition and modification");
        match(LexicalAnalyzer.RIGHT_PAREN);
        statement();
        System.out.println("End of for statement");
        match(LexicalAnalyzer.SON);
    }

    private void whileStatement() throws IOException {
        System.out.println("While statement");
        match(LexicalAnalyzer.IKEN);
        match(LexicalAnalyzer.LEFT_PAREN);
        condition();
        System.out.println("While statement condition");
        match(LexicalAnalyzer.RIGHT_PAREN);
        statement();
        System.out.println("End of while statement");
        match(LexicalAnalyzer.SON);
    }

    private void printStatement() throws IOException {
        match(LexicalAnalyzer.PRINT);
        match(LexicalAnalyzer.LEFT_PAREN);
        expression();
        System.out.println("Print statement");
        match(LexicalAnalyzer.RIGHT_PAREN);
    }

    private void condition() throws IOException {
        expression();
        matchRelationalOperator();
        expression();
        System.out.println("Condition");
    }

    private void expression() throws IOException {
        term();
        while (nextToken == LexicalAnalyzer.ADD_OP || nextToken == LexicalAnalyzer.SUB_OP) {
            matchAdditiveOperator();
            term();
        }
    }

    private void term() throws IOException {
        factor();
        while (nextToken == LexicalAnalyzer.MULT_OP || nextToken == LexicalAnalyzer.DIV_OP) {
            matchMultiplicativeOperator();
            factor();
        }
    }

    private void factor() throws IOException {
        if (nextToken == LexicalAnalyzer.IDENT || nextToken == LexicalAnalyzer.INT_LIT) {
            match(nextToken);
        } else if (nextToken == LexicalAnalyzer.LEFT_PAREN) {
            match(LexicalAnalyzer.LEFT_PAREN);
            expression();
            match(LexicalAnalyzer.RIGHT_PAREN);
        } else {
            error("Invalid factor");
        }
    }

    private void modification() throws IOException {
        match(LexicalAnalyzer.IDENT);
        match(LexicalAnalyzer.ASSIGN_OP);
        match(LexicalAnalyzer.IDENT);
        match(LexicalAnalyzer.ADD_OP);
        expression();
        System.out.println("Modification");
    }

    private void match(int expectedToken) throws IOException {
        if (nextToken == expectedToken) {
            nextToken = lexer.lex();
        } else {
            error("Unexpected token: " + nextToken);
        }
    }

    private void matchAdditiveOperator() throws IOException {
        if (nextToken == LexicalAnalyzer.ADD_OP || nextToken == LexicalAnalyzer.SUB_OP) {
            nextToken = lexer.lex();
        } else {
            error("Expected additive operator (+ or -)");
        }
    }

    private void matchMultiplicativeOperator() throws IOException {
        if (nextToken == LexicalAnalyzer.MULT_OP || nextToken == LexicalAnalyzer.DIV_OP) {
            nextToken = lexer.lex();
        } else {
            error("Expected multiplicative operator (* or /)");
        }
    }

    private void matchRelationalOperator() throws IOException {
        if (nextToken == LexicalAnalyzer.LT || nextToken == LexicalAnalyzer.GT ||
                nextToken == LexicalAnalyzer.EQ || nextToken == LexicalAnalyzer.NEQ ||
                nextToken == LexicalAnalyzer.LTE || nextToken == LexicalAnalyzer.GTE) {
            nextToken = lexer.lex();
        } else {
            error("Expected relational operator (<, >, ==, !=, <= or >=)");
        }
    }

    private void error(String message) {
        throw new RuntimeException("Syntax Error: " + message);
    }

}