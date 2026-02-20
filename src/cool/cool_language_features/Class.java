package cool.cool_language_features;

import cool.parser.ASTNode;
import cool.parser.ASTVisitor;
import cool.structures.Scope;
import cool.structures.symbols.ClassSymbol;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

import java.util.List;

public class Class extends ASTNode {
    public List<ASTNode> statements;
    public Token type;
    public Token inherits;
    public Scope scope;
    public ID id;
    public ClassSymbol inheritedScope;

    public Class(ParserRuleContext ctx, Token op, Token type, Token inherits, List<ASTNode> stmts) {
        super(op, ctx);
        this.statements = stmts;
        this.type = type;
        this.inherits = inherits;

        id = new ID(ctx, type);
    }

    public <T> T accept(ASTVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
