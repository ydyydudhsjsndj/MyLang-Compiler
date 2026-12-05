
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class semantice_analyzer {

    private final Set<String> declared = new HashSet<>();

    // ================= CHECK EXPRESSIONS =================

    private void checkExpr(Expr expr) {

        if (expr.kind == ExprKind.NAME) {

            if (!declared.contains(expr.value)) {

                throw new RuntimeException(
                    "Semantic error: variable '" +
                    expr.value + "' is not declared"
                );
            }

        } else if (expr.kind == ExprKind.BINARY) {

            checkExpr(expr.left);

            checkExpr(expr.right);
        }
    }

    // ================= CHECK STATEMENTS =================

    private void checkStatements(List<Stmt> statements) {

        for (Stmt s : statements) {

            switch (s.kind) {

                // Variable declaration

                case LET:

                    checkExpr(s.expr);

                    if (declared.contains(s.name)) {

                        throw new RuntimeException(
                            "Semantic error: variable '" +
                            s.name + "' is declared twice"
                        );
                    }

                    declared.add(s.name);

                    break;

                // Variable assignment

                case ASSIGN:

                    if (!declared.contains(s.name)) {

                        throw new RuntimeException(
                            "Semantic error: variable '" +
                            s.name + "' is not declared"
                        );
                    }

                    checkExpr(s.expr);

                    break;

                // Print

                case PRINT:

                    checkExpr(s.expr);

                    break;

                // IF

                case IF:

                    checkExpr(s.condition);

                    checkStatements(s.body);

                    checkStatements(s.elseBody);

                    break;

                // WHILE

                case WHILE:

                    checkExpr(s.condition);

                    checkStatements(s.body);

                    break;

                default:

                    throw new IllegalStateException(
                        "Unknown statement kind"
                    );
            }
        }
    }

    // ================= ANALYZE PROGRAM =================

    public void analyze(List<Stmt> program) {

        declared.clear();

        checkStatements(program);
    }
}
