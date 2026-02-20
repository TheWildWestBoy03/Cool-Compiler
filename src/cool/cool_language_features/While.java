package cool.cool_language_features;

import cool.parser.ASTVisitor;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

public class While extends Expression {
    public Expression condition;
    public Expression whileBlock;

    public While(ParserRuleContext ctx, Token token, Expression condition, Expression whileBlock) {
        super(token, ctx);
        this.condition = condition;
        this.whileBlock = whileBlock;
    }

    public <T> T accept(ASTVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
