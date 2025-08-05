
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.util.Stack;
import java.util.ArrayList;
import java.util.List;

class TreeNode {
    String value;
    TreeNode left, right;
    int x, y; // For visualization

    public TreeNode(String value) {
        this.value = value;
        this.left = this.right = null;
    }
}

class TreeVisualizationPanel extends JPanel {
    private TreeNode root;
    private List<String> calculationSteps;
    private String currentExpression;
    private String postfixExpression;
    
    public TreeVisualizationPanel() {
        this.setPreferredSize(new Dimension(400, 300));
        this.setBackground(Color.WHITE);
        this.calculationSteps = new ArrayList<>();
    }
    
    public void setData(TreeNode root, String expression, String postfix, List<String> steps) {
        this.root = root;
        this.currentExpression = expression;
        this.postfixExpression = postfix;
        this.calculationSteps = new ArrayList<>(steps);
        repaint();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        if (root != null) {
            drawTree(g2d);
        }
        
        drawExpressionInfo(g2d);
        drawCalculationSteps(g2d);
    }
    
    private void drawTree(Graphics2D g2d) {
        if (root == null) return;
        
        // Calculate positions
        calculatePositions(root, getWidth() / 2, 50, getWidth() / 4);
        
        // Draw tree
        drawTreeNode(g2d, root);
    }
    
    private void calculatePositions(TreeNode node, int x, int y, int offset) {
        if (node == null) return;
        
        node.x = x;
        node.y = y;
        
        if (node.left != null) {
            calculatePositions(node.left, x - offset, y + 60, offset / 2);
        }
        if (node.right != null) {
            calculatePositions(node.right, x + offset, y + 60, offset / 2);
        }
    }
    
    private void drawTreeNode(Graphics2D g2d, TreeNode node) {
        if (node == null) return;
        
        // Draw connections
        if (node.left != null) {
            g2d.setColor(Color.BLUE);
            g2d.setStroke(new BasicStroke(2));
            g2d.draw(new Line2D.Double(node.x, node.y + 15, node.left.x, node.left.y - 15));
            drawTreeNode(g2d, node.left);
        }
        if (node.right != null) {
            g2d.setColor(Color.RED);
            g2d.setStroke(new BasicStroke(2));
            g2d.draw(new Line2D.Double(node.x, node.y + 15, node.right.x, node.right.y - 15));
            drawTreeNode(g2d, node.right);
        }
        
        // Draw node
        g2d.setColor(Color.LIGHT_GRAY);
        g2d.fill(new Ellipse2D.Double(node.x - 20, node.y - 15, 40, 30));
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(1));
        g2d.draw(new Ellipse2D.Double(node.x - 20, node.y - 15, 40, 30));
        
        // Draw value
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        FontMetrics fm = g2d.getFontMetrics();
        int textWidth = fm.stringWidth(node.value);
        g2d.drawString(node.value, node.x - textWidth / 2, node.y + 5);
    }
    
    private void drawExpressionInfo(Graphics2D g2d) {
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        
        int y = 20;
        if (currentExpression != null) {
            g2d.drawString("Infix: " + currentExpression, 10, y);
            y += 20;
        }
        if (postfixExpression != null) {
            g2d.drawString("Postfix: " + postfixExpression, 10, y);
        }
    }
    
    private void drawCalculationSteps(Graphics2D g2d) {
        g2d.setColor(Color.DARK_GRAY);
        g2d.setFont(new Font("Arial", Font.PLAIN, 12));
        
        int y = getHeight() - 100;
        g2d.drawString("Calculation Steps:", 10, y);
        y += 15;
        
        for (int i = 0; i < Math.min(calculationSteps.size(), 5); i++) {
            g2d.drawString((i + 1) + ". " + calculationSteps.get(i), 20, y);
            y += 15;
        }
    }
}

public class GraphicalCalculator extends JFrame {

    private JTextField expressionField;
    private TreeVisualizationPanel visualizationPanel;
    private JTextArea stepDisplay;
    private List<String> calculationSteps;

    public GraphicalCalculator() {
        setTitle("Advanced Graphical Calculator with Visualization");
        setSize(800, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        calculationSteps = new ArrayList<>();

        initComponents();
    }

    private void initComponents() {
        // Main calculator panel
        JPanel calculatorPanel = new JPanel();
        calculatorPanel.setLayout(new GridLayout(6, 4, 5, 5));

        expressionField = new JTextField();
        expressionField.setHorizontalAlignment(JTextField.RIGHT);
        expressionField.setFont(new Font("Arial", Font.BOLD, 18));
        expressionField.setEditable(false);

        String[] buttonLabels = {
                "C", "CE", "⌫", "/",
                "7", "8", "9", "*",
                "4", "5", "6", "-",
                "1", "2", "3", "+",
                "0", ".", "=", "(",
                ")", "±", "√", "^"
        };

        for (String label : buttonLabels) {
            JButton button = new JButton(label);
            button.setFont(new Font("Arial", Font.BOLD, 14));
            button.addActionListener(new CalculatorButtonActionListener());
            calculatorPanel.add(button);
        }

        // Visualization panel
        visualizationPanel = new TreeVisualizationPanel();
        
        // Step display
        stepDisplay = new JTextArea();
        stepDisplay.setEditable(false);
        stepDisplay.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(stepDisplay);
        scrollPane.setPreferredSize(new Dimension(300, 200));

        // Layout
        setLayout(new BorderLayout(10, 10));
        
        // Top panel for expression field
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(expressionField, BorderLayout.CENTER);
        
        // Center panel for calculator and visualization
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                calculatorPanel, visualizationPanel);
        splitPane.setDividerLocation(400);
        
        // Bottom panel for steps
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(new JLabel("Calculation Steps:"), BorderLayout.NORTH);
        bottomPanel.add(scrollPane, BorderLayout.CENTER);
        
        add(topPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private class CalculatorButtonActionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            JButton source = (JButton) e.getSource();
            String buttonText = source.getText();

            switch (buttonText) {
                case "=":
                    evaluateExpression();
                    break;
                case "C":
                    expressionField.setText("");
                    clearVisualization();
                    break;
                case "CE":
                    expressionField.setText("");
                    clearVisualization();
                    break;
                case "⌫":
                    String currentText = expressionField.getText();
                    if (!currentText.isEmpty()) {
                        expressionField.setText(currentText.substring(0, currentText.length() - 1));
                    }
                    break;
                case "±":
                    toggleSign();
                    break;
                case "√":
                    expressionField.setText(expressionField.getText() + "√");
                    break;
                case "^":
                    expressionField.setText(expressionField.getText() + "^");
                    break;
                default:
                    expressionField.setText(expressionField.getText() + buttonText);
                    break;
            }
        }

        private void clearVisualization() {
            visualizationPanel.setData(null, null, null, new ArrayList<>());
            stepDisplay.setText("");
            calculationSteps.clear();
        }

        private void evaluateExpression() {
            String expression = expressionField.getText();
            if (expression.isEmpty()) return;
            
            try {
                calculationSteps.clear();
                String result = evaluateExpressionString(expression);
                expressionField.setText(result);
                updateStepDisplay();
            } catch (Exception ex) {
                expressionField.setText("Error");
                clearVisualization();
            }
        }

        private void toggleSign() {
            String currentText = expressionField.getText();
            if (!currentText.isEmpty()) {
                if (currentText.startsWith("-")) {
                    expressionField.setText(currentText.substring(1));
                } else {
                    expressionField.setText("-" + currentText);
                }
            }
        }

        private String evaluateExpressionString(String expression) {
            try {
                calculationSteps.add("Original expression: " + expression);
                
                // Handle special functions
                expression = handleSpecialFunctions(expression);
                calculationSteps.add("After special functions: " + expression);
                
                String postfixExpression = infixToPostfix(expression);
                calculationSteps.add("Postfix conversion: " + postfixExpression);
                
                TreeNode root = buildExpressionTree(postfixExpression);
                calculationSteps.add("Expression tree built successfully");
                
                double result = evaluateTree(root);
                calculationSteps.add("Final result: " + result);
                
                // Update visualization
                visualizationPanel.setData(root, expression, postfixExpression, calculationSteps);
                
                // Format result
                if (result == (long) result) {
                    return String.valueOf((long) result);
                } else {
                    return String.format("%.6f", result).replaceAll("0*$", "").replaceAll("\\.$", "");
                }
            } catch (Exception e) {
                throw new ArithmeticException("Invalid expression");
            }
        }

        private void updateStepDisplay() {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < calculationSteps.size(); i++) {
                sb.append((i + 1) + ". " + calculationSteps.get(i) + "\n");
            }
            stepDisplay.setText(sb.toString());
        }

        private String handleSpecialFunctions(String expression) {
            // Handle square root
            expression = expression.replaceAll("√", "sqrt");
            
            // Handle power
            expression = expression.replaceAll("\\^", "**");
            
            return expression;
        }

        private String infixToPostfix(String infix) {
            Stack<Character> operators = new Stack<>();
            StringBuilder postfix = new StringBuilder();
            StringBuilder number = new StringBuilder();

            for (int i = 0; i < infix.length(); i++) {
                char c = infix.charAt(i);
                
                if (Character.isDigit(c) || c == '.') {
                    number.append(c);
                } else if (c == '+' || c == '-' || c == '*' || c == '/') {
                    // Add the complete number to postfix
                    if (number.length() > 0) {
                        postfix.append(number.toString()).append(" ");
                        number.setLength(0);
                    }
                    
                    while (!operators.isEmpty() && getPrecedence(operators.peek()) >= getPrecedence(c)) {
                        postfix.append(operators.pop()).append(" ");
                    }
                    operators.push(c);
                } else if (c == '(') {
                    if (number.length() > 0) {
                        postfix.append(number.toString()).append(" ");
                        number.setLength(0);
                    }
                    operators.push(c);
                } else if (c == ')') {
                    if (number.length() > 0) {
                        postfix.append(number.toString()).append(" ");
                        number.setLength(0);
                    }
                    while (!operators.isEmpty() && operators.peek() != '(') {
                        postfix.append(operators.pop()).append(" ");
                    }
                    if (!operators.isEmpty() && operators.peek() == '(') {
                        operators.pop(); // Remove '('
                    }
                }
            }
            
            // Add remaining number
            if (number.length() > 0) {
                postfix.append(number.toString()).append(" ");
            }
            
            // Add remaining operators
            while (!operators.isEmpty()) {
                postfix.append(operators.pop()).append(" ");
            }

            return postfix.toString().trim();
        }

        private int getPrecedence(char operator) {
            if (operator == '+' || operator == '-') {
                return 1;
            } else if (operator == '*' || operator == '/') {
                return 2;
            }
            return 0;
        }

        private TreeNode buildExpressionTree(String postfix) {
            Stack<TreeNode> stack = new Stack<>();
            String[] tokens = postfix.split("\\s+");

            for (String token : tokens) {
                if (token.isEmpty()) continue;
                
                if (isNumber(token)) {
                    stack.push(new TreeNode(token));
                } else {
                    if (stack.size() < 2) {
                        throw new ArithmeticException("Invalid expression");
                    }
                    TreeNode right = stack.pop();
                    TreeNode left = stack.pop();
                    TreeNode operatorNode = new TreeNode(token);
                    operatorNode.left = left;
                    operatorNode.right = right;
                    stack.push(operatorNode);
                }
            }

            if (stack.size() != 1) {
                throw new ArithmeticException("Invalid expression");
            }
            return stack.pop();
        }

        private boolean isNumber(String str) {
            try {
                Double.parseDouble(str);
                return true;
            } catch (NumberFormatException e) {
                return false;
            }
        }

        private double evaluateTree(TreeNode root) {
            if (root == null) return 0;

            if (root.left == null && root.right == null) {
                return Double.parseDouble(root.value);
            }

            double leftValue = evaluateTree(root.left);
            double rightValue = evaluateTree(root.right);
            
            calculationSteps.add("Evaluating: " + leftValue + " " + root.value + " " + rightValue);

            switch (root.value) {
                case "+":
                    return leftValue + rightValue;
                case "-":
                    return leftValue - rightValue;
                case "*":
                    return leftValue * rightValue;
                case "/":
                    if (rightValue == 0) {
                        throw new ArithmeticException("Division by zero");
                    }
                    return leftValue / rightValue;
                default:
                    return 0;
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GraphicalCalculator calculator = new GraphicalCalculator();
            calculator.setVisible(true);
        });
    }
}
       
