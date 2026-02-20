package cool.cool_language_features;

import cool.parser.ASTVisitor;
import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

public class Newline extends Expression {
    public Newline(ParserRuleContext ctx, Token token) {
        super(token, ctx);
    }

    public <T> T accept(ASTVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
