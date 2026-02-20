package cool.cool_language_features;

import cool.parser.ASTNode;
import cool.parser.ASTVisitor;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

import java.util.List;

public class Let extends Expression {
    public List<ASTNode> params;
    public Expression blockExpression;

    public Let(ParserRuleContext ctx, Token token, List<ASTNode> params, Expression blockExpression) {
        super(token, ctx);

        this.params = params;
        this.blockExpression = blockExpression;
    }

    public <T> T accept(ASTVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
