package engerek.ast.statements;

import engerek.ast.Node;
import engerek.ast.NodeVisitor;
import java.util.List;

/**
 * AST node representing a for loop statement (için).
 */
public class ForNode extends Node {
    private Node init;
    private Node condition;
    private Node update;
    private List<Node> body;

    /**
     * Creates a for loop node.
     * 
     * @param init      Initialization statement
     * @param condition Loop condition
     * @param update    Update expression
     * @param body      Statements in the loop body
     */
    public ForNode(Node init, Node condition, Node update, List<Node> body) {
        this.init = init;
        this.condition = condition;
        this.update = update;
        this.body = body;
    }

    /**
     * Gets the initialization statement.
     * 
     * @return The init node
     */
    public Node getInit() {
        return init;
    }

    /**
     * Gets the loop condition.
     * 
     * @return The condition node
     */
    public Node getCondition() {
        return condition;
    }

    /**
     * Gets the update expression.
     * 
     * @return The update node
     */
    public Node getUpdate() {
        return update;
    }

    /**
     * Gets the loop body.
     * 
     * @return List of statements in the body
     */
    public List<Node> getBody() {
        return body;
    }

    @Override
    public <T> T accept(NodeVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
