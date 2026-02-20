package cool.cool_language_features;

import cool.parser.ASTVisitor;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

public class NewObjectExpression extends Expression {
    public Token newType;
    public ID id;

    public NewObjectExpression(ParserRuleContext ctx, Token op, Token newType) {
        super(op, ctx);
        this.newType = newType;
        this.id = new ID(ctx, newType);
    }

    public <T> T accept(ASTVisitor<T> visitor) {
        return visitor.visit(this);
    }

}
