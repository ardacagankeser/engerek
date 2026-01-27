package engerek.interpreter;

import java.util.HashMap;
import java.util.Map;

import engerek.ast.NodeVisitor;
import engerek.ast.ProgramNode;
import engerek.ast.expressions.BinaryOpNode;
import engerek.ast.expressions.IdentifierNode;
import engerek.ast.expressions.NumberNode;
import engerek.ast.expressions.StringNode;
import engerek.ast.statements.AssignmentNode;
import engerek.ast.statements.ForNode;
import engerek.ast.statements.IfNode;
import engerek.ast.statements.PrintNode;
import engerek.ast.statements.VarDeclNode;
import engerek.ast.statements.WhileNode;

public class Interpreter implements NodeVisitor<Value> {

    @SuppressWarnings("unused")
    private Map<String, Value> variables;
    private StringBuilder output;

    public Interpreter() {
        this.variables = new HashMap<>();
        this.output = new StringBuilder();
    }

    public String execute(ProgramNode program) {
        visit(program);
        return output.toString();
    }

    @Override
    public Value visit(ProgramNode node) {
        return null;
    }

    @Override
    public Value visit(NumberNode node) {
        return null;
    }

    @Override
    public Value visit(StringNode node) {
        return null;
    }

    @Override
    public Value visit(IdentifierNode node) {
        return null;
    }

    @Override
    public Value visit(BinaryOpNode node) {
        return null;
    }

    @Override
    public Value visit(VarDeclNode node) {
        return null;
    }

    @Override
    public Value visit(AssignmentNode node) {
        return null;
    }

    @Override
    public Value visit(PrintNode node) {
        return null;
    }

    @Override
    public Value visit(IfNode node) {
        return null;
    }

    @Override
    public Value visit(WhileNode node) {
        return null;
    }

    @Override
    public Value visit(ForNode node) {
        return null;
    }

}
