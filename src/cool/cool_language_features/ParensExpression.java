package cool.cool_language_features;

import cool.parser.ASTVisitor;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

public class ParensExpression extends Expression {

    public Expression parensExpression;

    public ParensExpression(ParserRuleContext ctx, Token op, Expression parensExpression) {
        super(op, ctx);
        this.parensExpression = parensExpression;
    }

    public <T> T accept(ASTVisitor<T> visitor) {
        return visitor.visit(this);
    }

}
