import java.util.ArrayList;
import java.util.List;

public class lexer {

    private final String source;

    private int pos = 0;
    private int line = 1;
    private int column = 1;

    private final List<Token> tokens = new ArrayList<>();
    private final List<Integer> indents = new ArrayList<>();

    public lexer(String source) {
        this.source = source;
        indents.add(0);
    }

    // Current character
    private char current() {
        return pos < source.length()
            ? source.charAt(pos)
            : '\0';
    }

    // Next character
    private char peek() {
        return pos + 1 < source.length()
            ? source.charAt(pos + 1)
            : '\0';
    }

    // Move to next character
    private void advance() {

        if (current() == '\n') {
            line++;
            column = 1;
        } else {
            column++;
        }

        pos++;
    }

    // Add token
    private void add(TokenType type, String text, int l, int c) {
        tokens.add(new Token(type, text, l, c));
    }

    // Report lexical error
    private void error(String message, int l, int c) {
        throw new RuntimeException(
            "Lexical error at line " + l +
            ", column " + c + ": " + message
        );
    }

    private int topIndent() {
        return indents.get(indents.size() - 1);
    }

    // ================= MAIN SCANNER =================

    public List<Token> scan() {

        boolean atLineStart = true;

        while (pos < source.length()) {

            // ===== INDENTATION =====

            if (atLineStart) {

                int width = 0;
                int startColumn = column;

                while (current() == ' ' || current() == '\t') {

                    width += current() == '\t' ? 4 : 1;
                    advance();
                }

                // Empty line or comment-only line
                if (pos >= source.length()
                    || current() == '\n'
                    || current() == '\r'
                    || current() == '#') {

                    while (pos < source.length()
                        && current() != '\n') {
                        advance();
                    }

                    if (pos < source.length()) {
                        advance();
                    }

                    continue;
                }

                // New indentation level
                if (width > topIndent()) {

                    indents.add(width);

                    add(
                        TokenType.INDENT,
                        "INDENT",
                        line,
                        startColumn
                    );

                }

                // Close indentation levels
                else if (width < topIndent()) {

                    while (width < topIndent()) {

                        indents.remove(indents.size() - 1);

                        add(
                            TokenType.DEDENT,
                            "DEDENT",
                            line,
                            startColumn
                        );
                    }

                    if (width != topIndent()) {
                        error("inconsistent indentation", line, startColumn);
                    }
                }

                atLineStart = false;
            }

            char c = current();

            int startLine = line;
            int startColumn = column;

            // ===== SPACES =====

            if (c == ' ' || c == '\t' || c == '\r') {
                advance();
                continue;
            }

            // ===== NEW LINE =====

            if (c == '\n') {

                add(TokenType.NEWLINE, "\\n", startLine, startColumn);

                advance();

                atLineStart = true;

                continue;
            }

            // ===== COMMENTS =====

            if (c == '#') {

                while (pos < source.length()
                    && current() != '\n') {
                    advance();
                }

                continue;
            }

            // ===== WORDS AND KEYWORDS =====

            if (Character.isLetter(c) || c == '_') {

                StringBuilder word = new StringBuilder();

                while (Character.isLetterOrDigit(current())
                    || current() == '_') {

                    word.append(current());
                    advance();
                }

                String text = word.toString();

                TokenType type = TokenType.ID;

                switch (text) {

                    case "is":
                        type = TokenType.IS;
                        break;

                    case "say":
                        type = TokenType.PRINT;
                        break;

                    case "when":
                        type = TokenType.IF;
                        break;

                    case "otherwise":
                        type = TokenType.ELSE;
                        break;

                    case "loop":
                        type = TokenType.WHILE;
                        break;
                }

                add(type, text, startLine, startColumn);

                continue;
            }

            // ===== STRINGS =====

            if (c == '"') {

                advance();

                StringBuilder text = new StringBuilder();

                while (current() != '"') {

                    if (pos >= source.length() || current() == '\n') {

                        error(
                            "unterminated text (missing closing \")",
                            startLine,
                            startColumn
                        );
                    }

                    text.append(current());
                    advance();
                }

                advance();

                add(
                    TokenType.STRING,
                    text.toString(),
                    startLine,
                    startColumn
                );

                continue;
            }

            // ===== NUMBERS =====

            if (Character.isDigit(c)) {

                StringBuilder number = new StringBuilder();

                while (Character.isDigit(current())) {

                    number.append(current());
                    advance();
                }

                add(
                    TokenType.NUMBER,
                    number.toString(),
                    startLine,
                    startColumn
                );

                continue;
            }

            // ===== OPERATORS =====

            advance();

            switch (c) {

                case '=':

                    if (current() == '=') {
                        advance();
                        add(TokenType.EQEQ, "==", startLine, startColumn);
                    } else {
                        add(TokenType.EQUALS, "=", startLine, startColumn);
                    }

                    break;

                case '!': 

                    if (current() == '=') {
                        advance();
                        add(TokenType.NEQ, "!=", startLine, startColumn);
                    } else {
                        error("expected '=' after '!'", startLine, startColumn);
                    }

                    break;

                case '<':

                    if (current() == '=') {
                        advance();
                        add(TokenType.LTE, "<=", startLine, startColumn);
                    } else {
                        add(TokenType.LT, "<", startLine, startColumn);
                    }

                    break;

                case '>':

                    if (current() == '=') {
                        advance();
                        add(TokenType.GTE, ">=", startLine, startColumn);
                    } else {
                        add(TokenType.GT, ">", startLine, startColumn);
                    }

                    break;

                case '+':
                    add(TokenType.PLUS, "+", startLine, startColumn);
                    break;

                case '-':
                    add(TokenType.MINUS, "-", startLine, startColumn);
                    break;

                case '*':
                    add(TokenType.STAR, "*", startLine, startColumn);
                    break;

                case '/':
                    add(TokenType.SLASH, "/", startLine, startColumn);
                    break;

                case '(':
                    add(TokenType.LPAREN, "(", startLine, startColumn);
                    break;

                case ')':
                    add(TokenType.RPAREN, ")", startLine, startColumn);
                    break;

                case ':':
                    add(TokenType.COLON, ":", startLine, startColumn);
                    break;

                default:
                    error(
                        "unexpected character '" + c + "'",
                        startLine,
                        startColumn
                    );
            }
        }

        // Final newline if missing
        if (!tokens.isEmpty()
            && tokens.get(tokens.size() - 1).type != TokenType.NEWLINE) {

            add(TokenType.NEWLINE, "\\n", line, column);
        }

        // Close remaining blocks
        while (indents.size() > 1) {

            indents.remove(indents.size() - 1);

            add(TokenType.DEDENT, "DEDENT", line, column);
        }

        add(TokenType.EOF, "EOF", line, column);

        return tokens;
    }
}
