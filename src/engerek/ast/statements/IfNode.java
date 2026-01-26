package engerek.ast.statements;

import engerek.ast.Node;
import engerek.ast.NodeVisitor;
import java.util.List;

/**
 * AST node representing an if-else conditional statement
 * (eğer...ise...değilse).
 */
public class IfNode extends Node {
    private Node condition;
    private List<Node> thenBody;
    private List<Node> elseBody; // Can be null if no else branch

    /**
     * Creates an if node.
     * 
     * @param condition The condition expression
     * @param thenBody  Statements to execute if condition is true
     * @param elseBody  Statements to execute if condition is false (can be null)
     */
    public IfNode(Node condition, List<Node> thenBody, List<Node> elseBody) {
        this.condition = condition;
        this.thenBody = thenBody;
        this.elseBody = elseBody;
    }

    /**
     * Gets the condition expression.
     * 
     * @return The condition node
     */
    public Node getCondition() {
        return condition;
    }

    /**
     * Gets the then body statements.
     * 
     * @return List of statements for then branch
     */
    public List<Node> getThenBody() {
        return thenBody;
    }

    /**
     * Gets the else body statements.
     * 
     * @return List of statements for else branch, or null if no else
     */
    public List<Node> getElseBody() {
        return elseBody;
    }

    @Override
    public <T> T accept(NodeVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
