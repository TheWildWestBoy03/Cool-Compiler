package cool.cool_language_features;

import cool.parser.ASTNode;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

public abstract class Feature extends ASTNode {
    Feature(Token op, ParserRuleContext context) {
        super(op, context);
    }
}
