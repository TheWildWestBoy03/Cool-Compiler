package cool.cool_language_features;

import cool.parser.ASTVisitor;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

public class LetParam extends Expression {
    public Expression expression;
    public Token paramName;
    public Token paramType;
    public ID id;

    public LetParam(ParserRuleContext ctx, Token token, Token paramName, Token paramType, Expression paramExpression) {
        super(token, ctx);

        this.paramName = paramName;
        this.expression = paramExpression;
        this.paramType = paramType;
        this.id = new ID(ctx, paramName);
    }

    public <T> T accept(ASTVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
