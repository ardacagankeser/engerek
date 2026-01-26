package engerek.ast.expressions;

import engerek.ast.Node;
import engerek.ast.NodeVisitor;

/**
 * AST node representing a number literal (integer or float).
 */
public class NumberNode extends Node {
    private Object value; // Integer or Double
    private boolean isFloat;

    /**
     * Creates a number node with an integer value.
     * 
     * @param value The integer value
     */
    public NumberNode(int value) {
        this.value = value;
        this.isFloat = false;
    }

    /**
     * Creates a number node with a float value.
     * 
     * @param value The double value
     */
    public NumberNode(double value) {
        this.value = value;
        this.isFloat = true;
    }

    /**
     * Gets the numeric value.
     * 
     * @return The value as Integer or Double
     */
    public Object getValue() {
        return value;
    }

    /**
     * Checks if this number is a float.
     * 
     * @return true if float, false if integer
     */
    public boolean isFloat() {
        return isFloat;
    }

    @Override
    public <T> T accept(NodeVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
