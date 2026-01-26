package engerek.ast.statements;

import engerek.ast.Node;
import engerek.ast.NodeVisitor;

/**
 * AST node representing a variable declaration statement (tanım x = value).
 */
public class VarDeclNode extends Node {
    private String name;
    private Node value;

    /**
     * Creates a variable declaration node.
     * 
     * @param name  Variable name
     * @param value Initializer expression
     */
    public VarDeclNode(String name, Node value) {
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
     * Gets the initializer expression.
     * 
     * @return The initializer expression node
     */
    public Node getValue() {
        return value;
    }

    @Override
    public <T> T accept(NodeVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
