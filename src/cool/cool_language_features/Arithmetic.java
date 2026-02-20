package cool.cool_language_features;

import cool.parser.ASTVisitor;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

public class Arithmetic extends Expression {
    public Expression leftOperand;
    public Expression rightOperand;
    public Token operator;

    public Arithmetic(Token op, ParserRuleContext ctx, Token operator, Expression leftOperand, Expression rightOperand) {
        super(op, ctx);

        this.operator = operator;
        this.leftOperand = leftOperand;
        this.rightOperand = rightOperand;
    }

    public <T> T accept(ASTVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
