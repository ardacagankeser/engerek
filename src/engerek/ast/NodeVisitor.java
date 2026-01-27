package engerek.ast;

import engerek.ast.expressions.BinaryOpNode;
import engerek.ast.expressions.IdentifierNode;
import engerek.ast.expressions.NumberNode;
import engerek.ast.expressions.StringNode;
import engerek.ast.statements.AssignmentNode;
import engerek.ast.statements.ForNode;
import engerek.ast.statements.IfNode;
import engerek.ast.statements.PrintNode;
import engerek.ast.statements.VarDeclNode;
import engerek.ast.statements.WhileNode;

/**
 * Visitor interface for the Abstract Syntax Tree.
 * Implements the Visitor pattern to separate algorithms from the object structure.
 * 
 * @param <T> The return type of the visit methods.
 */
public interface NodeVisitor<T> {
    T visit(ProgramNode node);
    
    // Expressions
    T visit(NumberNode node);
    T visit(StringNode node);
    T visit(IdentifierNode node);
    T visit(BinaryOpNode node);
    
    // Statements
    T visit(VarDeclNode node);
    T visit(AssignmentNode node);
    T visit(PrintNode node);
    T visit(IfNode node);
    T visit(WhileNode node);
    T visit(ForNode node);
}
