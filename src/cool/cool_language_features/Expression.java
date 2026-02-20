package cool.cool_language_features;

import cool.parser.ASTNode;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

public abstract class Expression extends ASTNode {
    Expression(Token token, ParserRuleContext context) {
        super(token, context);
    }
}
