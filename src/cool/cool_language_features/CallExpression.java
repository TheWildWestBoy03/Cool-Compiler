package cool.cool_language_features;

import cool.parser.ASTVisitor;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

import java.util.List;

public class CallExpression extends Expression {
    public List<Expression> actuals;
    public Token methodName;
    public ID id;

    public CallExpression(Token token, Token methodName, ParserRuleContext ctx, List<Expression> actuals) {
        super(token, ctx);
        this.methodName = methodName;
        this.actuals = actuals;
        this.id = new ID(ctx, token);
    }

    public <T> T accept(ASTVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
