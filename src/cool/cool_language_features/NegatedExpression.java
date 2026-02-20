package cool.cool_language_features;

import cool.parser.ASTVisitor;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

public class NegatedExpression extends Expression {
    public Expression negatedExpression;

    public NegatedExpression(ParserRuleContext ctx, Token op, Expression negatedExpression) {
        super(op, ctx);
        this.negatedExpression = negatedExpression;
    }

    public <T> T accept(ASTVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
