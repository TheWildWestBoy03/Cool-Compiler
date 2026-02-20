package cool.cool_language_features;

import cool.parser.ASTVisitor;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

public class SelfLiteral extends Expression {
    public ID id;
    public SelfLiteral(ParserRuleContext ctx, Token token) {
        super(token, ctx);
        id = new ID(ctx, token);
    }

    public <T> T accept(ASTVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
