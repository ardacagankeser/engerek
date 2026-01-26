package engerek.ast.expressions;

import engerek.ast.Node;
import engerek.ast.NodeVisitor;

/**
 * AST node representing a string literal.
 */
public class StringNode extends Node {
    private String value;

    /**
     * Creates a string node with the given value.
     * 
     * @param value The string value
     */
    public StringNode(String value) {
        this.value = value;
    }

    /**
     * Gets the string value.
     * 
     * @return The string value
     */
    public String getValue() {
        return value;
    }

    @Override
    public <T> T accept(NodeVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
