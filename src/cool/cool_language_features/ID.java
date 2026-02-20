package cool.cool_language_features;

import cool.parser.ASTVisitor;
import cool.structures.Scope;
import cool.structures.symbols.IdSymbol;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

public class ID extends Expression {
    public Scope scope;
    public IdSymbol idSymbol;

    public ID(ParserRuleContext ctx, Token token) {
        super(token, ctx);
    }

    public void setSymbol(IdSymbol idSymbol) {
        this.idSymbol = idSymbol;
    }

    public IdSymbol getSymbol() {
        return idSymbol;
    }

    public void setScope(Scope scope) {
        this.scope = scope;
    }

    public Scope getScope() {
        return scope;
    }

    public <T> T accept(ASTVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
