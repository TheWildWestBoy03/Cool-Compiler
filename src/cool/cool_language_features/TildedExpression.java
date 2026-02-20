package cool.cool_language_features;

import cool.parser.ASTVisitor;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

public class TildedExpression extends Expression {
    public Expression expression;

    public TildedExpression(ParserRuleContext ctx, Token op, Expression expression) {
        super(op, ctx);
        this.expression = expression;
    }

    public <T> T accept(ASTVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
