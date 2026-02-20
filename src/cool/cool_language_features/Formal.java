package cool.cool_language_features;

import cool.parser.ASTNode;
import cool.parser.ASTVisitor;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

public class Formal extends ASTNode {
    public Token formalName;
    public Token formalType;
    public ID id;

    public Formal(ParserRuleContext ctx, Token op, Token formalName, Token formalType) {
        super(op, ctx);
        this.formalName = formalName;
        this.formalType = formalType;
        this.id = new ID(ctx, op);
    }

    public <T> T accept(ASTVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
