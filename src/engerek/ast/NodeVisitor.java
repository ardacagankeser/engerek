package engerek.ast;

/**
 * Minimal visitor interface placeholder for AST nodes.
 * This is a temporary stub to allow Node.java to compile.
 * 
 * IMPORTANT: Task T-016 will:
 * - Move this to engerek.interpreter package
 * - Add visit methods for all node types
 */
public interface NodeVisitor<T> {
    // Visit methods will be added in T-016
    // Temporary stubs added as nodes are created to allow compilation
    T visit(ProgramNode node);

    T visit(engerek.ast.expressions.NumberNode node);

    T visit(engerek.ast.expressions.StringNode node);

    T visit(engerek.ast.expressions.IdentifierNode node);

    T visit(engerek.ast.expressions.BinaryOpNode node);

    T visit(engerek.ast.statements.VarDeclNode node);

    T visit(engerek.ast.statements.AssignmentNode node);

    T visit(engerek.ast.statements.PrintNode node);

    T visit(engerek.ast.statements.IfNode node);

    T visit(engerek.ast.statements.WhileNode node);

    T visit(engerek.ast.statements.ForNode node);
}
