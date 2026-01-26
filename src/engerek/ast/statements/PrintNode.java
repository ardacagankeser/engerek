package engerek.ast.statements;

import engerek.ast.Node;
import engerek.ast.NodeVisitor;

/**
 * AST node representing a print statement (yazdır(expression)).
 */
public class PrintNode extends Node {
    private Node expression;

    /**
     * Creates a print node.
     * 
     * @param expression The expression to print
     */
    public PrintNode(Node expression) {
        this.expression = expression;
    }

    /**
     * Gets the expression to print.
     * 
     * @return The expression node
     */
    public Node getExpression() {
        return expression;
    }

    @Override
    public <T> T accept(NodeVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
