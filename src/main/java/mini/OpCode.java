package mini;

public enum OpCode {
    PUSH,    // empilha constante
    LOAD,    // empilha valor de variavel
    STORE,   // desempilha para variavel
    ADD,
    SUB,
    MUL,
    DIV,
    NEG,
    NOT,
    LT,
    GT,
    EQ,
    NE,
    PRINT,
    READ,
    JMP,
    JMPF,    // pula se topo da pilha for falso
    HALT
}