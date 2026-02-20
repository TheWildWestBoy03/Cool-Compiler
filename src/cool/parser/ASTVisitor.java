package cool.parser;

import cool.cool_language_features.*;

public interface ASTVisitor<T> {
    T visit(ID id);
    T visit(IntLiteral intLiteral);
    T visit(BoolLiteral boolLiteral);
    T visit(FloatLiteral floatLiteral);
    T visit(If iff);
    T visit(While while_);
    T visit(Case case_);
    T visit(Let let);
    T visit(IsVoid isVoid);
    T visit(Arithmetic arithmetic);
    T visit(Relational relational);
    T visit(NegatedExpression negatedExpression);
    T visit(TildedExpression tildedExpression);
    T visit(AssignExpr assignExpr);
    T visit(Block block);
    T visit(StaticDispatchExpression staticDispatchExpression);
    T visit(ParensExpression parensExpression);
    T visit(NewObjectExpression newObjectExpression);
    T visit(FieldDef fieldDef);
    T visit(MethodDef methodDef);
    T visit(ClassBlock classBlock);
    T visit(cool.cool_language_features.Class class_);
    T visit(Program program);
    T visit(CallExpression callExpression);
    T visit(StringLiteral stringLiteral);
    T visit(SelfLiteral selfLiteral);
    T visit(Formal formal);
    T visit(LetParam letParam);
    T visit(Newline newline);
    T visit(CaseBranch caseBranch);
}
