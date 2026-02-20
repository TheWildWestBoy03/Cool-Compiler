package cool.cool_language_features;

import cool.parser.ASTNode;
import cool.parser.ASTVisitor;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

import java.util.List;

public class Program extends ASTNode {
    public List<ASTNode> statements;

    public Program(ParserRuleContext ctx, Token op, List<ASTNode> statements) {
        super(op, ctx);
        this.statements = statements;
    }

    public <T> T accept(ASTVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
