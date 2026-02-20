package cool.parser;

import cool.cool_language_features.*;
import org.antlr.v4.runtime.Token;

public class PrintVisitor implements ASTVisitor<Void> {
    int indent = 0;

    void printIndent(String str) {
        for (int i = 0; i < indent; i++)
            System.out.print("  ");
        System.out.println(str);
    }

    @Override
    public Void visit(ID id) {
        printIndent(id.token.getText());
        return null;
    }

    @Override
    public Void visit(IntLiteral intLiteral) {
        printIndent("INT " + intLiteral.token.getText());
        return null;
    }

    @Override
    public Void visit(BoolLiteral boolLiteral) {
        printIndent("BOOL " + boolLiteral.token.getText());
        return null;
    }

    @Override
    public Void visit(FloatLiteral floatLiteral) {
        printIndent("FLOAT " + floatLiteral.token.getText());
        return null;
    }

    @Override
    public Void visit(If iff) {
        printIndent("if");
        indent++;

        iff.condition.accept(this);
        iff.thenExpr.accept(this);
        iff.elseExpr.accept(this);

        indent--;
        return null;
    }

    @Override
    public Void visit(While while_) {
        printIndent("while");
        indent++;

        while_.condition.accept(this);
        while_.whileBlock.accept(this);

        indent--;
        return null;
    }

    @Override
    public Void visit(Case case_) {
        printIndent("case");
        indent++;

        case_.discutionExpression.accept(this);

        for (var child : case_.caseBranches) {
            child.accept(this);
        }

        indent--;
        return null;
    }


    @Override
    public Void visit(Let let) {
        printIndent("let");
        indent++;

        for (ASTNode param : let.params) {
            printIndent("local");
            indent++;
            param.accept(this);
            indent--;
        }

        let.blockExpression.accept(this);
        indent--;
        return null;
    }

    @Override
    public Void visit(IsVoid isVoid) {
        printIndent("isvoid");
        indent++;
        isVoid.value.accept(this);

        indent--;
        return null;
    }

    @Override
    public Void visit(Arithmetic arithmetic) {
        printIndent(arithmetic.operator.getText());
        indent++;

        arithmetic.leftOperand.accept(this);
        arithmetic.rightOperand.accept(this);

        indent--;
        return null;
    }

    @Override
    public Void visit(Relational relational) {
        printIndent(relational.operator.getText());
        indent++;

        relational.leftOperand.accept(this);
        relational.rightOperand.accept(this);

        indent--;
        return null;
    }

    @Override
    public Void visit(NegatedExpression negatedExpression) {
        printIndent("not");
        indent++;
        negatedExpression.negatedExpression.accept(this);
        indent--;

        return null;
    }

    @Override
    public Void visit(TildedExpression tildedExpression) {
        printIndent("~");
        indent++;
        tildedExpression.expression.accept(this);
        indent--;

        return null;
    }

    @Override
    public Void visit(AssignExpr assignExpr) {
        printIndent("<-");

        indent++;
        printIndent(assignExpr.assigned.getText());
        assignExpr.value.accept(this);

        indent--;
        return null;
    }

    @Override
    public Void visit(Block block) {
        printIndent("block");
        indent++;

        if (block.blockExpressions != null) {
            block.blockExpressions.forEach((expression) -> {
                if (expression != null) {
                    expression.accept(this);
                }
            });
        }

        indent--;
        return null;
    }

    @Override
    public Void visit(StaticDispatchExpression staticDispatchExpression) {
        printIndent(".");
        indent++;

        if (staticDispatchExpression.value != null) {
            staticDispatchExpression.value.accept(this);
        }

        if (staticDispatchExpression.staticDispatchType != null) {
            printIndent(staticDispatchExpression.staticDispatchType.getText());
        }
        if (staticDispatchExpression.methodName != null) {
            printIndent(staticDispatchExpression.methodName.getText());
        }

        if (staticDispatchExpression.formals != null) {
            for (Expression expression : staticDispatchExpression.formals) {
                if (expression != null) {
                    expression.accept(this);
                }
            }
        }

        indent--;
        return null;
    }

    @Override
    public Void visit(ParensExpression parensExpression) {
        parensExpression.parensExpression.accept(this);
        return null;
    }

    @Override
    public Void visit(NewObjectExpression newObjectExpression) {
        printIndent(newObjectExpression.token.getText().toLowerCase());
        indent++;

        printIndent(newObjectExpression.newType.getText());
        indent--;
        return null;
    }

    @Override
    public Void visit(FieldDef fieldDef) {
        printIndent("attribute");
        indent++;

        printIndent(fieldDef.fieldName.getText());
        printIndent(fieldDef.fieldType.getText());

        if (fieldDef.fieldValue != null) {
            fieldDef.fieldValue.accept(this);
        }

        indent--;
        return null;
    }

    @Override
    public Void visit(MethodDef methodDef) {
        printIndent("method");
        indent++;

        printIndent(methodDef.methodName.getText());

        if (methodDef.formals != null) {
            methodDef.formals.forEach((formal) -> {
                if (formal != null) {
                    formal.accept(this);
                }
            });
        }

        printIndent(methodDef.returningType.getText());

        methodDef.methodBlock.accept(this);
        indent --;
        return null;
    }

    @Override
    public Void visit(ClassBlock classBlock) {
        if (classBlock.stmts != null) {
            classBlock.stmts.forEach((statement) -> {
                if (statement != null) {
                    statement.accept(this);
                }
            });
        }

        return null;
    }

    @Override
    public Void visit(cool.cool_language_features.Class class_) {
        printIndent(class_.getToken().getText());
        indent++;
        printIndent(class_.type.getText());

        if (class_.inherits != null) {
            printIndent(class_.inherits.getText());
        }

        if (class_.statements != null) {
            class_.statements.forEach((statement) -> {
                if (statement != null) {
                    statement.accept(this);
                }
            });
        }
        indent--;
        return null;
    }

    @Override
    public Void visit(Program program) {
        printIndent("program");
        indent++;

        program.statements.forEach((statement) -> {
            if (statement != null) {
                statement.accept(this);
            }
        });

        return null;
    }

    @Override
    public Void visit(CallExpression callExpression) {
        printIndent("implicit dispatch");
        indent++;

        printIndent(callExpression.token.getText());
        callExpression.actuals.forEach((actual) -> {
            if (actual != null) {
                actual.accept(this);
            }
        });

        indent--;
        return null;
    }

    @Override
    public Void visit(StringLiteral stringLiteral) {
        printIndent(stringLiteral.getToken().getText());
        return null;
    }

    @Override
    public Void visit(SelfLiteral selfLiteral) {
        printIndent(selfLiteral.getToken().getText());
        return null;
    }

    @Override
    public Void visit(Formal formal) {
        printIndent("formal");
        indent++;

        printIndent(formal.formalName.getText());
        printIndent(formal.formalType.getText());

        indent--;
        return null;
    }

    @Override
    public Void visit(LetParam letParam) {
        printIndent(letParam.paramName.getText());
        printIndent(letParam.paramType.getText());

        if (letParam.expression != null) {
            letParam.expression.accept(this);
        }

        return null;
    }

    @Override
    public Void visit(Newline newline) {
        printIndent(newline.token.getText());
        return null;
    }

    @Override
    public Void visit(CaseBranch caseBranch) {
        printIndent("case branch");
        indent++;

        if (caseBranch.variableType != null) {
            printIndent(caseBranch.variableType.getText());
        }

        if (caseBranch.variableName != null) {
            printIndent(caseBranch.variableName.getText());
        }

        caseBranch.caseBranchExpression.accept(this);

        indent--;
        return null;
    }
}
