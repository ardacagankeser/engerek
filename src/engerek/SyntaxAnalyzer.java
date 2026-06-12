package engerek;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import engerek.ast.Node;
import engerek.ast.ProgramNode;
import engerek.ast.expressions.BinaryOpNode;
import engerek.ast.expressions.BinaryOpNode.Operator;
import engerek.ast.expressions.IdentifierNode;
import engerek.ast.expressions.NumberNode;
import engerek.ast.expressions.StringNode;
import engerek.ast.statements.AssignmentNode;
import engerek.ast.statements.ForNode;
import engerek.ast.statements.IfNode;
import engerek.ast.statements.PrintNode;
import engerek.ast.statements.VarDeclNode;
import engerek.ast.statements.WhileNode;

public class SyntaxAnalyzer {

    private LexicalAnalyzer lexer;
    private int nextToken;

    public SyntaxAnalyzer(String filePath) throws IOException {
        lexer = new LexicalAnalyzer(filePath);
        nextToken = lexer.lex();
    }

    public SyntaxAnalyzer(LexicalAnalyzer lexer) throws IOException {
        this.lexer = lexer;
        this.nextToken = lexer.lex();
    }

    /** Creates a parser that reads directly from a source string. */
    public static SyntaxAnalyzer fromSource(String source) throws IOException {
        return new SyntaxAnalyzer(LexicalAnalyzer.fromSource(source));
    }

    public ProgramNode parse() throws IOException {
        ProgramNode programNode = program();
        if (nextToken != LexicalAnalyzer.EOF) {
            error("Unexpected token at the end of the program");
        }
        return programNode;
    }

    private ProgramNode program() throws IOException {
        List<Node> statements = new ArrayList<>();
        while (nextToken != LexicalAnalyzer.EOF) {
            statements.add(statement());
        }
        return new ProgramNode(statements);
    }

    private Node statement() throws IOException {
        switch (nextToken) {
            case LexicalAnalyzer.EGER:
                return ifStatement();
            case LexicalAnalyzer.TANIM:
                return variableDeclaration();
            case LexicalAnalyzer.IDENT:
                return assignment();
            case LexicalAnalyzer.ICIN:
                return forStatement();
            case LexicalAnalyzer.IKEN:
                return whileStatement();
            case LexicalAnalyzer.PRINT:
                return printStatement();
            default:
                error("Invalid statement");
                return null; // Unreachable
        }
    }

    /**
     * Parses a sequence of statements until a block terminator is reached.
     * Terminators are: son, değilse, aksihaldeeğer, or EOF. The caller is
     * responsible for consuming the terminator token.
     */
    private List<Node> parseBlock() throws IOException {
        List<Node> statements = new ArrayList<>();
        while (nextToken != LexicalAnalyzer.SON
                && nextToken != LexicalAnalyzer.DEGILSE
                && nextToken != LexicalAnalyzer.YOKSA
                && nextToken != LexicalAnalyzer.EOF) {
            statements.add(statement());
        }
        return statements;
    }

    private IfNode ifStatement() throws IOException {
        match(LexicalAnalyzer.EGER);
        match(LexicalAnalyzer.LEFT_PAREN);
        Node condition = condition();
        match(LexicalAnalyzer.RIGHT_PAREN);
        match(LexicalAnalyzer.ISE);

        List<Node> thenBody = parseBlock();

        List<Node> elseBody = parseElseChain();

        match(LexicalAnalyzer.SON);
        return new IfNode(condition, thenBody, elseBody);
    }

    private List<Node> parseElseChain() throws IOException {
        if (nextToken == LexicalAnalyzer.YOKSA) {
            match(LexicalAnalyzer.YOKSA);
            match(LexicalAnalyzer.LEFT_PAREN);
            Node cond = condition();
            match(LexicalAnalyzer.RIGHT_PAREN);
            match(LexicalAnalyzer.ISE);

            List<Node> body = parseBlock();

            List<Node> nextElse = parseElseChain();

            List<Node> result = new ArrayList<>();
            result.add(new IfNode(cond, body, nextElse));
            return result;
        } else if (nextToken == LexicalAnalyzer.DEGILSE) {
            match(LexicalAnalyzer.DEGILSE);
            return parseBlock();
        }
        return null;
    }

    private VarDeclNode variableDeclaration() throws IOException {
        match(LexicalAnalyzer.TANIM);
        String name = getCurrentLexeme();
        match(LexicalAnalyzer.IDENT);
        match(LexicalAnalyzer.ASSIGN_OP);
        Node value = expression();
        return new VarDeclNode(name, value);
    }

    private AssignmentNode assignment() throws IOException {
        String name = getCurrentLexeme();
        match(LexicalAnalyzer.IDENT);
        match(LexicalAnalyzer.ASSIGN_OP);
        Node value = expression();
        return new AssignmentNode(name, value);
    }

    private ForNode forStatement() throws IOException {
        match(LexicalAnalyzer.ICIN);
        match(LexicalAnalyzer.LEFT_PAREN);
        AssignmentNode init = assignment();
        match(LexicalAnalyzer.COMMA);
        Node cond = condition();
        match(LexicalAnalyzer.COMMA);
        Node update = modification();
        match(LexicalAnalyzer.RIGHT_PAREN);

        List<Node> body = parseBlock();

        match(LexicalAnalyzer.SON);
        return new ForNode(init, cond, update, body);
    }

    private WhileNode whileStatement() throws IOException {
        match(LexicalAnalyzer.IKEN);
        match(LexicalAnalyzer.LEFT_PAREN);
        Node cond = condition();
        match(LexicalAnalyzer.RIGHT_PAREN);

        List<Node> body = parseBlock();

        match(LexicalAnalyzer.SON);
        return new WhileNode(cond, body);
    }

    private PrintNode printStatement() throws IOException {
        match(LexicalAnalyzer.PRINT);
        match(LexicalAnalyzer.LEFT_PAREN);
        Node expr = expression();
        match(LexicalAnalyzer.RIGHT_PAREN);
        return new PrintNode(expr);
    }

    private Node condition() throws IOException {
        Node left = expression();
        Operator op = getRelationalOperator(nextToken);
        matchRelationalOperator();
        Node right = expression();
        return new BinaryOpNode(left, op, right);
    }

    private Node expression() throws IOException {
        Node left = term();
        while (nextToken == LexicalAnalyzer.ADD_OP || nextToken == LexicalAnalyzer.SUB_OP) {
            Operator op = (nextToken == LexicalAnalyzer.ADD_OP) ? Operator.ADD : Operator.SUB;
            matchAdditiveOperator();
            Node right = term();
            left = new BinaryOpNode(left, op, right);
        }
        return left;
    }

    private Node term() throws IOException {
        Node left = factor();
        while (nextToken == LexicalAnalyzer.MULT_OP || nextToken == LexicalAnalyzer.DIV_OP
                || nextToken == LexicalAnalyzer.MOD_OP) {
            Operator op;
            if (nextToken == LexicalAnalyzer.MULT_OP) {
                op = Operator.MULT;
            } else if (nextToken == LexicalAnalyzer.DIV_OP) {
                op = Operator.DIV;
            } else {
                op = Operator.MOD;
            }
            matchMultiplicativeOperator();
            Node right = factor();
            left = new BinaryOpNode(left, op, right);
        }
        return left;
    }

    private Node factor() throws IOException {
        if (nextToken == LexicalAnalyzer.SUB_OP) {
            // Unary minus: -x is treated as (0 - x)
            match(LexicalAnalyzer.SUB_OP);
            Node operand = factor();
            return new BinaryOpNode(new NumberNode(0), Operator.SUB, operand);
        }
        if (nextToken == LexicalAnalyzer.IDENT) {
            String name = getCurrentLexeme();
            match(LexicalAnalyzer.IDENT);
            return new IdentifierNode(name);
        } else if (nextToken == LexicalAnalyzer.INT_LIT) {
            String val = getCurrentLexeme();
            match(LexicalAnalyzer.INT_LIT);
            return new NumberNode(Integer.parseInt(val));
        } else if (nextToken == LexicalAnalyzer.FLOAT_LIT) {
            String val = getCurrentLexeme();
            match(LexicalAnalyzer.FLOAT_LIT);
            return new NumberNode(Double.parseDouble(val));
        } else if (nextToken == LexicalAnalyzer.STRING_LIT) {
            String val = getCurrentLexeme();
            match(LexicalAnalyzer.STRING_LIT);
            // Remove quotes if they exist
            if (val.length() >= 2 && val.startsWith("\"") && val.endsWith("\"")) {
                val = val.substring(1, val.length() - 1);
            }
            return new StringNode(val);
        } else if (nextToken == LexicalAnalyzer.LEFT_PAREN) {
            match(LexicalAnalyzer.LEFT_PAREN);
            Node expr = expression();
            match(LexicalAnalyzer.RIGHT_PAREN);
            return expr;
        } else {
            error("Invalid factor");
            return null;
        }
    }

    private Node modification() throws IOException {
        String target = getCurrentLexeme();
        match(LexicalAnalyzer.IDENT);
        match(LexicalAnalyzer.ASSIGN_OP);
        String operand1 = getCurrentLexeme();
        match(LexicalAnalyzer.IDENT);
        match(LexicalAnalyzer.ADD_OP);
        Node right = expression();

        Node left = new IdentifierNode(operand1);
        Node value = new BinaryOpNode(left, Operator.ADD, right);

        return new AssignmentNode(target, value);
    }

    private void match(int expectedToken) throws IOException {
        if (nextToken == expectedToken) {
            nextToken = lexer.lex();
        } else {
            error("Unexpected token: " + nextToken + " expected: " + expectedToken);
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
        if (nextToken == LexicalAnalyzer.MULT_OP || nextToken == LexicalAnalyzer.DIV_OP
                || nextToken == LexicalAnalyzer.MOD_OP) {
            nextToken = lexer.lex();
        } else {
            error("Expected multiplicative operator (*, / or %)");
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

    private Operator getRelationalOperator(int token) {
        switch (token) {
            case LexicalAnalyzer.EQ:
                return Operator.EQ;
            case LexicalAnalyzer.NEQ:
                return Operator.NEQ;
            case LexicalAnalyzer.LT:
                return Operator.LT;
            case LexicalAnalyzer.GT:
                return Operator.GT;
            case LexicalAnalyzer.LTE:
                return Operator.LTE;
            case LexicalAnalyzer.GTE:
                return Operator.GTE;
            default:
                error("Expected relational operator");
                return null;
        }
    }

    private String getCurrentLexeme() {
        return new String(lexer.getLexeme(), 0, lexer.getLexLen()).trim();
    }

    private void error(String message) {
        throw new RuntimeException("Syntax Error: " + message);
    }

}