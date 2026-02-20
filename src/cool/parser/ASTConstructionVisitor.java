package cool.parser;

import cool.cool_language_features.*;
import cool.cool_language_features.Class;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class ASTConstructionVisitor extends cool.parser.CoolParserBaseVisitor<ASTNode> {
    public ASTNode visitProgram(cool.parser.CoolParser.ProgramContext ctx) {
        LinkedList<ASTNode> nodes = new LinkedList<>();

        for (var child : ctx.children) {
            if (child != null) {
                ASTNode node = (ASTNode) visit(child);
//                node.debugStr = child.getText();
                nodes.add(node);
            }
        }

        return new Program(
                ctx,
                ctx.start,
                nodes
        );
    }

    public ASTNode visitId(cool.parser.CoolParser.IdContext ctx) {
        return new ID(ctx,
                ctx.ID().getSymbol()
        );
    }

    public ASTNode visitCaseVariable(CoolParser.CaseVariableContext ctx) {
        return new CaseBranch(ctx.caseVariableName, ctx, ctx.caseVariableName, ctx.caseVariableType, (Expression) visit(ctx.caseBranchExpression));
    }

    public ASTNode visitClass(cool.parser.CoolParser.ClassContext ctx) {
        List<ASTNode> nodes = new LinkedList<>();

        for (var child : ctx.children) {
            if (child != null) {
                ASTNode node = (ASTNode) visit(child);
//                node.debugStr = child.getText();
                nodes.add(node);
            }
        }

        return new Class(ctx, ctx.start, ctx.type, ctx.inherits, nodes);
    }

    public ASTNode visitClassblock(cool.parser.CoolParser.ClassblockContext ctx) {
        List<ASTNode> nodes = new LinkedList<>();

        if (ctx.children == null) {
            return new ClassBlock(ctx, ctx.start, null);
        }
        for (var child : ctx.children) {
            if (child != null) {
                if (visit(child) != null) {
                    ASTNode node = (ASTNode) visit(child);
                    nodes.add(node);
                }
            }
        }

        return new ClassBlock(ctx, ctx.start, nodes);
    }

    public ASTNode visitMethodDef(cool.parser.CoolParser.MethodDefContext ctx) {
        List<Formal> nodes = new LinkedList<>();

        for (var child : ctx.formals) {
            if (child != null) {
                nodes.add((Formal) visit(child));
            }
        }

        return new MethodDef(
                ctx,
                ctx.start,
                ctx.methodName,
                ctx.returningType,
                nodes,
                (Expression) visit(ctx.methodBlock)
        );
    }

    public ASTNode visitFieldDef(cool.parser.CoolParser.FieldDefContext ctx) {
        if (ctx.fieldValue == null) {
            return new FieldDef (
                    ctx,
                    ctx.start,
                    null,
                    ctx.fieldName,
                    ctx.fieldType
            );
        }

        return new FieldDef (
                ctx,
                ctx.start,
                (Expression) visit(ctx.fieldValue),
                ctx.fieldName,
                ctx.fieldType
        );
    }

    public ASTNode visitFormal(cool.parser.CoolParser.FormalContext ctx) {
        return new Formal(
                ctx,
                ctx.start,
                ctx.formalName,
                ctx.formalType
        );
    }

    public ASTNode visitBlock(cool.parser.CoolParser.BlockContext ctx) {
        List<Expression> blockExpressions = new ArrayList<>();

        for (cool.parser.CoolParser.ExprContext expr : ctx.blockExprs) {
            blockExpressions.add((Expression) visit(expr));
        }

        return new Block(
                ctx.start,
                ctx,
                blockExpressions
        );
    }

    public ASTNode visitRelational(cool.parser.CoolParser.RelationalContext ctx) {
        return new Relational(
                ctx,
                ctx.start,
                ctx.op,
                (Expression) visit(ctx.leftOperand),
                (Expression) visit(ctx.rightOperand)
        );
    }

    public ASTNode visitTildeOperation(cool.parser.CoolParser.TildeOperationContext ctx) {
        return new TildedExpression(
                ctx,
                ctx.start,
                (Expression) visit(ctx.reversedExpression)
        );
    }

    public ASTNode visitBoolExpression(cool.parser.CoolParser.BoolExpressionContext ctx) {
        return new BoolLiteral(ctx.BOOL().getSymbol(), ctx);
    }

    public ASTNode visitIsvoid(cool.parser.CoolParser.IsvoidContext ctx) {
        return new IsVoid(ctx, ctx.start, (Expression) visit(ctx.discutionExpr));
    }

    public ASTNode visitLetBlock(cool.parser.CoolParser.LetBlockContext ctx) {
        List<ASTNode> params = new ArrayList<>();

        for (var child : ctx.letParam()) {
            params.add((ASTNode) visit(child));
        }

        return new Let (
                ctx,
            ctx.start,
            params,
            (Expression) visit(ctx.letBlock)
        );
    }

    public ASTNode visitNewLine(cool.parser.CoolParser.NewLineContext ctx) {
        return new Newline(ctx, ctx.NEW_LINE().getSymbol());
    }

    public ASTNode visitLetParam(cool.parser.CoolParser.LetParamContext ctx) {
        if (ctx.letValue != null) {
            return new LetParam(
                    ctx,
                    ctx.start,
                    ctx.varName,
                    ctx.varType,
                    (Expression) visit(ctx.letValue)
            );
        } else {
            return new LetParam(
                    ctx,
                    ctx.start,
                    ctx.varName,
                    ctx.varType,
                    null
            );
        }
    }

    public ASTNode visitWhile(cool.parser.CoolParser.WhileContext ctx) {
        return new While(
                ctx,
                ctx.start,
                (Expression) visit(ctx.cond),
                (Expression) visit(ctx.whileBlock)
        );
    }

    public ASTNode visitNotExpression(cool.parser.CoolParser.NotExpressionContext ctx) {
        return new NegatedExpression(
                ctx,
                ctx.start,
                (Expression) visit(ctx.negatedExpression)
        );
    }

    public ASTNode visitIntegerExpression(cool.parser.CoolParser.IntegerExpressionContext ctx) {
        return new IntLiteral(ctx, ctx.NUMBER().getSymbol());
    }

    public ASTNode visitSelf(CoolParser.SelfContext ctx) {
        return new SelfLiteral(ctx, ctx.SELF().getSymbol());
    }

    public ASTNode visitCall(cool.parser.CoolParser.CallContext ctx) {
        List<Expression> actuals = new ArrayList<>();

        for (cool.parser.CoolParser.ExprContext exprContext : ctx.expr()) {
            actuals.add((Expression) visit(exprContext));
        }

        return new CallExpression(
                ctx.start,
                ctx.methodName,
                ctx,
                actuals
        );
    }

    public ASTNode visitStringExpression(cool.parser.CoolParser.StringExpressionContext ctx) {
        return new StringLiteral(ctx, ctx.STRING().getSymbol());
    }

    public ASTNode visitDispatch(CoolParser.DispatchContext ctx) {
        List<Expression> formals = new ArrayList<>();

        for (cool.parser.CoolParser.ExprContext exprContext : ctx.formals) {
            formals.add((Expression) visit(exprContext));
        }

        return new StaticDispatchExpression(
                ctx,
                ctx.start,
                ctx.methodName,
                ctx.staticDispatchToken,
                ctx.staticDispatchType,
                ctx.staticDispatchToken,
                (Expression) visit(ctx.callerObject),
                formals
        );
    }

    public ASTNode visitParamsExpression(cool.parser.CoolParser.ParamsExpressionContext ctx) {
        return new ParensExpression(
                ctx,
                ctx.start,
                (Expression) visit(ctx.parenExpr)
        );
    }

    public ASTNode visitNewObject(cool.parser.CoolParser.NewObjectContext ctx) {
        return new NewObjectExpression(
                ctx,
                ctx.start,
                ctx.newType
        );
    }

    public ASTNode visitIf(cool.parser.CoolParser.IfContext ctx) {
        return new If(
                ctx,
                ctx.start,
                (Expression) visit(ctx.cond),
                (Expression) visit(ctx.thenBranch),
                (Expression) visit(ctx.elseBranch)
        );
    }

    public ASTNode visitCase(cool.parser.CoolParser.CaseContext ctx) {
        List<ASTNode> caseBranches = new ArrayList<>();

        for (CoolParser.CaseVariableContext caseVariable : ctx.caseVariables) {
            caseBranches.add((Expression) visit(caseVariable));
        }

        return new Case(
                ctx,
                ctx.start,
                caseBranches,
                (Expression) visit(ctx.discution)
        );
    }
    public ASTNode visitArithmetic(cool.parser.CoolParser.ArithmeticContext ctx) {
        return new Arithmetic(
                ctx.start,
                ctx,
                ctx.op,
                (Expression) visit(ctx.leftOperand),
                (Expression) visit(ctx.rightOperand)
        );
    }

    public ASTNode visitAssign(cool.parser.CoolParser.AssignContext ctx) {
        return new AssignExpr(
                ctx.start,
                ctx,
                ctx.assigned,
                (Expression) visit(ctx.value)
        );
    }
}
