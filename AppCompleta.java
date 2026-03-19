import javax.swing.*;
import java.awt.*;
import java.awt.List;
import java.util.ArrayList;
import java.util.Stack;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.*;

public class AppCompleta extends JFrame {

    private JTextField campoExpresion;
    private JTextArea areaResultado;

    // ================= NODO =================
    static class Nodo {
        String valor;
        Nodo izquierda, derecha;

        Nodo(String valor) {
            this.valor = valor;
        }
    }

    // ================= ARBOL =================
    static class ArbolExpresion {

        public Nodo construirArbol(String expr) {
            List<String> postfija = infijoAPostfijo(expr);
            Stack<Nodo> pila = new Stack<>();

            for (String token : postfija) {
                if (!esOperador(token)) {
                    pila.push(new Nodo(token));
                } else if (token.equals("√")) {
                    Nodo nodo = new Nodo(token);
                    nodo.derecha = pila.pop();
                    pila.push(nodo);
                } else {
                    Nodo der = pila.pop();
                    Nodo izq = pila.pop();
                    Nodo nuevo = new Nodo(token);
                    nuevo.izquierda = izq;
                    nuevo.derecha = der;
                    pila.push(nuevo);
                }
            }
            return pila.pop();
        }

        // ✅ CORREGIDO
        public List<String> infijoAPostfijo(String expr) {
            List<String> salida = new ArrayList<>();
            Stack<String> operadores = new Stack<>();

            for (int i = 0; i < expr.length(); i++) {
                char c = expr.charAt(i);
                String token = String.valueOf(c);

                if (Character.isLetterOrDigit(c)) {
                    salida.add(token);
                } else if (c == '(') {
                    operadores.push(token);
                } else if (c == ')') {
                    while (!operadores.isEmpty() && !operadores.peek().equals("(")) {
                        salida.add(operadores.pop());
                    }
                    if (!operadores.isEmpty()) operadores.pop();
                } else {
                    while (!operadores.isEmpty() &&
                            !operadores.peek().equals("(") &&
                            (
                                prioridad(operadores.peek()) > prioridad(token) ||
                                (prioridad(operadores.peek()) == prioridad(token) && !token.equals("^"))
                            )
                    ) {
                        salida.add(operadores.pop());
                    }
                    operadores.push(token);
                }
            }

            while (!operadores.isEmpty()) {
                salida.add(operadores.pop());
            }

            return salida;
        }

        private int prioridad(String op) {
            switch (op) {
                case "+": case "-": return 1;
                case "*": case "/": return 2;
                case "^": return 3;
                case "√": return 4;
            }
            return 0;
        }

        private boolean esOperador(String s) {
            return "+-*/^√".contains(s);
        }

        public void inorden(Nodo n, StringBuilder sb) {
            if (n != null) {
                inorden(n.izquierda, sb);
                sb.append(n.valor).append(" ");
                inorden(n.derecha, sb);
            }
        }

        public void preorden(Nodo n, StringBuilder sb) {
            if (n != null) {
                sb.append(n.valor).append(" ");
                preorden(n.izquierda, sb);
                preorden(n.derecha, sb);
            }
        }

        public void postorden(Nodo n, StringBuilder sb) {
            if (n != null) {
                postorden(n.izquierda, sb);
                postorden(n.derecha, sb);
                sb.append(n.valor).append(" ");
            }
        }
    }

    // ================= EVALUADOR =================
    static class Evaluador {

        public static double evaluar(List<String> postfija, Map<String, Double> valores) {
            Stack<Double> pila = new Stack<>();

            for (String token : postfija) {
                if (!esOperador(token)) {
                    double val = Character.isLetter(token.charAt(0))
                            ? valores.get(token)
                            : Double.parseDouble(token);
                    pila.push(val);
                } else if (token.equals("√")) {
                    double b = pila.pop();
                    pila.push(Math.sqrt(b));
                } else {
                    double b = pila.pop();
                    double a = pila.pop();

                    switch (token) {
                        case "+": pila.push(a + b); break;
                        case "-": pila.push(a - b); break;
                        case "*": pila.push(a * b); break;
                        case "/": pila.push(a / b); break;
                        case "^": pila.push(Math.pow(a, b)); break;
                    }
                }
            }
            return pila.pop();
        }

        private static boolean esOperador(String s) {
            return "+-*/^√".contains(s);
        }
    }

    // ================= VALIDADOR =================
    static class Validador {
        public static boolean esValido(String expr) {
            if (expr == null || expr.isEmpty()) return false;

            int balance = 0;

            for (char c : expr.toCharArray()) {
                if (!Character.isLetterOrDigit(c) &&
                        "+-*/^√()".indexOf(c) == -1) {
                    return false;
                }

                if (c == '(') balance++;
                if (c == ')') balance--;

                if (balance < 0) return false;
            }

            return balance == 0;
        }
    }

    // ================= INTERFAZ =================
    public AppCompleta() {
        setTitle("Calculadora Árbol de Expresión");
        setSize(500, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        campoExpresion = new JTextField();
        areaResultado = new JTextArea();
        areaResultado.setEditable(false);

        JButton boton = new JButton("Calcular");

        setLayout(new BorderLayout());
        add(campoExpresion, BorderLayout.NORTH);
        add(new JScrollPane(areaResultado), BorderLayout.CENTER);
        add(boton, BorderLayout.SOUTH);

        boton.addActionListener(e -> calcular());
    }

    private void calcular() {
        try {
            String expr = campoExpresion.getText().replaceAll("\\s+", "");

            if (!Validador.esValido(expr)) {
                areaResultado.setText("Expresión inválida");
                return;
            }

            Set<String> vars = new HashSet<>();
            for (char c : expr.toCharArray()) {
                if (Character.isLetter(c)) {
                    vars.add(String.valueOf(c));
                }
            }

            Map<String, Double> valores = new HashMap<>();

            for (String v : vars) {
                String input = JOptionPane.showInputDialog("Valor de " + v);
                valores.put(v, Double.parseDouble(input));
            }

            ArbolExpresion arbol = new ArbolExpresion();
            Nodo raiz = arbol.construirArbol(expr);

            StringBuilder sb = new StringBuilder();

            sb.append("Inorden: ");
            arbol.inorden(raiz, sb);

            sb.append("\nPreorden: ");
            arbol.preorden(raiz, sb);

            sb.append("\nPostorden: ");
            arbol.postorden(raiz, sb);

            List<String> post = arbol.infijoAPostfijo(expr);
            double res = Evaluador.evaluar(post, valores);

            sb.append("\n\nResultado: ").append(res);

            areaResultado.setText(sb.toString());

        } catch (Exception e) {
            areaResultado.setText("Error en la expresión");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AppCompleta().setVisible(true));
    }
}