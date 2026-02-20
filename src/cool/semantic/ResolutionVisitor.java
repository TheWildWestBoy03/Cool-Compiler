package cool.semantic;

import cool.cool_language_features.*;
import cool.cool_language_features.Class;
import cool.parser.ASTVisitor;
import cool.structures.Scope;
import cool.structures.Symbol;
import cool.structures.SymbolTable;
import cool.structures.symbols.ClassSymbol;
import cool.structures.symbols.IdSymbol;
import cool.structures.symbols.MethodSymbol;

import javax.swing.plaf.synth.SynthOptionPaneUI;
import java.lang.reflect.Method;
import java.util.*;

public class ResolutionVisitor implements ASTVisitor<Symbol> {
    public LinkedHashMap<String, String> inheritanceRelationships;

    public ResolutionVisitor(LinkedHashMap<String, String> inheritanceRelationships) {
        this.inheritanceRelationships = inheritanceRelationships;
    }

    @Override
    public Symbol visit(ID id) {
        if (id.getScope() == null) {
            return null;
        }
        var symbol = id.getScope().lookup(id.getToken().getText());

        if (symbol == null) {
            id.error = true;
            SymbolTable.error(id.getCtx(), id.getToken(), "Undefined identifier " + id.getToken().getText());
            return null;
        }

        id.setSymbol((IdSymbol) symbol);
        return id.getSymbol();
    }

    @Override
    public Symbol visit(IntLiteral intLiteral) {
        return new IdSymbol("Integer", "Int");
    }

    @Override
    public Symbol  visit(BoolLiteral boolLiteral) {
        return new IdSymbol("Bool", "Bool");
    }

    @Override
    public Symbol visit(FloatLiteral floatLiteral) {
        return new IdSymbol("Float", "Float");
    }

    @Override
    public Symbol visit(If iff) {
        Symbol conditionSymbolType = iff.condition.accept(this);

        if (conditionSymbolType != null) {
            String conditionType = conditionSymbolType.getType();

            if (!conditionType.equals("Bool")) {
                SymbolTable.error(iff.getCtx(), iff.condition.getToken(),
                        "If condition has type " + conditionType + " instead of Bool");
                return new IdSymbol("Object", "Object");
            } else {
                Symbol thenTypeSymbol = iff.thenExpr.accept(this);
                Symbol elseTypeSymbol = iff.elseExpr.accept(this);
                String thenType = null, elseType = null;

                if (thenTypeSymbol != null) {
                    thenType = thenTypeSymbol.getType();
                }

                if (elseTypeSymbol != null) {
                    elseType = elseTypeSymbol.getType();
                }

                String ifType = computeLCA(thenType, elseType);
                return new IdSymbol(ifType, ifType);
            }
        }

        return new IdSymbol("Object", "Object");
    }

    @Override
    public Symbol visit(While while_) {
        Symbol conditionSymbol = while_.condition.accept(this);

        if (!Objects.equals(Optional.ofNullable(conditionSymbol).map(Symbol::getType).orElse(null), "Bool")) {
            SymbolTable.error(while_.getCtx(), while_.condition.getToken(), "While condition has type " + Optional.ofNullable(conditionSymbol).map(Symbol::getType).orElse(null) + " instead of Bool");
        }

        return new IdSymbol("Object", "Object");
    }

    @Override
    public Symbol visit(Case case_) {
        Symbol typeSymbol = case_.discutionExpression.accept(this);
        List<String> caseTypes = new ArrayList<>();

        for (int i = 0; i < case_.caseBranches.size(); i++) {
            Symbol branchTypeSymbol = case_.caseBranches.get(i).accept(this);
            String branchType = null;

            if (branchTypeSymbol != null) {
                caseTypes.add(branchTypeSymbol.getType());
            }
        }

        for (int i = 0; i < caseTypes.size() - 1; i++) {
            String firstType = caseTypes.get(i);
            String secondType = caseTypes.get(i + 1);

            caseTypes.set(i + 1, computeLCA(firstType, secondType));
        }

        if (!caseTypes.isEmpty()) {
            return new IdSymbol(caseTypes.get(caseTypes.size() - 1), caseTypes.get(caseTypes.size() - 1));
        }
        return new IdSymbol("Object", "Object");
    }

    @Override
    public Symbol visit(Let let) {
        for (var param : let.params) {
            param.accept(this);
        }

        return let.blockExpression.accept(this);
    }

    @Override
    public Symbol visit(IsVoid isVoid) {
        return null;
    }

    @Override
    public Symbol visit(Arithmetic arithmetic) {
        Symbol symbol1 = arithmetic.leftOperand.accept(this);
        Symbol symbol2 = arithmetic.rightOperand.accept(this);

        if (symbol1 == null || symbol2 == null) {
            return null;
        }

        String type1 = symbol1.getType();
        String type2 = symbol2.getType();

        if (type1.equals("Bool")) {
            SymbolTable.error(arithmetic.getCtx(), arithmetic.leftOperand.getToken(),
                    "Operand of " + arithmetic.operator.getText() + " has type Bool instead of Int");
            return new IdSymbol("Object", "Object");
        }

        if (type1.equals("String")) {
            SymbolTable.error(arithmetic.getCtx(), arithmetic.leftOperand.getToken(),
                    "Operand of " + arithmetic.operator.getText() + " has type String instead of Int");
            return new IdSymbol("Object", "Object");
        }

        if (type2.equals("Bool")) {
            SymbolTable.error(arithmetic.getCtx(), arithmetic.rightOperand.getToken(),
                    "Operand of " + arithmetic.operator.getText() + " has type Bool instead of Int");
            return new IdSymbol("Object", "Object");
        }

        if (type2.equals("String")) {
            SymbolTable.error(arithmetic.getCtx(), arithmetic.rightOperand.getToken(),
                    "Operand of " + arithmetic.operator.getText() + " has type String instead of Int");
            return new IdSymbol("Object", "Object");
        }

        return new IdSymbol(type1, type1);
    }

    @Override
    public Symbol visit(Relational relational) {
        String leftType = relational.leftOperand.accept(this).getType();
        String rightType = relational.rightOperand.accept(this).getType();

        // so far for cool defined types
        if (!Objects.equals(leftType, rightType)) {
            if (leftType.equals("Bool") || rightType.equals("Bool") ||
                leftType.equals("String") || rightType.equals("String") ||
                leftType.equals("Int") || rightType.equals("Int")) {
                if (relational.operator.getText().equals("=")) {
                    SymbolTable.error(relational.getCtx(), relational.operator,
                            "Cannot compare " + leftType + " with " + rightType);
                } else {
                    SymbolTable.error(relational.getCtx(), relational.rightOperand.getToken(),
                            "Operand of " + relational.operator.getText() + " has type " +
                                    rightType + " instead of " + leftType);
                }
            }
        }

        return new IdSymbol("Bool", "Bool");
    }

    @Override
    public Symbol visit(NegatedExpression negatedExpression) {
        if (negatedExpression.negatedExpression.accept(this) == null) {
            return null;
        }

        String expressionType = negatedExpression.negatedExpression.accept(this).getType();
        if (!Objects.equals(expressionType, "Bool")) {
            SymbolTable.error(negatedExpression.getCtx(), negatedExpression.negatedExpression.getToken(),
                    "Operand of not has type " + expressionType + " instead of Bool");
        }

        return new IdSymbol("Bool", "Bool");
    }

    @Override
    public Symbol visit(TildedExpression tildedExpression) {
        String exprType = tildedExpression.expression.accept(this).getType();

        if (!exprType.equals("Int")) {
            SymbolTable.error(tildedExpression.getCtx(), tildedExpression.expression.getToken(),
                    "Operand of ~ has type " + exprType + " instead of Int");
        }
        return new IdSymbol("Object", "Object");
    }

    @Override
    public Symbol visit(AssignExpr assignExpr) {
        if (assignExpr.value != null) {
            Symbol valueSymbol = assignExpr.value.accept(this);

            if (assignExpr.id.getScope() != null) {
                Symbol typeSymbol = assignExpr.id.getScope().lookup(assignExpr.assigned.getText());

                if (typeSymbol != null) {
                    String variableType = typeSymbol.getType();
                    String expressionType = null;

                    if (valueSymbol != null) {
                        expressionType = valueSymbol.getType();

                        if (expressionType != null) {
                            boolean isSelfType = false;

                            if (expressionType.contains("SELF_TYPE")) {
                                isSelfType = true;
                            }

                            if (!checkCompatibility(variableType, expressionType)) {
                                if (isSelfType) {
                                    expressionType = "SELF_TYPE";
                                }

                                SymbolTable.error(assignExpr.getCtx(), assignExpr.value.getToken(),
                                        "Type " + expressionType + " of assigned expression is incompatible with declared type " + variableType + " of identifier " + assignExpr.assigned.getText());
                                return new IdSymbol(expressionType, expressionType);
                            } else {
                                return new IdSymbol(variableType, expressionType);
                            }
                        }

                    }
                }
            }
        }

        return null;
    }

    public boolean checkCompatibility(String type, String expressionType) {
        if (type.equals(expressionType)) {
            return true;
        }
        if (inheritanceRelationships.containsKey(expressionType)) {
            if (inheritanceRelationships.get(expressionType).equals(type)) {
                return true;
            } else {
                return checkCompatibility(type, inheritanceRelationships.get(expressionType));
            }
        } else {
            return false;
        }
    }

    @Override
    public Symbol visit(Block block) {
        for (int i = 0; i < block.blockExpressions.size() - 1; i++) {
            Expression expr = block.blockExpressions.get(i);
            expr.accept(this);
        }

        return block.blockExpressions.get(block.blockExpressions.size() - 1).accept(this);
    }

    @Override
    public Symbol visit(StaticDispatchExpression staticDispatchExpression) {
        if (staticDispatchExpression.staticDispatchType != null) {
            // we have a static dispatch
            String staticType = staticDispatchExpression.staticDispatchType.getText();
            ClassSymbol staticClassSymbol = (ClassSymbol)staticDispatchExpression.id.getScope().lookup(staticType);

            if (staticType.equals("SELF_TYPE")) {
                SymbolTable.error(staticDispatchExpression.getCtx(), staticDispatchExpression.staticDispatchType,
                        "Type of static dispatch cannot be SELF_TYPE");
                return new IdSymbol("Object", "Object");
            } else if (staticClassSymbol == null) {
                SymbolTable.error(staticDispatchExpression.getCtx(), staticDispatchExpression.staticDispatchType,
                        "Type " + staticType + " of static dispatch is undefined");
                return new IdSymbol("Object", "Object");

            } else {
                Symbol callerTypeSymbol = staticDispatchExpression.value.accept(this);
                if (callerTypeSymbol == null) {
                    return new IdSymbol("Object", "Object");
                }

                String callerType = callerTypeSymbol.getType();

                if (!checkStaticDispatchCorrectness(callerType, staticType)) {
                    SymbolTable.error(staticDispatchExpression.getCtx(), staticDispatchExpression.staticDispatchType,
                            "Type " + staticType + " of static dispatch is not a superclass of type " + callerType);
                }

                String methodName = staticDispatchExpression.methodName.getText();
                MethodSymbol methodSymbol = (MethodSymbol) staticClassSymbol.lookup(methodName);

                if (methodSymbol == null) {
                    SymbolTable.error(staticDispatchExpression.getCtx(), staticDispatchExpression.methodName,
                            "Undefined method " + methodName + " in class " + staticType);
                    return new IdSymbol("Object", "Object");
                }

                return new IdSymbol(methodSymbol.getType(), methodSymbol.getType());
            }
        } else {
            // we have a dynamic dispatch, not including the implicit call
            Symbol callerTypeSymbol = staticDispatchExpression.value.accept(this);
            if (callerTypeSymbol == null) {
                return new IdSymbol("Object", "Object");
            }

            String callerType = callerTypeSymbol.getType();

            if (callerType.contains("SELF_TYPE")) {
                callerType = callerType.split(" ")[0];
            }
            String deepestCallerType = callerType;
            MethodSymbol calledMethodSymbol = null;
            ClassSymbol callerClassSymbol = null;

            while (callerType != null) {
                callerClassSymbol = (ClassSymbol) SymbolTable.globals.lookup(callerType);
                if (callerClassSymbol != null) {
                    calledMethodSymbol = (MethodSymbol) callerClassSymbol.lookup(staticDispatchExpression.methodName.getText());
                }

                if (calledMethodSymbol != null) {
                    break;
                }
                callerType = inheritanceRelationships.get(callerType);
            }

            if (calledMethodSymbol == null) {
                // we need to check the global scope also
                SymbolTable.error(staticDispatchExpression.getCtx(), staticDispatchExpression.methodName,
                        "Undefined method " + staticDispatchExpression.methodName.getText() + " in class " + deepestCallerType);
                return new IdSymbol("Object", "Object");
            }

            if (calledMethodSymbol.formalsLength != staticDispatchExpression.formals.size()) {
                SymbolTable.error(staticDispatchExpression.getCtx(), staticDispatchExpression.methodName,
                        "Method " + staticDispatchExpression.methodName.getText() + " of class " +
                                callerClassSymbol.getName() + " is applied to wrong number of arguments");
            }

            List<IdSymbol> formalSymbols = new ArrayList<>();
            calledMethodSymbol.symbols.forEach((k, v) -> formalSymbols.add((IdSymbol)v));

            for (int i = 0; i < staticDispatchExpression.formals.size(); i++) {
                Symbol actualTypeSymbol = staticDispatchExpression.formals.get(i).accept(this);
                if (actualTypeSymbol != null) {
                    String actualType = actualTypeSymbol.getType();

                    staticDispatchExpression.id.getScope().lookup(actualType);
                    if (!checkCompatibility(formalSymbols.get(i).getType(), actualType)) {
                        SymbolTable.error(staticDispatchExpression.getCtx(), staticDispatchExpression.formals.get(i).getToken(),
                                "In call to method " + calledMethodSymbol.getName() + " of class " +
                                        deepestCallerType + ", actual type " +
                                        actualType + " of formal parameter " + formalSymbols.get(i).getName() +
                                        " is incompatible with declared type " + formalSymbols.get(i).getType());

                        return new IdSymbol(calledMethodSymbol.getType(), calledMethodSymbol.getType());
                    }
                }
            }

            if (calledMethodSymbol.getType().equals("SELF_TYPE")) {
                return new IdSymbol(deepestCallerType + " SELF_TYPE", deepestCallerType + " SELF_TYPE");
            }

            return new IdSymbol(calledMethodSymbol.getType(), calledMethodSymbol.getType());
        }
    }

    @Override
    public Symbol visit(ParensExpression parensExpression) {
        return parensExpression.parensExpression.accept(this);
    }

    @Override
    public Symbol visit(NewObjectExpression newObjectExpression) {
        if (newObjectExpression.id.getScope().lookup(newObjectExpression.newType.getText()) == null) {
            SymbolTable.error(newObjectExpression.getCtx(), newObjectExpression.newType, "new is used with undefined type " + newObjectExpression.newType.getText());
            return null;
        }

        return new IdSymbol(newObjectExpression.newType.getText(), newObjectExpression.newType.getText());
    }

    @Override
    public Symbol visit(FieldDef fieldDef) {
        if (!fieldDef.error) {
            var id = fieldDef.id;
            var typeSymbol = id.getScope().lookup(fieldDef.fieldType.getText());
            ClassSymbol containingScope = (ClassSymbol) id.getScope();

            if (typeSymbol == null) {
                SymbolTable.error(fieldDef.getCtx(), fieldDef.fieldType, "Class " + containingScope.getName() + " has attribute " + id.getSymbol().getName() + " with undefined type " + fieldDef.fieldType.getText());
                return null;
            }

            ClassSymbol currentInheritedScope = ((ClassSymbol) fieldDef.id.getScope()).getInheritedScope();

            while (currentInheritedScope != null) {
                if (currentInheritedScope.lookup(fieldDef.fieldName.getText()) != null) {
                    SymbolTable.error(fieldDef.getCtx(), fieldDef.fieldName, "Class " + containingScope.getName() + " redefines inherited attribute " + fieldDef.fieldName.getText());
                    return null;
                }
                currentInheritedScope = currentInheritedScope.getInheritedScope();
            }

            if (fieldDef.fieldValue != null) {
                Symbol symbol = fieldDef.fieldValue.accept(this);
                if (symbol != null) {
                    String expressionType = symbol.getType();
                    boolean isSelfType = false;

                    if (expressionType.contains("SELF_TYPE")) {
                        isSelfType = true;
                    }

                    if (!expressionType.equals("null")) {
                        if (!checkCompatibility(fieldDef.fieldType.getText(), expressionType)) {
                            if (isSelfType) {
                                expressionType = "SELF_TYPE";
                            }

                            SymbolTable.error(fieldDef.getCtx(), fieldDef.fieldValue.getToken(),
                                    "Type " + expressionType + " of initialization expression of attribute " + fieldDef.fieldName.getText() + " is incompatible with declared type " + fieldDef.fieldType.getText());
                        }
                    }
                }
            }
            return null;
        }

        return null;
    }

    @Override
    public Symbol visit(MethodDef methodDef) {
        if (!methodDef.error) {
            MethodSymbol methodSymbol = (MethodSymbol) methodDef.id.getScope();
            ClassSymbol classSymbol = (ClassSymbol) methodSymbol.getParent();

            if (classSymbol != null) {
                ClassSymbol inheritedScope = classSymbol.getInheritedScope();

                while (inheritedScope != null) {
                    MethodSymbol currentMethodSymbol = (MethodSymbol) inheritedScope.lookup(methodSymbol.getName());

                    if (currentMethodSymbol == null) {
                        break;
                    }

                    if (currentMethodSymbol.formalsLength != methodDef.formals.size()) {
                        SymbolTable.error(methodDef.getCtx(), methodDef.methodName,
                                "Class " + classSymbol.getName() +
                                        " overrides method " + methodSymbol.getName() +
                                        " with different number of formal parameters");

                        return null;
                    }

                    List<String> parametersTypesInheritedMethod = new ArrayList<>();
                    List<String> parametersTypesMethod = new ArrayList<>();

                    // compute the formal types for the inheriting function
                    for (Formal formal : methodDef.formals) {
                        parametersTypesMethod.add(formal.formalType.getText());
                    }

                    // compute the formals types for the inherited function
                    currentMethodSymbol.symbols.forEach(((s, symbol) -> {
                        parametersTypesInheritedMethod.add(symbol.getType());
                    }));

                    for (int i = 0; i < parametersTypesInheritedMethod.size(); i++) {
                        if (!parametersTypesInheritedMethod.get(i).equals(parametersTypesMethod.get(i))) {
                            Formal correctFormal = methodDef.formals.get(i);

                            if (correctFormal != null) {
                                SymbolTable.error(methodDef.getCtx(), correctFormal.formalType,
                                        "Class " + classSymbol.getName() +
                                                " overrides method " + methodSymbol.getName() +
                                                " but changes type of formal parameter " + correctFormal.formalName.getText() + " from " + methodSymbol.getType() + " to " + correctFormal.formalType.getText());
                            }

                            return null;
                        }
                    }

                    if (!methodDef.returningType.getText().equals(currentMethodSymbol.getType())) {
                        SymbolTable.error(methodDef.getCtx(), methodDef.returningType,
                                "Class " + classSymbol.getName() +
                                        " overrides method " + methodSymbol.getName() +
                                        " but changes return type from " + currentMethodSymbol.getType() + " to " + methodSymbol.getType());

                        return null;
                    }

                    inheritedScope = inheritedScope.getInheritedScope();
                }
            }

            methodDef.formals.forEach(stmt -> stmt.accept(this));
            Symbol returnedSymbol = methodDef.methodBlock.accept(this);
            String blockType = null;

            if (returnedSymbol != null) {
                blockType = returnedSymbol.getType();
            }

            if (!methodDef.returningType.getText().equals("Object")) {
                if (!checkCompatibility(methodDef.returningType.getText(), blockType)) {
                    SymbolTable.error(methodDef.getCtx(), methodDef.methodBlock.getToken(),
                            "Type " + blockType + " of the body of method " + methodDef.methodName.getText() +
                                    " is incompatible with declared return type " + methodDef.returningType.getText());
                };
            }
        }


        return null;
    }

    @Override
    public Symbol visit(ClassBlock classBlock) {
        if (classBlock.stmts != null) {
            for (var stmt : classBlock.stmts) {
                if (stmt != null) {
                    stmt.accept(this);
                }
            }
        }

        return null;
    }

    @Override
    public Symbol visit(Class class_) {
        if (class_.inherits != null && class_.id.getScope() != null) {
            var parentClassSymbol = class_.id.getScope().lookup(class_.inherits.getText());

            if (parentClassSymbol == null) {
                SymbolTable.error(class_.getCtx(), class_.inherits, "Class " + class_.id.getSymbol().getName() + " has undefined parent " + class_.inherits.getText());
                return null;
            } else if (!(parentClassSymbol instanceof ClassSymbol)) {
                SymbolTable.error(class_.getCtx(), class_.getToken(), class_.inherits.getText() + " is not a class");
                return null;
            }

            // the inherits type is actually a class, so we need to get its scope;
            ClassSymbol currentClassSymbol = (ClassSymbol) class_.id.getScope().lookup(class_.type.getText());
            currentClassSymbol.setInheritedScope((ClassSymbol) parentClassSymbol);

            if (checkInheritanceCycle(((ClassSymbol) class_.id.getSymbol()).inheritedScope, class_.type.getText(), 0)) {
                displayInheritanceCycleError(class_, ((ClassSymbol) class_.id.getSymbol()), ((ClassSymbol) class_.id.getSymbol()).getName(), 0);
            }
        }

        if (class_.statements != null) {
            for (var stmt : class_.statements) {
                if (stmt != null) {
                    stmt.accept(this);
                }
            }
        }

        return null;
    }

    public void displayInheritanceCycleError(Class class_, ClassSymbol symbol, String className, int flag) {
        if (flag == 1) {
            if (symbol.getName().equals(className)) {
                return;
            }
        }

        flag = 1;
        SymbolTable.error(class_.id.getCtx(), symbol.dummy, "Inheritance cycle for class " + symbol.getName());
        displayInheritanceCycleError(class_, symbol.getInheritedScope(), className, flag);
    }

    public boolean checkInheritanceCycle(ClassSymbol symbol, String className, int modifiableFlag) {
        if (modifiableFlag == 1) {
            if (symbol.getName().equals(className)) {
                return true;
            }

            if (symbol.getInheritedScope() == null) {
                return false;
            }
        }

        modifiableFlag = 1;
        if (symbol == null) {
            return false;
        }

        if (symbol.getInheritedScope() != null) {
            return checkInheritanceCycle(symbol.getInheritedScope(), className, modifiableFlag);
        }

        return false;
    }

    @Override
    public Symbol visit(Program program) {
        for (var stmt : program.statements) {
            if (stmt != null) {
                stmt.accept(this);
            }
        }

        return null;
    }

    @Override
    public Symbol visit(CallExpression callExpression) {
        Scope currentScope = callExpression.id.getScope();
        while (!(currentScope instanceof ClassSymbol callerTypeSymbol)) {
            currentScope = currentScope.getParent();
        }

        String callerType = callerTypeSymbol.getType();
        String deepest = callerType;
        MethodSymbol calledMethodSymbol = null;
        ClassSymbol callerClassSymbol = null;

        while (callerType != null) {
            callerClassSymbol = (ClassSymbol) SymbolTable.globals.lookup(callerType);
            calledMethodSymbol = (MethodSymbol) callerClassSymbol.lookup(callExpression.methodName.getText());

            if (calledMethodSymbol != null) {
                break;
            }
            callerType = inheritanceRelationships.get(callerType);
        }

        if (calledMethodSymbol == null) {
            SymbolTable.error(callExpression.getCtx(), callExpression.methodName,
                    "Undefined method " + callExpression.methodName.getText() + " in class " + deepest);
            return new IdSymbol("Object", "Object");
        }

        if (calledMethodSymbol.formalsLength != callExpression.actuals.size()) {
            SymbolTable.error(callExpression.getCtx(), callExpression.methodName,
                    "Method " + callExpression.methodName.getText() + " of class " +
                            callerClassSymbol.getName() + " is applied to wrong number of arguments");
        }

        List<IdSymbol> formalSymbols = new ArrayList<>();
        calledMethodSymbol.symbols.forEach((k, v) -> formalSymbols.add((IdSymbol)v));

        for (int i = 0; i < callExpression.actuals.size(); i++) {
            Symbol actualTypeSymbol = callExpression.actuals.get(i).accept(this);
            if (actualTypeSymbol != null) {
                String actualType = actualTypeSymbol.getType();

                callExpression.id.getScope().lookup(actualType);
                if (!checkCompatibility(formalSymbols.get(i).getType(), actualType)) {
                    SymbolTable.error(callExpression.getCtx(), callExpression.actuals.get(i).getToken(),
                            "In call to method " + calledMethodSymbol.getName() + " of class " +
                                    callerClassSymbol.getName() + ", actual type " +
                                    actualType + " of formal parameter " + formalSymbols.get(i).getName() +
                                    " is incompatible with declared type " + formalSymbols.get(i).getType());

                    return new IdSymbol(calledMethodSymbol.getType(), calledMethodSymbol.getType());
                }
            }
        }

        return new IdSymbol(calledMethodSymbol.getType(), calledMethodSymbol.getType());
    }

    @Override
    public Symbol visit(StringLiteral stringLiteral) {
        return new IdSymbol("String", "String");
    }

    @Override
    public Symbol visit(SelfLiteral selfLiteral) {
        if (selfLiteral.id.getScope() == null) {
            return new IdSymbol("Object", "Object");
        }

        String selfType = ((ClassSymbol) selfLiteral.id.getScope()).getName();
        return new IdSymbol(selfType, selfType);
    }

    @Override
    public Symbol visit(Formal formal) {
        if (formal.id.getScope() != null) {
            if (formal.id.getScope().lookup(formal.formalType.getText()) == null) {
                MethodSymbol method = (MethodSymbol) formal.id.getScope();
                ClassSymbol classSymbol = (ClassSymbol) method.getParent();

                SymbolTable.error(formal.getCtx(), formal.formalType,
                        "Method " + method.getName() + " of class " + classSymbol.getName() + " has formal parameter " + formal.formalName.getText() +
                                " with undefined type " + formal.formalType.getText());
            }
        }

        return null;
    }

    @Override
    public Symbol visit(LetParam letParam) {
        ClassSymbol variableType = (ClassSymbol) letParam.id.getScope().lookup(letParam.paramType.getText());
        var symbol = letParam.id.getScope().lookup(letParam.id.getToken().getText());

        if (variableType == null) {
            SymbolTable.error(letParam.getCtx(), letParam.paramType, "Let variable " + letParam.paramName.getText() + " has undefined type " + letParam.paramType.getText());
            symbol.setError(true);
            return new IdSymbol("Object", "Object");
        }

        if (letParam.expression != null) {
            Symbol typeSymbol = letParam.expression.accept(this);

            if (typeSymbol != null) {
                String expressionType = typeSymbol.getType();

                if (!checkCompatibility(letParam.paramType.getText(), expressionType)) {
                    if (expressionType.contains("SELF_TYPE")) {
                        expressionType = "SELF_TYPE";
                    }

                    SymbolTable.error(letParam.getCtx(), letParam.expression.getToken(),
                            "Type " + expressionType + " of initialization expression of identifier " + letParam.paramName.getText() + " is incompatible with declared type " + letParam.paramType.getText());
                }
            }
        }

        return null;
    }

    @Override
    public Symbol visit(Newline newline) {
        return null;
    }

    @Override
    public Symbol visit(CaseBranch caseBranch) {
        if (caseBranch.id.getScope() == null) {
            return null;
        }
        var typeSymbol = caseBranch.id.getScope().lookup(caseBranch.variableType.getText());

        if (typeSymbol == null) {
            SymbolTable.error(caseBranch.getCtx(), caseBranch.variableType, "Case variable " + caseBranch.variableName.getText() + " has undefined type " + caseBranch.variableType.getText());
            return null;
        }

        Symbol caseBranchSymbol = caseBranch.caseBranchExpression.accept(this);
        if (caseBranchSymbol != null) {
            return new IdSymbol(caseBranchSymbol.getType(), caseBranchSymbol.getType());
        }

        return null;
    }

    public boolean checkStaticDispatchCorrectness(String callerType, String staticType) {
        if (inheritanceRelationships.containsKey(callerType)) {
            if (inheritanceRelationships.get(callerType).equals(staticType)) {
                return true;
            } else {
                return checkStaticDispatchCorrectness(inheritanceRelationships.get(callerType), staticType);
            }
        } else {
            return false;
        }
    }

    public String computeLCA(String type1, String type2) {
        List<String> parentTypes1 = new ArrayList<>(Collections.singletonList(type1));
        List<String> parentTypes2 = new ArrayList<>(Collections.singletonList(type2));

        String iterationType = type1;
        while (inheritanceRelationships.containsKey(iterationType)) {
            iterationType = inheritanceRelationships.get(iterationType);
            parentTypes1.add(iterationType);
        }

        parentTypes1.add("Object");
        Collections.reverse(parentTypes1);

        iterationType = type2;
        while (inheritanceRelationships.containsKey(iterationType)) {
            iterationType = inheritanceRelationships.get(iterationType);
            parentTypes2.add(iterationType);
        }

        parentTypes2.add("Object");
        Collections.reverse(parentTypes2);

        for (int i = 0, j = 0; i < parentTypes1.size() && j < parentTypes2.size(); i++, j++) {
            if (parentTypes1.get(i) != null && parentTypes2.get(i) != null) {
                if (!parentTypes1.get(i).equals(parentTypes2.get(j))) {
                    return parentTypes1.get(i - 1);
                }
            }
        }

        return parentTypes1.get(parentTypes1.size() - 1);
    }
}
