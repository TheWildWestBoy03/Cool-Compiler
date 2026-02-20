package cool.cool_language_features;

import cool.parser.ASTVisitor;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

import java.util.List;

public class Block extends Expression {
    public List<Expression> blockExpressions;

    public Block(Token token, ParserRuleContext ctx, List<Expression> blockExpressions) {
        super(token, ctx);
        this.blockExpressions = blockExpressions;
    }

    public <T> T accept(ASTVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
