
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

// ================= TOKEN TYPES =================

enum TokenType {
    LET, PRINT, IF, ELSE, WHILE,
    IS,
    ID, NUMBER, STRING,
    EQUALS, PLUS, MINUS, STAR, SLASH,
    EQEQ, NEQ, LT, LTE, GT, GTE,
    LPAREN, RPAREN, COLON,
    NEWLINE, INDENT, DEDENT, EOF
}

// ================= TOKEN =================

class Token {
    final TokenType type;
    final String text;
    final int line;
    final int column;

    Token(TokenType type, String text, int line, int column) {
        this.type = type;
        this.text = text;
        this.line = line;
        this.column = column;
    }

    @Override
    public String toString() {
        return type + "(" + text + ")@" + line + ":" + column;
    }
}

// ================= EXPRESSION AST =================

enum ExprKind {
    NUMBER, NAME, STRING, BINARY
}

class Expr {
    final ExprKind kind;
    final String value;
    final Expr left;
    final Expr right;

    Expr(ExprKind kind, String value, Expr left, Expr right) {
        this.kind = kind;
        this.value = value;
        this.left = left;
        this.right = right;
    }

    static Expr number(String value) {
        return new Expr(ExprKind.NUMBER, value, null, null);
    }

    static Expr name(String value) {
        return new Expr(ExprKind.NAME, value, null, null);
    }

    static Expr string(String value) {
        return new Expr(ExprKind.STRING, value, null, null);
    }

    static Expr binary(String op, Expr left, Expr right) {
        return new Expr(ExprKind.BINARY, op, left, right);
    }
}

// ================= STATEMENT AST =================

enum StmtKind {
    LET, ASSIGN, PRINT, IF, WHILE
}

class Stmt {
    final StmtKind kind;
    final String name;
    final Expr expr;
    final Expr condition;
    final List<Stmt> body;
    final List<Stmt> elseBody;

    Stmt(
        StmtKind kind,
        String name,
        Expr expr,
        Expr condition,
        List<Stmt> body,
        List<Stmt> elseBody
    ) {
        this.kind = kind;
        this.name = name;
        this.expr = expr;
        this.condition = condition;

        this.body = body == null ? new ArrayList<>() : body;
        this.elseBody = elseBody == null ? new ArrayList<>() : elseBody;
    }

    static Stmt let(String name, Expr expr) {
        return new Stmt(StmtKind.LET, name, expr, null, null, null);
    }

    static Stmt assign(String name, Expr expr) {
        return new Stmt(StmtKind.ASSIGN, name, expr, null, null, null);
    }

    static Stmt print(Expr expr) {
        return new Stmt(StmtKind.PRINT, null, expr, null, null, null);
    }

    static Stmt ifStmt(
        Expr condition,
        List<Stmt> thenBody,
        List<Stmt> elseBody
    ) {
        return new Stmt(StmtKind.IF, null, null, condition, thenBody, elseBody);
    }

    static Stmt whileStmt(Expr condition, List<Stmt> body) {
        return new Stmt(StmtKind.WHILE, null, null, condition, body, null);
    }
}

// ================= PROGRAM DRIVER =================

public class Program {

    public static void main(String[] args) {

        if (args.length != 1) {
            System.err.println("Usage: java Program <source-file>");
            return;
        }

        try {

            // 1. Read source code
            String source = new String(
                Files.readAllBytes(Paths.get(args[0])),
                StandardCharsets.UTF_8
            );

            // 2. Lexer
            lexer lex = new lexer(source);
            List<Token> tokens = lex.scan();

            // 3. Parser
            parser parse = new parser(tokens);
            List<Stmt> program = parse.parseProgram();

            // 4. Semantic Analyzer
            semantice_analyzer semantic = new semantice_analyzer();
            semantic.analyze(program);

            // 5. Code Generator
            CodeGenerator generator = new CodeGenerator();
            String javaCode = generator.generate(program);

            // Output generated Java code
            System.out.println(javaCode);

        } catch (IOException e) {

            System.err.println("Could not read source file: " + e.getMessage());

        } catch (RuntimeException e) {

            System.err.println(e.getMessage());
        }
    }
}
