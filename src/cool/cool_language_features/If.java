package cool.cool_language_features;

import cool.parser.ASTVisitor;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

public class If extends Expression {
    public Expression condition;
    public Expression thenExpr;
    public Expression elseExpr;

    public If(ParserRuleContext ctx, Token token, Expression condition, Expression thenExpr, Expression elseExpr) {
        super(token, ctx);
        this.condition = condition;
        this.thenExpr = thenExpr;
        this.elseExpr = elseExpr;
    }

    public <T> T accept(ASTVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
