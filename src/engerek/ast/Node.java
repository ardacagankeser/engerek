package engerek.ast;

/**
 * Base class for all AST nodes in the Engerek language.
 * Uses the Visitor pattern for tree traversal and execution.
 */
public abstract class Node {
    /**
     * Accept method for the Visitor pattern.
     * Allows NodeVisitor implementations to process this node.
     * 
     * @param <T>     Return type of the visitor
     * @param visitor The visitor to accept
     * @return Result from the visitor's visit method
     */
    public abstract <T> T accept(NodeVisitor<T> visitor);
}
