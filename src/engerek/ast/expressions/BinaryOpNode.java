package engerek.ast.expressions;

import engerek.ast.Node;
import engerek.ast.NodeVisitor;

/**
 * AST node representing a binary operation.
 */
public class BinaryOpNode extends Node {
    /**
     * Enum representing binary operators.
     */
    public enum Operator {
        ADD, // +
        SUB, // -
        MULT, // *
        DIV, // /
        MOD, // %
        EQ, // ==
        NEQ, // !=
        LT, // <
        GT, // >
        LTE, // <=
        GTE // >=
    }

    private Node left;
    private Operator operator;
    private Node right;

    /**
     * Creates a binary operation node.
     * 
     * @param left     Left operand
     * @param operator The operator
     * @param right    Right operand
     */
    public BinaryOpNode(Node left, Operator operator, Node right) {
        this.left = left;
        this.operator = operator;
        this.right = right;
    }

    /**
     * Gets the left operand.
     * 
     * @return The left operand node
     */
    public Node getLeft() {
        return left;
    }

    /**
     * Gets the operator.
     * 
     * @return The operator
     */
    public Operator getOperator() {
        return operator;
    }

    /**
     * Gets the right operand.
     * 
     * @return The right operand node
     */
    public Node getRight() {
        return right;
    }

    @Override
    public <T> T accept(NodeVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
