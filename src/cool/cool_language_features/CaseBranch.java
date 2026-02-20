package cool.cool_language_features;

import cool.parser.ASTVisitor;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

public class CaseBranch extends Expression {
    public Token variableName;
    public Token variableType;
    public Expression caseBranchExpression;
    public ID id;

    public CaseBranch(Token token, ParserRuleContext context, Token variableName, Token variableType, Expression caseBranchExpression) {
        super(token, context);

        this.variableName = variableName;
        this.variableType = variableType;
        this.caseBranchExpression = caseBranchExpression;

        this.id = new ID(ctx, token);
    }

    @Override
    public <T> T accept(ASTVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
