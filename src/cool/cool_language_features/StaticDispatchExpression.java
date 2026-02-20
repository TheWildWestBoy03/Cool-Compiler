package cool.cool_language_features;

import cool.parser.ASTVisitor;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

import java.util.List;

public class StaticDispatchExpression extends Expression {

    public Expression value;
    public List<Expression> formals;
    public Token methodName;
    Token staticDispatchName;
    public Token staticDispatchType;
    Token staticDispatchToken;
    public ID id;

    public StaticDispatchExpression(ParserRuleContext ctx,
                                    Token op,
                                    Token methodName,
                                    Token staticDispatchName,
                                    Token staticDispatchType,
                                    Token staticDispatchToken,
                                    Expression value,
                                    List<Expression> formals) {
        super(op, ctx);
        this.value = value;
        this.formals = formals;
        this.staticDispatchToken = staticDispatchToken;
        this.staticDispatchName = staticDispatchName;
        this.staticDispatchType = staticDispatchType;
        this.methodName = methodName;
        this.id = new ID(ctx, methodName);
    }

    public <T> T accept(ASTVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
