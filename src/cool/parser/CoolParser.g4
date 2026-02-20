parser grammar CoolParser;

options {
    tokenVocab = CoolLexer;
}

@header{
    package cool.parser;
}

program
    :   (class SEMI)+ EOF
    ;

class
    : CLASS type=TYPE (INHERITS inherits=TYPE)? LBRACKET classblock RBRACKET
    ;

classblock
    : (features+=feature SEMI)*
    ;

feature
    : methodName=(ID | SELF) LPAREN (formals+=formal (COMMA formals+=formal)*)? RPAREN COLON returningType=TYPE LBRACKET methodBlock=expr RBRACKET    # methodDef
    | fieldName=(ID | SELF) COLON fieldType=TYPE (ASSIGN fieldValue=expr)?          # fieldDef
    ;

formal
    :formalName=(ID | SELF) COLON formalType=TYPE
    ;

letParam
    : varName=(ID | SELF) COLON varType=TYPE (ASSIGN letValue=expr)?
    ;

caseVariable
    : caseVariableName=(ID | SELF) COLON caseVariableType=TYPE RESULT caseBranchExpression=expr
    ;

expr
    : callerObject=expr (staticDispatchToken=STATICDPATCH staticDispatchType=TYPE)? DOT methodName=ID LPAREN (formals+=expr (COMMA formals+=expr)*)? RPAREN      # dispatch
    | methodName=(ID | SELF) LPAREN (actuals+=expr (COMMA actuals+=expr)*)? RPAREN                # call
    | IF cond=expr THEN thenBranch=expr ELSE elseBranch=expr FI               # if
    | WHILE cond=expr LOOP whileBlock=expr POOL                                        # while
    | LBRACKET (blockExprs+=expr SEMI)+ RBRACKET                                        # block
    | LET letParam (COMMA letParam)* IN letBlock=expr         #letBlock
    | CASE discution=expr OF (caseVariables += caseVariable SEMI)+ ESAC                           # case
    | NEW newType=TYPE                                                                      # newObject
    | TILDE reversedExpression=expr                                                 # tildeOperation
    | ISVOID discutionExpr=expr                                                                   # isvoid
    | leftOperand=expr op=(PRODUCT | DIV) rightOperand=expr                            # arithmetic
    | leftOperand=expr op=(PLUS | MINUS) rightOperand=expr                             # arithmetic
    | leftOperand=expr op=(LOWER | LOWERE | EQUAL) rightOperand=expr                                      # relational
    | NOT negatedExpression=expr                                                    # notExpression
    | LPAREN parenExpr=expr RPAREN                                                  # paramsExpression
    | assigned=(ID | SELF) ASSIGN value=expr                                                 # assign
    | NEW_LINE                                                                      # newLine
    | SELF                                                                          # self
    | STRING                                                                        # stringExpression
    | BOOL                                                                          # boolExpression
    | NUMBER                                                                        # integerExpression
    | ID                                                                            # id
    ;


