# Projeto da disciplina de Compiladores

Projeto desenvolvido para a disciplina de Compiladores da Universidade Católica do Salvador (UCSal), curso de Engenharia de Software.

**Desenvolvido por:** [Arthur Neris](https://github.com/dasneris)

**Linguagem utilizada:** Java

## Descrição

Este projeto consiste na implementação de um compilador completo para a linguagem **Mini**, desenvolvido utilizando o framework **ANTLR 4**. O compilador realiza as principais etapas do processo de compilação: análise léxica, análise sintática, análise semântica, geração de código intermediário (TAC), geração de bytecode e execução através de uma máquina virtual própria.

A linguagem Mini foi criada com fins educacionais e possui suporte a tipos primitivos, estruturas de controle de fluxo, operações aritméticas e entrada e saída de dados.

## Ferramentas

| Etapa                | Tecnologia                   |
| -------------------- | ---------------------------- |
| Análise Léxica       | ANTLR 4                      |
| Análise Sintática    | ANTLR 4                      |
| AST                  | Parse Tree + Visitor         |
| Análise Semântica    | HashMap (Tabela de Símbolos) |
| Código Intermediário | Three Address Code (TAC)     |
| Código Final         | Bytecode próprio             |
| Execução             | Máquina Virtual em Java      |

## A Linguagem Mini

### Recursos suportados

* Tipos: `int` e `bool`
* Estruturas condicionais: `if` e `else`
* Estruturas de repetição: `while`
* Operadores aritméticos: `+`, `-`, `*`, `/`
* Operadores relacionais: `==`, `!=`, `<`, `>`
* Operador lógico: `!`
* Entrada e saída: `read()` e `print()`

### Exemplo

```c
int n = 5;
int soma = 0;
int i = 1;

while (i < n + 1) {
    soma = soma + i;
    i = i + 1;
}

print(soma);
```

## Análise Léxica

A análise léxica é responsável por percorrer o código-fonte e identificar os elementos básicos da linguagem, chamados de **tokens**.

Nesta etapa são reconhecidos:

* Palavras-chave (`int`, `bool`, `if`, `while`, `print`, `read`)
* Identificadores
* Literais numéricos
* Operadores aritméticos
* Operadores relacionais
* Delimitadores

O analisador léxico é gerado automaticamente pelo **ANTLR 4** a partir da gramática definida em `Mini.g4`.

## Análise Sintática

A análise sintática verifica se a sequência de tokens produzida pelo analisador léxico segue as regras da gramática da linguagem.

A gramática define construções como:

* Declaração de variáveis
* Atribuições
* Estruturas condicionais
* Estruturas de repetição
* Expressões aritméticas
* Expressões booleanas
* Comandos de entrada e saída

Caso uma estrutura inválida seja encontrada, o compilador interrompe a execução e informa o erro correspondente.

## AST (Abstract Syntax Tree)

Após a análise sintática, o compilador percorre a árvore produzida pelo ANTLR utilizando o padrão **Visitor**.

A AST representa o programa de forma estruturada e simplificada, servindo como base para as etapas de análise semântica e geração de código.

## Análise Semântica

A análise semântica verifica regras que não podem ser garantidas apenas pela sintaxe.

Para isso é utilizada uma **Tabela de Símbolos** implementada através de um `HashMap`.

Entre as verificações realizadas estão:

* Variáveis declaradas antes do uso;
* Identificadores duplicados;
* Compatibilidade de tipos em atribuições;
* Compatibilidade de tipos em expressões;
* Uso correto de variáveis e operadores.

### Exemplo de erro semântico

```text
erro semantico: tipo incompativel em 'y': esperava bool, veio int
```

## Geração de Código Intermediário (TAC)

Após a validação semântica, o programa é convertido para Three Address Code (TAC).

O TAC simplifica expressões complexas em operações elementares, utilizando variáveis
temporárias (t0, t1, ...) para guardar resultados parciais. Isso facilita a geração do
código final.

### Exemplo

Código Mini:

    int a;
    a = b + c * d;

Código TAC:

    t0 = c * d
    t1 = b + t0
    a = t1

A multiplicação é resolvida primeiro (respeitando a precedência definida na gramática) e
seu resultado é guardado em t0. Em seguida a soma usa esse temporário e guarda o resultado
em t1, que finalmente é atribuído à variável a.

## Geração de Bytecode

O TAC é convertido para um conjunto de instruções de baixo nível denominado **bytecode**.

Algumas instruções utilizadas:

```text
PUSH, LOAD, STORE, ADD, SUB, MUL, DIV, NEG, NOT,
LT, GT, EQ, NE, PRINT, READ, JMP, JMPF, HALT
```

Esse bytecode é independente da linguagem fonte e é interpretado pela máquina virtual.

## Máquina Virtual

A execução dos programas ocorre através de uma máquina virtual implementada em Java.

A máquina virtual é baseada em pilha e é responsável por:

- Executar instruções do bytecode;
- Manipular variáveis em tempo de execução;
- Realizar operações aritméticas e relacionais;
- Avaliar expressões condicionais;
- Executar comandos de entrada e saída.

O processo de execução segue o ciclo clássico:

    Fetch → Decode → Execute

No código, esse ciclo é implementado de forma direta dentro de um único laço: a busca da
instrução (Fetch) corresponde a obter a instrução apontada pelo contador de programa; a
decodificação (Decode) é feita por um switch sobre o tipo da instrução; e a execução
(Execute) ocorre no bloco correspondente, que manipula a pilha e as variáveis. O laço se
repete até que a instrução HALT seja encontrada.

## Fluxo do Compilador

```text
Código Mini
     ↓
Análise Léxica
     ↓
Análise Sintática
     ↓
      AST
     ↓
Análise Semântica
     ↓
      TAC
     ↓
   Bytecode
     ↓
Máquina Virtual
     ↓
   Execução
```

## Estrutura do Projeto

```text
compilador/
├── lib/
├── src/
│   ├── main/
│   │   ├── antlr/
│   │   │   └── Mini.g4
│   │   └── java/
│   │       └── mini/
│   │           ├── SemanticAnalyzer.java
│   │           ├── IrGenerator.java
│   │           ├── Tac.java
│   │           ├── BytecodeGenerator.java
│   |           ├── OpCode.java
│   │           ├── VirtualMachine.java
|   |           ├── Instruction.java
│   │           └── Compiler.java
├── tests/
├── build.ps1
└── run.ps1
```

Os arquivos gerados automaticamente pelo ANTLR não são versionados e são recriados durante o processo de build.

## Pré-requisitos

* Java JDK 11 ou superior;
* Variáveis `java` e `javac` configuradas no PATH;
* ANTLR já incluído na pasta `lib/`.

## Como Compilar

```powershell
.\build.ps1
```

Ao final da compilação deve ser exibida a mensagem:

```text
build ok
```

## Como Executar

```powershell
.\run.ps1 tests\exemplo.mini
```

Saída esperada:

```text
15
1
```

## Inspecionando as Etapas

Exibir tokens:

```powershell
.\run.ps1 tests\exemplo.mini --tokens
```

Exibir TAC:

```powershell
.\run.ps1 tests\exemplo.mini --tac
```

Exibir bytecode:

```powershell
.\run.ps1 tests\exemplo.mini --bytecode
```

## Programas com Entrada de Dados

```powershell
.\run.ps1 tests\fatorial.mini
```

Digite:

```text
5
```

Resultado:

```text
120
```

## Observação

Os arquivos `.mini` devem ser salvos em **UTF-8 sem BOM**. Caso um programa válido não produza saída corretamente, verifique a codificação do arquivo no VS Code utilizando a opção **Save with Encoding → UTF-8**.
