package cool.semantic;

import cool.cool_language_features.*;
import cool.cool_language_features.Class;
import cool.parser.*;
import cool.structures.DefaultScope;
import cool.structures.Scope;
import cool.structures.Symbol;
import cool.structures.SymbolTable;
import cool.structures.symbols.*;

import java.util.*;

public class DefinitionVisitor implements ASTVisitor<Void> {
    Scope currentScope = null;
    public LinkedHashMap<String, String> inheritanceRelationships;

    public DefinitionVisitor(Scope currentScope) {
        this.currentScope = currentScope;
        this.inheritanceRelationships = new LinkedHashMap<>();
        inheritanceRelationships.put("Int", "Object");
        inheritanceRelationships.put("Bool", "Object");
        inheritanceRelationships.put("String", "Object");
        inheritanceRelationships.put("IO", "Object");
    }

    public LinkedHashMap<String, String> getInheritanceRelationships() {
        return inheritanceRelationships;
    }

    @Override
    public Void visit(ID id) {
        id.setScope(currentScope);
        return null;
    }

    @Override
    public Void visit(IntLiteral intLiteral) {
        return null;
    }

    @Override
    public Void visit(BoolLiteral boolLiteral) {
        return null;
    }

    @Override
    public Void visit(FloatLiteral floatLiteral) {
        return null;
    }

    @Override
    public Void visit(If iff) {
        iff.condition.accept(this);
        iff.thenExpr.accept(this);
        iff.elseExpr.accept(this);

        return null;
    }

    @Override
    public Void visit(While while_) {
        while_.condition.accept(this);
        while_.whileBlock.accept(this);

        return null;
    }

    @Override
    public Void visit(Case case_) {
        case_.discutionExpression.accept(this);

        for (int i = 0; i < case_.caseBranches.size(); i++) {
            case_.caseBranches.get(i).accept(this);
        }

        return null;
    }

    @Override
    public Void visit(Let let) {
        List<ASTNode> formals = let.params;

        for (var formal : formals) {
            if ( ((LetParam) formal).expression != null) {
                ((LetParam) formal).expression.accept(this);
            }

            currentScope = new LetScope(currentScope);
            formal.accept(this);
        }

        let.blockExpression.accept(this);

        for (var formal : formals) {
            currentScope = currentScope.getParent();
        }

        return null;
    }

    @Override
    public Void visit(IsVoid isVoid) {
        return null;
    }

    @Override
    public Void visit(Arithmetic arithmetic) {
        arithmetic.leftOperand.accept(this);
        arithmetic.rightOperand.accept(this);

        return null;
    }

    @Override
    public Void visit(Relational relational) {
        relational.leftOperand.accept(this);

        if (!relational.leftOperand.error) {
            relational.rightOperand.accept(this);
        }

        return null;
    }

    @Override
    public Void visit(NegatedExpression negatedExpression) {
        negatedExpression.negatedExpression.accept(this);

        return null;
    }

    @Override
    public Void visit(TildedExpression tildedExpression) {
        tildedExpression.expression.accept(this);
        return null;
    }

    @Override
    public Void visit(AssignExpr assignExpr) {
        if (assignExpr.assigned.getText().equals("self")) {
            SymbolTable.error(assignExpr.getCtx(), assignExpr.assigned,
                    "Cannot assign to self");
            return null;
        }

        IdSymbol symbol = (IdSymbol) currentScope.lookup(assignExpr.assigned.getText());

        if (symbol != null) {
            assignExpr.id.setSymbol(symbol);
        }

        assignExpr.id.setScope(currentScope);
        assignExpr.value.accept(this);

        return null;
    }

    @Override
    public Void visit(Block block) {
        for (Expression blockExpression : block.blockExpressions) {
            currentScope = new DefaultScope(currentScope);
            blockExpression.accept(this);
            currentScope = currentScope.getParent();
        }
        return null;
    }

    @Override
    public Void visit(StaticDispatchExpression staticDispatchExpression) {
        staticDispatchExpression.value.accept(this);
        staticDispatchExpression.formals.forEach(stmt -> stmt.accept(this));
        staticDispatchExpression.id.setScope(currentScope);
        return null;
    }

    @Override
    public Void visit(ParensExpression parensExpression) {
        parensExpression.parensExpression.accept(this);
        return null;
    }

    @Override
    public Void visit(NewObjectExpression newObjectExpression) {
        newObjectExpression.id.setScope(currentScope);

        return null;
    }

    @Override
    public Void visit(FieldDef fieldDef) {
        var symbol = new IdSymbol(fieldDef.fieldName.getText(), fieldDef.fieldType.getText());
        ClassSymbol classSymbol = (ClassSymbol) currentScope;

        if (symbol.getName().equalsIgnoreCase("self")) {
            fieldDef.error = true;
            SymbolTable.error(fieldDef.getCtx(), fieldDef.getToken(),"Class " + classSymbol.getName() + " has attribute with illegal name self");
        }

        if (!currentScope.add(symbol)) {
            fieldDef.error = true;
            SymbolTable.error(fieldDef.getCtx(), fieldDef.getToken(), "Class " + classSymbol.getName() + " redefines attribute " + fieldDef.fieldName.getText());
        }

        symbol.setType(fieldDef.fieldType.getText());
        fieldDef.id.setSymbol((IdSymbol) symbol);
        fieldDef.id.setScope(currentScope);

        if (fieldDef.fieldValue != null) {
            fieldDef.fieldValue.accept(this);
        }

        return null;
    }

    @Override
    public Void visit(MethodDef methodDef) {
        var methodSymbol = new MethodSymbol(methodDef.methodName.getText(), currentScope, methodDef.returningType.getText(),
                                methodDef.formals.size());

        if (!currentScope.add(methodSymbol)) {
            SymbolTable.error(methodDef.getCtx(), methodDef.getToken(), "Class " + currentScope.toString() + " redefines method " + methodSymbol.getName());
            methodDef.error = true;
            return null;
        }

        methodSymbol.setType(methodDef.returningType.getText());
        currentScope = methodSymbol;

        methodDef.id.setSymbol(methodSymbol);
        methodDef.id.setScope(currentScope);

        methodDef.formals.forEach(formal -> formal.accept(this));
        methodDef.methodBlock.accept(this);
        currentScope = currentScope.getParent();

        return null;
    }

    @Override
    public Void visit(ClassBlock classBlock) {
        if (classBlock.stmts != null) {
            for (var expression : classBlock.stmts) {
                expression.accept(this);
            }
        }

        return null;
    }

    @Override
    public Void visit(Class class_) {
        var classSymbol = new ClassSymbol(class_.type.getText(), currentScope, class_.type);

        if (classSymbol.getName().equalsIgnoreCase("self") || classSymbol.getName().equalsIgnoreCase("SELF_TYPE")) {
            if (classSymbol.getName().equalsIgnoreCase("SELF_TYPE")) {
                SymbolTable.error(class_.getCtx(), class_.type, "Class has illegal name SELF_TYPE");
            } else {
                SymbolTable.error(class_.getCtx(), class_.type, "Class has illegal name self");
            }
        }

        if (class_.inherits != null) {
            if (class_.inherits.getText().equals("Int") || class_.inherits.getText().equals("String")
                || class_.inherits.getText().equals("SELF_TYPE") || class_.inherits.getText().equals("Bool")) {
                SymbolTable.error(class_.getCtx(), class_.inherits, "Class " + classSymbol.getName() + " has illegal parent " + class_.inherits.getText());
            }

            inheritanceRelationships.put(class_.type.getText(), class_.inherits.getText());
        } else {
            inheritanceRelationships.put(class_.type.getText(), "Object");
        }

        if (!currentScope.add(classSymbol)) {
            SymbolTable.error(class_.getCtx(), class_.type, "Class " + class_.type.getText() + " is redefined");
        }

        currentScope = classSymbol;
        class_.id.setScope(currentScope);
        class_.id.setSymbol((ClassSymbol) classSymbol);

        for (var stmt : class_.statements) {
            if (stmt != null) {
                stmt.accept(this);
            }
        }
        currentScope = currentScope.getParent();

        return null;
    }

    @Override
    public Void visit(Program program) {
        for (var stmt : program.statements) {
            if (stmt != null) {
                stmt.accept(this);
            }
        }

        return null;
    }

    @Override
    public Void visit(CallExpression callExpression) {
        callExpression.actuals.forEach(stmt -> stmt.accept(this));
        callExpression.id.setScope(currentScope);

        return null;
    }

    @Override
    public Void visit(StringLiteral stringLiteral) {
        return null;
    }

    @Override
    public Void visit(SelfLiteral selfLiteral) {
        Scope currScope = currentScope;

        while (!(currScope instanceof ClassSymbol)) {
            currScope = currScope.getParent();
        }

        selfLiteral.id.setScope(currScope);
        return null;
    }

    @Override
    public Void visit(Formal formal) {
        if (formal.formalName.getText().equalsIgnoreCase("self")) {
            MethodSymbol methodSymbol = (MethodSymbol) currentScope;
            ClassSymbol classSymbol = (ClassSymbol) currentScope.getParent();
            SymbolTable.error(formal.getCtx(), formal.formalName, "Method " + methodSymbol.getName() + " of class " + classSymbol.getName() + " has formal parameter with illegal name self");
            return null;
        } else if (formal.formalType.getText().equalsIgnoreCase("SELF_TYPE")) {
            MethodSymbol methodSymbol = (MethodSymbol) currentScope;
            ClassSymbol classSymbol = (ClassSymbol) currentScope.getParent();
            SymbolTable.error(formal.getCtx(), formal.formalType, "Method " + methodSymbol.getName() + " of class " + classSymbol.getName() + " has formal parameter " + formal.formalName.getText() + " with illegal type SELF_TYPE");
            return null;
        } else {
            var symbol = new IdSymbol(formal.formalName.getText(), formal.formalType.getText());

            if (!currentScope.add(symbol)) {
                MethodSymbol methodSymbol = (MethodSymbol) currentScope;
                ClassSymbol classSymbol = (ClassSymbol) currentScope.getParent();
                SymbolTable.error(formal.getCtx(), formal.getToken(), "Method " + methodSymbol.getName() + " of class " + classSymbol.getName() + " redefines formal parameter " + formal.formalName.getText());
                return null;
            }

            symbol.setType(formal.formalType.getText());
            formal.id.setSymbol(symbol);
            formal.id.setScope(currentScope);
        }
        return null;
    }

    @Override
    public Void visit(LetParam letParam) {
        if (letParam.paramName.getText().equals("self")) {
            SymbolTable.error(letParam.getCtx(), letParam.getToken(), "Let variable has illegal name self");
        }

        var symbol = new IdSymbol(letParam.paramName.getText(), letParam.paramType.getText());

        if (!currentScope.add(symbol)) {
            SymbolTable.error(letParam.getCtx(), letParam.getToken(), "Id" + letParam.paramName.getText() + " redefined!");
            return null;
        }

        symbol.setType(letParam.paramType.getText());
        letParam.id.setScope(currentScope);
        letParam.id.setSymbol(symbol);

        return null;
    }

    @Override
    public Void visit(Newline newline) {
        return null;
    }

    @Override
    public Void visit(CaseBranch caseBranch) {
        currentScope = new CaseBranchSymbol("case_branch", currentScope, caseBranch.variableType.getText());

        if (caseBranch.variableName.getText().equalsIgnoreCase("self")) {
            SymbolTable.error(caseBranch.getCtx(), caseBranch.variableName, "Case variable has illegal name self");
            return null;
        } else if (caseBranch.variableType.getText().equalsIgnoreCase("SELF_TYPE")) {
            SymbolTable.error(caseBranch.getCtx(), caseBranch.variableType, "Case variable " + caseBranch.variableName.getText() + " has illegal type SELF_TYPE");
            return null;
        } else if (!currentScope.add(new IdSymbol(caseBranch.variableName.getText(), caseBranch.variableType.getText()))) {
            SymbolTable.error(caseBranch.getCtx(), caseBranch.variableName, "Case variable " + caseBranch.variableName.getText() + " is redefined!");
            return null;
        }

        caseBranch.id.setSymbol((IdSymbol) currentScope);
        caseBranch.id.setScope(currentScope);

        caseBranch.caseBranchExpression.accept(this);
        currentScope = currentScope.getParent();

        return null;
    }
}
