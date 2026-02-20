package cool.cool_language_features;

import cool.parser.ASTNode;
import cool.parser.ASTVisitor;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

import java.util.List;

public class ClassBlock extends ASTNode {
    public List<ASTNode> stmts;

    public ClassBlock(ParserRuleContext ctx, Token op, List<ASTNode> stmts) {
        super(op, ctx);
        this.stmts = stmts;
    }

    public <T> T accept(ASTVisitor<T> visitor) {
        return visitor.visit(this);
    }
}
