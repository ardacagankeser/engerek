package engerek.ast.statements;

import engerek.ast.Node;
import engerek.ast.NodeVisitor;

/**
 * AST node representing an assignment statement (x = value).
 */
public class AssignmentNode extends Node {
    private String name;
    private Node value;

    /**
     * Creates an assignment node.
     * 
     * @param name  Variable name
     * @param value New value expression
     */
    public AssignmentNode(String name, Node value) {
        this.name = name;
        this.value = value;
    }

    /**
     * Gets the variable name.
     * 
     * @return The variable name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the value expression.
     * 
     * @return The value expression node
     */
    public Node getValue() {
        return value;
    }

    @Override
    public <T> T accept(NodeVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
