
import java.util.List;

public class CodeGenerator {

    // ================= INDENTATION =================

    private String indent(int depth) {

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < depth; i++) {
            result.append("    ");
        }

        return result.toString();
    }

    // ================= EXPRESSIONS =================

    private String expression(Expr expr) {

        if (expr.kind == ExprKind.NUMBER
            || expr.kind == ExprKind.NAME) {

            return expr.value;
        }

        if (expr.kind == ExprKind.STRING) {

            String escaped = expr.value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"");

            return "\"" + escaped + "\"";
        }

        if (expr.kind == ExprKind.BINARY) {

            return "("
                + expression(expr.left)
                + " "
                + expr.value
                + " "
                + expression(expr.right)
                + ")";
        }

        throw new IllegalStateException("Unknown expression kind");
    }

    // ================= STATEMENTS =================

    private void statements(
        List<Stmt> list,
        StringBuilder out,
        int depth
    ) {

        for (Stmt s : list) {

            String pad = indent(depth);

            switch (s.kind) {

                // Variable declaration

                case LET:

                    out.append(pad)
                       .append("int ")
                       .append(s.name)
                       .append(" = ")
                       .append(expression(s.expr))
                       .append(";\n");

                    break;

                // Assignment

                case ASSIGN:

                    out.append(pad)
                       .append(s.name)
                       .append(" = ")
                       .append(expression(s.expr))
                       .append(";\n");

                    break;

                // Print

                case PRINT:

                    out.append(pad)
                       .append("System.out.println(")
                       .append(expression(s.expr))
                       .append(");\n");

                    break;

                // IF / ELSE

                case IF:

                    out.append(pad)
                       .append("if (")
                       .append(expression(s.condition))
                       .append(") {\n");

                    statements(s.body, out, depth + 1);

                    if (!s.elseBody.isEmpty()) {

                        out.append(pad)
                           .append("} else {\n");

                        statements(s.elseBody, out, depth + 1);
                    }

                    out.append(pad)
                       .append("}\n");

                    break;

                // WHILE

                case WHILE:

                    out.append(pad)
                       .append("while (")
                       .append(expression(s.condition))
                       .append(") {\n");

                    statements(s.body, out, depth + 1);

                    out.append(pad)
                       .append("}\n");

                    break;

                default:

                    throw new IllegalStateException(
                        "Unknown statement kind"
                    );
            }
        }
    }

    // ================= GENERATE JAVA =================

    public String generate(List<Stmt> program) {

        StringBuilder out = new StringBuilder();

        out.append("class GeneratedProgram {\n");

        out.append("    public static void main(String[] args) {\n");

        statements(program, out, 2);

        out.append("    }\n");

        out.append("}\n");

        return out.toString();
    }
}
