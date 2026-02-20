package cool.cool_language_features;

import cool.parser.ASTVisitor;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

public class FieldDef extends Feature {
    public Expression fieldValue;
    public Token fieldName;
    public Token fieldType;
    public ID id;
    public FieldDef(ParserRuleContext ctx, Token token, Expression fieldValue, Token fieldName, Token fieldType) {
        super(token, ctx);
        this.fieldValue = fieldValue;
        this.fieldName = fieldName;
        this.fieldType = fieldType;
        this.id = new ID(ctx, fieldName);
    }

    public <T> T accept(ASTVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
