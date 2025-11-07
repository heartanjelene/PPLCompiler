package com.simplecpp.compiler.gui;

import com.simplecpp.compiler.ast.AstProgram;
import com.simplecpp.compiler.ast.AstNodes;
import com.simplecpp.compiler.ast.AstNodes.*;
import com.simplecpp.compiler.frontend.Frontend;
import com.simplecpp.compiler.sema.SemanticAnalyzer;
import com.simplecpp.compiler.util.Diagnostics;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.border.CompoundBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Swing GUI for the Mini C++ compiler.
 * Left: source code editor
 * Right: compilation result + program output (from a small interpreter).
 */
public class CompilerGuiMain {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                createAndShowGui();
            }
        });
    }

    private static void createAndShowGui() {
        // Try to use system look and feel for a more native appearance
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Fall back to default if system L&F fails
        }

        JFrame frame = new JFrame("Mini C++ Compiler");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1200, 700);
        frame.setLocationRelativeTo(null);

        // Main container with padding
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(new Color(255, 240, 245));

        // Header with label
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(255, 182, 193));
        headerPanel.setBorder(new CompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(199, 21, 133)),
            new EmptyBorder(15, 20, 15, 20)
        ));
        
        JLabel headerLabel = new JLabel("Mini C++ Compiler");
        headerLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        headerLabel.setForeground(new Color(139, 0, 139));
        headerLabel.setHorizontalAlignment(SwingConstants.LEFT);
        headerPanel.add(headerLabel, BorderLayout.WEST);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Left: code editor panel
        JPanel codePanel = new JPanel(new BorderLayout());
        codePanel.setBorder(new TitledBorder(
            BorderFactory.createLineBorder(new Color(255, 182, 193), 2),
            "Source Code",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font(Font.SANS_SERIF, Font.BOLD, 13),
            new Color(199, 21, 133)
        ));
        codePanel.setBackground(new Color(255, 250, 250));

        JTextArea codeArea = new JTextArea();
        codeArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        codeArea.setLineWrap(false);
        codeArea.setTabSize(4);
        codeArea.setBorder(new EmptyBorder(8, 8, 8, 8));
        codeArea.setBackground(new Color(255, 248, 250));
        codeArea.setForeground(new Color(30, 30, 30));
        codeArea.setCaretColor(new Color(255, 20, 147));
        codeArea.setSelectionColor(new Color(255, 182, 193));
        codeArea.setSelectedTextColor(new Color(139, 0, 139));

        JScrollPane codeScroll = new JScrollPane(codeArea);
        codeScroll.setBorder(BorderFactory.createEmptyBorder());
        codeScroll.setBackground(new Color(255, 250, 250));
        codeScroll.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(255, 182, 193);
                this.trackColor = new Color(255, 240, 245);
            }
        });
        codeScroll.getHorizontalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(255, 182, 193);
                this.trackColor = new Color(255, 240, 245);
            }
        });
        codePanel.add(codeScroll, BorderLayout.CENTER);

        // Right: result / diagnostics / program output panel
        JPanel resultPanel = new JPanel(new BorderLayout());
        resultPanel.setBorder(new TitledBorder(
            BorderFactory.createLineBorder(new Color(255, 182, 193), 2),
            "Output & Results",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font(Font.SANS_SERIF, Font.BOLD, 13),
            new Color(199, 21, 133)
        ));
        resultPanel.setBackground(new Color(255, 250, 250));

        JTextArea resultArea = new JTextArea();
        resultArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setBorder(new EmptyBorder(8, 8, 8, 8));
        resultArea.setBackground(new Color(255, 248, 250));
        resultArea.setForeground(new Color(50, 50, 50));

        JScrollPane resultScroll = new JScrollPane(resultArea);
        resultScroll.setBorder(BorderFactory.createEmptyBorder());
        resultScroll.setBackground(new Color(255, 250, 250));
        resultScroll.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(255, 182, 193);
                this.trackColor = new Color(255, 240, 245);
            }
        });
        resultScroll.getHorizontalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(255, 182, 193);
                this.trackColor = new Color(255, 240, 245);
            }
        });
        resultPanel.add(resultScroll, BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                codePanel,
                resultPanel
        );
        splitPane.setResizeWeight(0.55); // ~55% code, 45% result
        splitPane.setDividerSize(8);
        splitPane.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));
        splitPane.setBackground(new Color(255, 240, 245));

        // Toolbar with buttons
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        toolbar.setBorder(new EmptyBorder(5, 5, 5, 5));
        toolbar.setBackground(new Color(255, 240, 245));

        JButton compileButton = new JButton("▶ Compile & Run");
        compileButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        compileButton.setPreferredSize(new Dimension(160, 38));
        // Use a darker, more vibrant pink for better visibility
        compileButton.setBackground(new Color(199, 21, 133));
        compileButton.setForeground(Color.WHITE);
        compileButton.setFocusPainted(false);
        compileButton.setBorderPainted(false);
        compileButton.setOpaque(true);
        compileButton.setContentAreaFilled(true);
        compileButton.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(139, 0, 139), 2),
            BorderFactory.createEmptyBorder(6, 18, 6, 18)
        ));
        compileButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        compileButton.setToolTipText("Compile the source code and run it");

        JButton clearButton = new JButton("Clear");
        clearButton.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        clearButton.setPreferredSize(new Dimension(100, 35));
        clearButton.setBackground(new Color(255, 240, 245));
        clearButton.setForeground(new Color(199, 21, 133));
        clearButton.setFocusPainted(false);
        clearButton.setBorderPainted(true);
        clearButton.setOpaque(true);
        clearButton.setContentAreaFilled(true);
        clearButton.setBorder(new EmptyBorder(5, 15, 5, 15));
        clearButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        clearButton.setToolTipText("Clear both code and output areas");

        // Add hover effects
        compileButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                compileButton.setBackground(new Color(219, 39, 119));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                compileButton.setBackground(new Color(199, 21, 133));
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                compileButton.setBackground(new Color(139, 0, 139));
            }
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                compileButton.setBackground(new Color(199, 21, 133));
            }
        });

        clearButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                clearButton.setBackground(new Color(255, 228, 225));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                clearButton.setBackground(new Color(255, 240, 245));
            }
            public void mousePressed(java.awt.event.MouseEvent evt) {
                clearButton.setBackground(new Color(255, 192, 203));
            }
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                clearButton.setBackground(new Color(255, 240, 245));
            }
        });

        toolbar.add(compileButton);
        toolbar.add(clearButton);

        // Create a container for toolbar and split pane
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(new Color(255, 240, 245));
        contentPanel.add(toolbar, BorderLayout.NORTH);
        contentPanel.add(splitPane, BorderLayout.CENTER);
        
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        frame.setContentPane(mainPanel);

        // Compile + run action
        compileButton.addActionListener(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String source = codeArea.getText();
                if (source.trim().isEmpty()) {
                    resultArea.setText("No source code to compile.");
                    return;
                }

                Diagnostics diags = new Diagnostics();
                AstProgram program;

                // 1. Frontend: parse to AST
                try {
                    program = Frontend.parseSource(source, diags);
                } catch (IOException ex) {
                    resultArea.setText("I/O error during compilation:\n" + ex.getMessage());
                    return;
                } catch (Exception ex) {
                    resultArea.setText("Unexpected error during frontend compilation:\n" + ex.toString());
                    return;
                }

                if (diags.hasErrors()) {
                    resultArea.setText("Compilation failed.\n\n" + diags.toString());
                    return;
                }

                // 2. Semantic analysis
                SemanticAnalyzer sema = new SemanticAnalyzer(diags);
                sema.analyze(program);

                if (diags.hasErrors()) {
                    resultArea.setText("Compilation failed.\n\n" + diags.toString());
                    return;
                }

                // 3. Interpret the program to get output
                try {
                    String output = MiniInterpreter.run(program, frame);
                    StringBuilder sb = new StringBuilder();

                    // First show program output
                    sb.append("Program output:\n");
                    if (output.isEmpty()) {
                        sb.append("[no output]");
                    } else {
                        sb.append(output);
                    }

                    // Then the compilation status
                    sb.append("\n\n");
                    sb.append("Compilation successful.\n");
                    sb.append("No lexical, syntax, or semantic errors were reported.");

                    resultArea.setText(sb.toString());
                } catch (RuntimeException ex) {
                    resultArea.setText(
                            "Compilation successful, but a runtime error occurred:\n" +
                                    ex.toString()
                    );
                }
            }
        });

        // Clear action
        clearButton.addActionListener(new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                codeArea.setText("");
                resultArea.setText("");
            }
        });

        frame.setVisible(true);
    }

    /**
     * Tiny interpreter for the supported Mini C++ subset.
     * Supports:
     *  - variable declarations & assignments
     *  - implicit variable creation on first assignment / first cin
     *  - cin >> x, y, ...
     *  - cout << expr, expr, ...
     *  - integer, bool, and string literals
     *  - +, -, *, /, %, comparisons, &&, ||
     */
    private static class MiniInterpreter {

        private static class Value {
            final AstNodes.ValueType type;
            Object value;

            Value(AstNodes.ValueType type, Object value) {
                this.type = type;
                this.value = value;
            }
        }

        private final Map<String, Value> env = new HashMap<>();
        private final StringBuilder output = new StringBuilder();
        private final Component parentForDialogs;

        private MiniInterpreter(Component parentForDialogs) {
            this.parentForDialogs = parentForDialogs;
        }

        static String run(AstProgram program, Component parent) {
            MiniInterpreter interp = new MiniInterpreter(parent);
            // AstProgram usually wraps a Program node as its root
            interp.execProgram(program.root);
            return interp.output.toString();
        }

        private void execProgram(AstNodes.Program prog) {
            execBlock(prog.statements);
        }

        private void execBlock(java.util.List<AstNodes.Stmt> stmts) {
            for (AstNodes.Stmt s : stmts) {
                execStmt(s);
            }
        }

        private void execStmt(AstNodes.Stmt stmt) {
            if (stmt instanceof AstNodes.Block b) {
                execBlock(b.statements);

            } else if (stmt instanceof AstNodes.Decl d) {
                Value initial;
                if (d.initOrNull != null) {
                    initial = evalExpr(d.initOrNull);
                } else {
                    // default values
                    initial = switch (d.type) {
                        case INT -> new Value(d.type, 0);
                        case BOOL -> new Value(d.type, false);
                        case STRING -> new Value(d.type, "");
                    };
                }
                env.put(d.name, initial);

            } else if (stmt instanceof AstNodes.Assign a) {
                Value v = evalExpr(a.value);
                Value existing = env.get(a.name);
                if (existing == null) {
                    // Implicit declaration on first assignment
                    env.put(a.name, new Value(v.type, v.value));
                } else {
                    existing.value = v.value;
                }

            } else if (stmt instanceof AstNodes.Cin cin) {
                for (String name : cin.names) {
                    Value existing = env.get(name);
                    if (existing == null) {
                        // Implicit declaration for input vars: assume INT by default
                        existing = new Value(AstNodes.ValueType.INT, 0);
                        env.put(name, existing);
                    }
                    String prompt = "Enter value for " + name + " (" + existing.type + "):";
                    String text = JOptionPane.showInputDialog(
                            parentForDialogs,
                            prompt,
                            "Program input",
                            JOptionPane.QUESTION_MESSAGE
                    );
                    if (text == null) {
                        // User cancelled – leave value as is
                        continue;
                    }
                    text = text.trim();
                    switch (existing.type) {
                        case INT -> existing.value = Integer.parseInt(text);
                        case BOOL -> existing.value = Boolean.parseBoolean(text);
                        case STRING -> existing.value = text;
                    }
                }

            } else if (stmt instanceof AstNodes.Cout cout) {
                for (AstNodes.Expr e : cout.items) {
                    Value v = evalExpr(e);
                    output.append(String.valueOf(v.value));
                }
                // newline after each cout statement
                output.append(System.lineSeparator());

            } else if (stmt instanceof AstNodes.If iff) {
                Value cond = evalExpr(iff.condition);
                boolean b = asBool(cond);
                if (b) {
                    execStmt(iff.thenBranch);
                } else if (iff.elseBranch != null) {
                    execStmt(iff.elseBranch);
                }

            } else if (stmt instanceof AstNodes.While wh) {
                while (asBool(evalExpr(wh.condition))) {
                    execStmt(wh.body);
                }

            } else {
                throw new RuntimeException("Runtime error: unsupported statement kind: " + stmt.getClass().getSimpleName());
            }
        }

        private Value evalExpr(AstNodes.Expr expr) {
            if (expr instanceof AstNodes.IntLit i) {
                return new Value(AstNodes.ValueType.INT, i.value);
            }
            if (expr instanceof AstNodes.BoolLit b) {
                return new Value(AstNodes.ValueType.BOOL, b.value);
            }
            if (expr instanceof AstNodes.StringLit s) {
                return new Value(AstNodes.ValueType.STRING, s.value);
            }
            if (expr instanceof AstNodes.Id id) {
                Value v = env.get(id.name);
                if (v == null) {
                    throw new RuntimeException("Runtime error: use of undeclared variable '" + id.name + "'");
                }
                return v;
            }
            if (expr instanceof AstNodes.Unary u) {
                Value inner = evalExpr(u.inner);
                return switch (u.op) {
                    case NEG -> new Value(AstNodes.ValueType.INT, -asInt(inner));
                    case NOT -> new Value(AstNodes.ValueType.BOOL, !asBool(inner));
                };
            }
            if (expr instanceof AstNodes.Binary b) {
                Value left = evalExpr(b.left);
                Value right = evalExpr(b.right);
                return switch (b.op) {
                    case ADD -> {
                        if (left.type == AstNodes.ValueType.STRING || right.type == AstNodes.ValueType.STRING) {
                            yield new Value(AstNodes.ValueType.STRING,
                                    String.valueOf(left.value) + right.value);
                        } else {
                            yield new Value(AstNodes.ValueType.INT,
                                    asInt(left) + asInt(right));
                        }
                    }
                    case SUB -> new Value(AstNodes.ValueType.INT, asInt(left) - asInt(right));
                    case MUL -> new Value(AstNodes.ValueType.INT, asInt(left) * asInt(right));
                    case DIV -> new Value(AstNodes.ValueType.INT, asInt(left) / asInt(right));
                    case MOD -> new Value(AstNodes.ValueType.INT, asInt(left) % asInt(right));
                    case EQ  -> new Value(AstNodes.ValueType.BOOL, left.value == null ? right.value == null : left.value.equals(right.value));
                    case NEQ -> new Value(AstNodes.ValueType.BOOL, !(left.value == null ? right.value == null : left.value.equals(right.value)));
                    case LT  -> new Value(AstNodes.ValueType.BOOL, asInt(left) <  asInt(right));
                    case LTE -> new Value(AstNodes.ValueType.BOOL, asInt(left) <= asInt(right));
                    case GT  -> new Value(AstNodes.ValueType.BOOL, asInt(left) >  asInt(right));
                    case GTE -> new Value(AstNodes.ValueType.BOOL, asInt(left) >= asInt(right));
                    case AND -> new Value(AstNodes.ValueType.BOOL, asBool(left) && asBool(right));
                    case OR  -> new Value(AstNodes.ValueType.BOOL, asBool(left) || asBool(right));
                };
            }

            throw new RuntimeException("Runtime error: unsupported expression kind: " + expr.getClass().getSimpleName());
        }

        private int asInt(Value v) {
            if (v.type != AstNodes.ValueType.INT) {
                throw new RuntimeException("Expected INT value, got " + v.type);
            }
            return (Integer) v.value;
        }

        private boolean asBool(Value v) {
            if (v.type != AstNodes.ValueType.BOOL) {
                throw new RuntimeException("Expected BOOL value, got " + v.type);
            }
            return (Boolean) v.value;
        }
    }
}
