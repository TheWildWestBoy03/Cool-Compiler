lexer grammar CoolLexer;

@header{
    package cool.lexer;
}

tokens { ERROR }

@members{
    private void raiseError(String msg) {
        setText(msg);
        setType(ERROR);
    }

    private void checkUnicodeErrors() {
        if (getText().contains("\u0000")) {
            raiseError("String contains null character");
        }
    }

    private void handleText() {
        String literal = getText();
        literal = getText().replaceAll("\"", "");

        char[] stringChars = literal.toCharArray();
        char[] newChars = new char[stringChars.length];
        int index = 0;

        for (int i = 0; i < stringChars.length; i++) {
            if (i > 0) {
                if (stringChars[i - 1] == '\\') {
                    if (stringChars[i] == 'n') {
                        newChars[index-1] = '\n';
                    } else if (stringChars[i] == 'r') {
                        newChars[index-1] = '\r';
                    } else if (stringChars[i] == 't') {
                        newChars[index-1] = '\t';
                    } else if (stringChars[i] == '\\') {
                        newChars[index-1] = stringChars[i];
                        index++;
                    } else {
                        newChars[index-1] = stringChars[i];
                    }
                } else {
                    newChars[index++] = stringChars[i];
                }
            } else {
                newChars[index++] = stringChars[i];
            }
        }

        literal = new String(newChars).replaceAll("\0", "");
        if (literal.length() > 1024) {
            raiseError("String constant too long");
        } else {
            setText(literal);
        }
    }
}

BAD_COMMENT
    : '*)'  {raiseError("Unmatched *)");}
    ;

BLOCK_COMMENT
    : '(*'
        (BLOCK_COMMENT | .)*?
        ('*)' {skip();} | EOF { raiseError("EOF in comment"); emit(); })
    ;

WS
    :   [ \n\f\r\t]+ -> skip
    ;

// main program keywords
CLASS : 'class';
IF : 'if';
THEN : 'then';
ELSE : 'else';
ELSIF : 'elsif';
FI : 'fi';
WHILE : 'while';
LOOP : 'loop';
POOL : 'pool';
CASE : 'case';
OF : 'of';
RESULT : '=>';
ESAC : 'esac';
LET : 'let';
IN : 'in';
ISVOID : 'isvoid';
INHERITS : 'inherits';

// data types
fragment BIGLETTER : [A-Z];
fragment SELF_TYPE : 'SELF_TYPE';
BOOL : 'true' | 'false';
TYPE : 'Int' | 'Bool' | 'String' | 'Object' | BIGLETTER (LETTER | DIGIT | '_')* | SELF_TYPE;
NEW : 'new';
SELF : 'self';

PLUS : '+';
MINUS : '-';
PRODUCT : '*';
DIV : '/';
TILDE : '~';

NOT : 'not';
ASSIGN : '<-';
LOWER : '<';
LOWERE: '<=';
EQUAL : '=';

LPAREN : '(';
RPAREN : ')';
LBRACKET : '{';
RBRACKET : '}';

STATICDPATCH: '@';
DOT : '.';
COMMA : ',';
SEMI : ';';
COLON : ':';

fragment DIGIT : [0-9];
fragment LETTER : [a-zA-Z];

ID : (LETTER) (LETTER | '_' | DIGIT)*;
NUMBER : DIGIT+;

NEW_LINE : '\r\n' | '\n';

STRING: '"'
        ('\\"' | '\\' WS* NEW_LINE | .)*?
        ('"' {
                checkUnicodeErrors();
                handleText();
          }
       | ~'\\' WS* NEW_LINE {raiseError("Unterminated string constant"); }
       | EOF { raiseError("EOF in string constant"); });

LINE_COMMENT
    : '--' .*? (NEW_LINE | EOF) -> skip
    ;

INVALID_CHARACTER:
    . {raiseError("Invalid character: " + getText()); };
