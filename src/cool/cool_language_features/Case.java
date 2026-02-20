package cool.cool_language_features;

import cool.parser.ASTNode;
import cool.parser.ASTVisitor;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

import java.util.List;

public class Case extends Expression {
    public Expression discutionExpression;
    public List<ASTNode> caseBranches;

    public Case(ParserRuleContext ctx, Token token, List<ASTNode> children, Expression discutionExpression) {
        super(token, ctx);

        this.caseBranches = children;
        this.discutionExpression = discutionExpression;
    }

    public <T> T accept(ASTVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
