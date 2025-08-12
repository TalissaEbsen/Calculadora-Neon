import java.awt.*;
import java.awt.event.*;
import java.util.Stack;
import javax.swing.*;

/**
 * Classe que implementa uma calculadora gráfica com tema neon.
 * Suporta operações básicas (+, -, *, /) e números decimais.
 * A interface é construída com Swing e usa efeito de som ao clicar.
 */
public class CalculadoraMagicaNeon extends JFrame {

    private JTextField visor;
    private StringBuilder entrada = new StringBuilder();

    /**
     * Construtor da calculadora.
     * Configura a janela, visor, botões e o fundo com gradiente.
     */
    public CalculadoraMagicaNeon() {
        setTitle("Calculadora Mágica Neon");
        setSize(350, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Fundo gradiente
        JPanel painelFundo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint grad = new GradientPaint(0, 0, Color.BLACK, getWidth(), getHeight(), new Color(0, 0, 40));
                g2d.setPaint(grad);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        painelFundo.setLayout(new BorderLayout());
        add(painelFundo);

        // Visor
        visor = new JTextField();
        visor.setFont(new Font("Consolas", Font.BOLD, 28));
        visor.setBackground(Color.BLACK);
        visor.setForeground(Color.GREEN);
        visor.setHorizontalAlignment(JTextField.RIGHT);
        visor.setEditable(false);
        visor.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        painelFundo.add(visor, BorderLayout.NORTH);

        // Painel de botões
        JPanel painelBotoes = new JPanel(new GridLayout(5, 4, 8, 8));
        painelBotoes.setOpaque(false);

        String[] botoes = {
            "7", "8", "9", "/",
            "4", "5", "6", "*",
            "1", "2", "3", "-",
            "0", ".", "=", "+",
            "C", "", "", ""
        };

        for (String texto : botoes) {
            JButton botao;
            if (texto.isEmpty()) {
                botao = new JButton();
                botao.setEnabled(false);
                botao.setOpaque(false);
                botao.setContentAreaFilled(false);
                botao.setBorderPainted(false);
            } else {
                botao = criarBotaoNeon(texto);
            }
            painelBotoes.add(botao);
        }

        painelFundo.add(painelBotoes, BorderLayout.CENTER);
    }

    /**
     * Cria um botão estilizado com tema neon e configura suas ações.
     * @param texto texto do botão
     * @return JButton configurado
     */
    private JButton criarBotaoNeon(String texto) {
        JButton botao = new JButton(texto);
        botao.setFont(new Font("Consolas", Font.BOLD, 22));
        botao.setForeground(Color.CYAN);
        botao.setBackground(Color.BLACK);
        botao.setFocusPainted(false);
        botao.setBorder(BorderFactory.createLineBorder(Color.CYAN, 2));
        botao.setOpaque(true);

        // Efeito hover
        botao.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                botao.setForeground(Color.MAGENTA);
                botao.setBorder(BorderFactory.createLineBorder(Color.MAGENTA, 2));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                botao.setForeground(Color.CYAN);
                botao.setBorder(BorderFactory.createLineBorder(Color.CYAN, 2));
            }
        });

        botao.addActionListener(e -> {
           ;

            String cmd = e.getActionCommand();
            if (cmd.equals("C")) {
                entrada.setLength(0);
                visor.setText("");
            } else if (cmd.equals("=")) {
                if (entrada.length() == 0) return;

                String expressao = entrada.toString();

                // Remove operadores no final da expressão
                while (expressao.length() > 0 && isOperador(expressao.charAt(expressao.length() - 1))) {
                    expressao = expressao.substring(0, expressao.length() - 1);
                }

                if (expressao.isEmpty()) {
                    visor.setText("Erro");
                    entrada.setLength(0);
                    return;
                }

                try {
                    double resultado = calcular(expressao);
                    String resultadoStr = formatarResultado(resultado);
                    visor.setText(resultadoStr);
                    entrada.setLength(0);
                    entrada.append(resultadoStr);
                } catch (Exception ex) {
                    visor.setText("Erro");
                    entrada.setLength(0);
                }
            } else {
                // Evitar dois operadores seguidos
                if (entrada.length() > 0) {
                    char ultimo = entrada.charAt(entrada.length() - 1);
                    if (isOperador(ultimo) && isOperador(cmd.charAt(0))) {
                        entrada.setCharAt(entrada.length() - 1, cmd.charAt(0));
                        visor.setText(entrada.toString());
                        return;
                    }
                }
                entrada.append(cmd);
                visor.setText(entrada.toString());
            }
        });

        return botao;
    }

    /**
     * Verifica se o caractere é operador válido (+, -, *, /).
     * @param c caractere
     * @return true se operador
     */
    private boolean isOperador(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/';
    }

    /**
     * Avalia uma expressão matemática simples contendo +, -, *, / e números decimais.
     * @param expr expressão a ser avaliada
     * @return resultado da avaliação
     */
    private double calcular(String expr) {
        expr = expr.replaceAll("\\s+", "");
        Stack<Double> valores = new Stack<>();
        Stack<Character> operadores = new Stack<>();
        int i = 0;
        while (i < expr.length()) {
            char c = expr.charAt(i);
            if (Character.isDigit(c) || c == '.') {
                StringBuilder sb = new StringBuilder();
                while (i < expr.length() && (Character.isDigit(expr.charAt(i)) || expr.charAt(i) == '.')) {
                    sb.append(expr.charAt(i));
                    i++;
                }
                valores.push(Double.parseDouble(sb.toString()));
                continue;
            } else if (isOperador(c)) {
                while (!operadores.isEmpty() && precedencia(operadores.peek()) >= precedencia(c)) {
                    double b = valores.pop();
                    double a = valores.pop();
                    char op = operadores.pop();
                    valores.push(aplicarOperador(a, b, op));
                }
                operadores.push(c);
            } else {
                throw new RuntimeException("Caractere inválido: " + c);
            }
            i++;
        }
        while (!operadores.isEmpty()) {
            double b = valores.pop();
            double a = valores.pop();
            char op = operadores.pop();
            valores.push(aplicarOperador(a, b, op));
        }
        return valores.pop();
    }

    /**
     * Retorna precedência do operador para avaliação correta.
     * @param op operador (+, -, *, /)
     * @return prioridade (maior valor = maior precedência)
     */
    private int precedencia(char op) {
        if (op == '+' || op == '-') return 1;
        if (op == '*' || op == '/') return 2;
        return 0;
    }

    /**
     * Aplica operação matemática entre dois operandos.
     * @param a primeiro operando
     * @param b segundo operando
     * @param op operador (+, -, *, /)
     * @return resultado da operação
     */
    private double aplicarOperador(double a, double b, char op) {
        switch (op) {
            case '+': return a + b;
            case '-': return a - b;
            case '*': return a * b;
            case '/':
                if (b == 0) throw new ArithmeticException("Divisão por zero");
                return a / b;
            default: throw new RuntimeException("Operador desconhecido: " + op);
        }
    }

    /**
     * Formata o resultado para remover .0 se for inteiro.
     * @param res resultado double
     * @return string formatada
     */
    private String formatarResultado(double res) {
        if (res == (long) res)
            return String.format("%d", (long) res);
        else
            return String.format("%s", res);
    }

    /**
     * Método principal para inicializar a calculadora.
     * @param args argumentos de linha de comando (não usados)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CalculadoraMagicaNeon().setVisible(true));
    }
}
