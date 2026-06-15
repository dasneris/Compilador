grammar Mini;

program : statement* EOF ;

statement
    : type ID ('=' expr)? ';'        # declaration
    | ID '=' expr ';'                # assignment
    | 'if' '(' expr ')' block ('else' block)?   # ifStmt
    | 'while' '(' expr ')' block     # whileStmt
    | 'print' '(' expr ')' ';'       # printStmt
    | 'read' '(' ID ')' ';'          # readStmt
    ;

block : '{' statement* '}' ;

type : 'int' | 'bool' ;

expr
    : '(' expr ')'                   # parens
    | '-' expr                       # negate
    | '!' expr                       # not
    | expr op=('*'|'/') expr         # mulDiv
    | expr op=('+'|'-') expr         # addSub
    | expr op=('<'|'>'|'=='|'!=') expr  # compare
    | INT                            # intLit
    | ('true'|'false')               # boolLit
    | ID                             # var
    ;

INT : [0-9]+ ;
ID  : [a-zA-Z_][a-zA-Z_0-9]* ;

WS      : [ \t\r\n]+ -> skip ;
COMMENT : '//' ~[\r\n]* -> skip ;
BLOCK_COMMENT : '/*' .*? '*/' -> skip ;