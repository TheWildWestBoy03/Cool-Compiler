package cool.cool_language_features;

import cool.parser.ASTVisitor;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

import java.util.List;

public class MethodDef extends Feature {
    public List<Formal> formals;
    public Expression methodBlock;
    public Token methodName;
    public Token returningType;
    public ID id;

    public MethodDef(ParserRuleContext ctx, Token op, Token methodName, Token returningType, List<Formal> formals, Expression methodBlock) {
        super(op, ctx);
        this.methodName = methodName;
        this.returningType = returningType;
        this.formals = formals;
        this.methodBlock = methodBlock;
        this.id = new ID(ctx, op);
    }

    public <T> T accept(ASTVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
