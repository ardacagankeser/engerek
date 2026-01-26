package engerek.ast.expressions;

import engerek.ast.Node;
import engerek.ast.NodeVisitor;

/**
 * AST node representing an identifier (variable reference).
 */
public class IdentifierNode extends Node {
    private String name;

    /**
     * Creates an identifier node with the given variable name.
     * 
     * @param name The variable name
     */
    public IdentifierNode(String name) {
        this.name = name;
    }

    /**
     * Gets the variable name.
     * 
     * @return The variable name
     */
    public String getName() {
        return name;
    }

    @Override
    public <T> T accept(NodeVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
