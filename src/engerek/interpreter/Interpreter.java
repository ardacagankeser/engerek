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
        for (engerek.ast.Node stmt : node.getStatements()) {
            stmt.accept(this);
        }
        return null;
    }

    @Override
    public Value visit(NumberNode node) {
        if (node.isFloat()) {
            return new Value((Double) node.getValue());
        } else {
            return new Value((Integer) node.getValue());
        }
    }

    @Override
    public Value visit(StringNode node) {
        return new Value(node.getValue());
    }

    @Override
    public Value visit(IdentifierNode node) {
        String name = node.getName();
        if (variables.containsKey(name)) {
            return variables.get(name);
        } else {
            throw new RuntimeException("Hata: '" + name + "' tanımlanmamış");
        }
    }

    @Override
    public Value visit(BinaryOpNode node) {
        Value left = node.getLeft().accept(this);
        Value right = node.getRight().accept(this);

        switch (node.getOperator()) {
            case ADD:
                return left.add(right);
            case SUB:
                return left.subtract(right);
            case MULT:
                return left.multiply(right);
            case DIV:
                return left.divide(right);
            case MOD:
                return left.modulo(right);
            case EQ:
                return (left.compare(right) == 0) ? new Value(1) : new Value(0);
            case NEQ:
                return (left.compare(right) != 0) ? new Value(1) : new Value(0);
            case LT:
                return (left.compare(right) < 0) ? new Value(1) : new Value(0);
            case GT:
                return (left.compare(right) > 0) ? new Value(1) : new Value(0);
            case LTE:
                return (left.compare(right) <= 0) ? new Value(1) : new Value(0);
            case GTE:
                return (left.compare(right) >= 0) ? new Value(1) : new Value(0);
            default:
                throw new RuntimeException("Hata: Bilinmeyen operatör");
        }
    }

    @Override
    public Value visit(VarDeclNode node) {
        String name = node.getName();
        Value value = node.getValue().accept(this);
        variables.put(name, value);
        return value;
    }

    @Override
    public Value visit(AssignmentNode node) {
        String name = node.getName();
        if (!variables.containsKey(name)) {
            throw new RuntimeException("Hata: '" + name + "' tanımlanmamış");
        }
        Value value = node.getValue().accept(this);
        variables.put(name, value);
        return value;
    }

    @Override
    public Value visit(PrintNode node) {
        Value value = node.getExpression().accept(this);
        output.append(value.asString()).append("\n");
        return null;
    }

    @Override
    public Value visit(IfNode node) {
        Value condition = node.getCondition().accept(this);

        // In Engerek, 0 is false, anything else is true
        if (condition.asFloat() != 0) {
            for (engerek.ast.Node stmt : node.getThenBody()) {
                stmt.accept(this);
            }
        } else if (node.getElseBody() != null) {
            for (engerek.ast.Node stmt : node.getElseBody()) {
                stmt.accept(this);
            }
        }
        return null;
    }

    @Override
    public Value visit(WhileNode node) {
        int iterations = 0;
        int MAX_LOOPS = 10000;

        while (node.getCondition().accept(this).asFloat() != 0) {
            iterations++;
            if (iterations > MAX_LOOPS) {
                throw new RuntimeException("Hata: Döngü limiti aşıldı (10000 iterasyon)");
            }

            for (engerek.ast.Node stmt : node.getBody()) {
                stmt.accept(this);
            }
        }
        return null;
    }

    @Override
    public Value visit(ForNode node) {
        int iterations = 0;
        int MAX_LOOPS = 10000;

        // Init
        if (node.getInit() != null) {
            node.getInit().accept(this);
        }

        // Condition check loop
        while (node.getCondition().accept(this).asFloat() != 0) {
            iterations++;
            if (iterations > MAX_LOOPS) {
                throw new RuntimeException("Hata: Döngü limiti aşıldı (10000 iterasyon)");
            }

            // Body
            for (engerek.ast.Node stmt : node.getBody()) {
                stmt.accept(this);
            }

            // Update
            if (node.getUpdate() != null) {
                node.getUpdate().accept(this);
            }
        }
        return null;
    }

}
