

import java.util.ArrayList;
import java.util.List;

public class parser {

    private final List<Token> tokens;
    private int pos = 0;

    public parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    // ================= TOKEN ACCESS =================

    private Token current() {
        return tokens.get(pos);
    }

    private Token lookAhead() {
        return tokens.get(
            Math.min(pos + 1, tokens.size() - 1)
        );
    }

    private boolean match(TokenType type) {

        if (current().type != type) {
            return false;
        }

        pos++;
        return true;
    }

    private Token consume(TokenType type, String message) {

        if (current().type != type) {

            Token t = current();

            throw new RuntimeException(
                "Parser error at line " + t.line +
                ", column " + t.column +
                ": " + message +
                "; found '" + t.text + "'"
            );
        }

        return tokens.get(pos++);
    }

    private void error(String message) {

        Token t = current();

        throw new RuntimeException(
            "Parser error at line " + t.line +
            ", column " + t.column +
            ": " + message
        );
    }

    // ================= BLOCK =================

    private List<Stmt> parseBlock() {

        consume(
            TokenType.NEWLINE,
            "expected end of line after ':'"
        );

        consume(
            TokenType.INDENT,
            "expected an indented block"
        );

        List<Stmt> statements = new ArrayList<>();

        while (current().type != TokenType.DEDENT
            && current().type != TokenType.EOF) {

            statements.add(parseStatement());
        }

        if (statements.isEmpty()) {
            error("block cannot be empty");
        }

        consume(
            TokenType.DEDENT,
            "expected end of indented block"
        );

        return statements;
    }

    // ================= STATEMENTS =================

    private Stmt parseStatement() {

        // Variable declaration: x is 10

        if (current().type == TokenType.ID
            && lookAhead().type == TokenType.IS) {

            String name = consume(
                TokenType.ID,
                "expected variable name"
            ).text;

            consume(
                TokenType.IS,
                "expected 'is' after variable name"
            );

            Expr expr = parseExpression();

            consume(
                TokenType.NEWLINE,
                "expected end of line after declaration"
            );

            return Stmt.let(name, expr);
        }

        // Assignment: x = 10

        if (current().type == TokenType.ID
            && lookAhead().type == TokenType.EQUALS) {

            String name = consume(
                TokenType.ID,
                "expected variable name"
            ).text;

            consume(
                TokenType.EQUALS,
                "expected '=' in assignment"
            );

            Expr expr = parseExpression();

            consume(
                TokenType.NEWLINE,
                "expected end of line after assignment"
            );

            return Stmt.assign(name, expr);
        }

        // Print: say x

        if (match(TokenType.PRINT)) {

            Expr expr = parseExpression();

            consume(
                TokenType.NEWLINE,
                "expected end of line after 'say'"
            );

            return Stmt.print(expr);
        }

        // IF: when condition:

        if (match(TokenType.IF)) {

            Expr condition = parseCondition();

            consume(
                TokenType.COLON,
                "expected ':' after 'when' condition"
            );

            List<Stmt> thenBody = parseBlock();

            List<Stmt> elseBody = new ArrayList<>();

            // ELSE: otherwise:

            if (match(TokenType.ELSE)) {

                consume(
                    TokenType.COLON,
                    "expected ':' after 'otherwise'"
                );

                elseBody = parseBlock();
            }

            return Stmt.ifStmt(
                condition,
                thenBody,
                elseBody
            );
        }

        // WHILE: loop condition:

        if (match(TokenType.WHILE)) {

            Expr condition = parseCondition();

            consume(
                TokenType.COLON,
                "expected ':' after 'loop' condition"
            );

            List<Stmt> body = parseBlock();

            return Stmt.whileStmt(condition, body);
        }

        // Unexpected indentation

        if (current().type == TokenType.INDENT) {
            error("unexpected indentation");
        }

        if (current().type == TokenType.DEDENT) {
            error("unexpected dedentation");
        }

        error(
            "expected 'x is ...', 'x = ...', 'say', 'when', or 'loop'"
        );

        return null;
    }

    // ================= CONDITIONS =================

    private Expr parseCondition() {

        Expr left = parseExpression();

        TokenType type = current().type;

        if (type != TokenType.EQEQ
            && type != TokenType.NEQ
            && type != TokenType.LT
            && type != TokenType.LTE
            && type != TokenType.GT
            && type != TokenType.GTE) {

            error("expected a comparison operator in condition");
        }

        String operator = current().text;

        pos++;

        Expr right = parseExpression();

        return Expr.binary(operator, left, right);
    }

    // ================= EXPRESSIONS =================

    // expression = term (('+' | '-') term)*

    private Expr parseExpression() {

        Expr expr = parseTerm();

        while (current().type == TokenType.PLUS
            || current().type == TokenType.MINUS) {

            String operator = current().text;

            pos++;

            expr = Expr.binary(
                operator,
                expr,
                parseTerm()
            );
        }

        return expr;
    }

    // term = factor (('*' | '/') factor)*

    private Expr parseTerm() {

        Expr expr = parseFactor();

        while (current().type == TokenType.STAR
            || current().type == TokenType.SLASH) {

            String operator = current().text;

            pos++;

            expr = Expr.binary(
                operator,
                expr,
                parseFactor()
            );
        }

        return expr;
    }

    // factor = NUMBER | STRING | ID | '(' expression ')'

    private Expr parseFactor() {

        if (current().type == TokenType.NUMBER) {

            return Expr.number(
                consume(
                    TokenType.NUMBER,
                    "expected number"
                ).text
            );
        }

        if (current().type == TokenType.STRING) {

            return Expr.string(
                consume(
                    TokenType.STRING,
                    "expected text"
                ).text
            );
        }

        if (current().type == TokenType.ID) {

            return Expr.name(
                consume(
                    TokenType.ID,
                    "expected variable name"
                ).text
            );
        }

        if (match(TokenType.LPAREN)) {

            Expr expr = parseExpression();

            consume(
                TokenType.RPAREN,
                "expected ')'"
            );

            return expr;
        }

        error("expected a number, variable name, or parenthesized expression");

        return null;
    }

    // ================= PROGRAM =================

    public List<Stmt> parseProgram() {

        List<Stmt> program = new ArrayList<>();

        while (current().type != TokenType.EOF) {

            program.add(parseStatement());
        }

        return program;
    }
}
