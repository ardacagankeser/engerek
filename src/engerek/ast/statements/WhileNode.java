package engerek.ast.statements;

import engerek.ast.Node;
import engerek.ast.NodeVisitor;
import java.util.List;

/**
 * AST node representing a while loop statement (iken).
 */
public class WhileNode extends Node {
    private Node condition;
    private List<Node> body;

    /**
     * Creates a while loop node.
     * 
     * @param condition The loop condition
     * @param body      Statements in the loop body
     */
    public WhileNode(Node condition, List<Node> body) {
        this.condition = condition;
        this.body = body;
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
