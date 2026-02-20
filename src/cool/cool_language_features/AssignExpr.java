package cool.cool_language_features;

import cool.parser.ASTVisitor;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

public class AssignExpr extends Expression {
    public Expression value;
    public Token assigned;
    public ID id;

    public AssignExpr(Token op, ParserRuleContext ctx, Token assigned, Expression value) {
        super(op, ctx);

        this.assigned = assigned;
        this.value = value;

        this.id = new ID(ctx, this.assigned);
    }

    public <T> T accept(ASTVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
