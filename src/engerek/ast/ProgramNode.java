package engerek.ast;

import java.util.List;

/**
 * Root node of the Abstract Syntax Tree.
 * Represents a complete Engerek program containing a list of statements.
 */
public class ProgramNode extends Node {
    private List<Node> statements;

    /**
     * Creates a new program node with the given statements.
     * 
     * @param statements List of statement nodes in the program
     */
    public ProgramNode(List<Node> statements) {
        this.statements = statements;
    }

    /**
     * Gets the list of statements in this program.
     * 
     * @return List of statement nodes
     */
    public List<Node> getStatements() {
        return statements;
    }

    @Override
    public <T> T accept(NodeVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
