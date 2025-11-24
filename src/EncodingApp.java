import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

public class EncodingApp extends JFrame {
    // Компоненты GUI
    private JTextField inputField;
    private JTextArea intermediateArea;
    private JTextArea resultArea;
    private JPanel graphPanel;
    private JButton encodeButton;
    private JComboBox<String> encodingTypeCombo;

    // Константы для кодирования 2B1Q
    private static final double LEVEL_00 = -2.5;
    private static final double LEVEL_01 = -0.833;
    private static final double LEVEL_11 = 0.833;
    private static final double LEVEL_10 = 2.5;

    // Константы для NRZ
    private static final double NRZ_HIGH = 1.0;  // Уровень для '1'
    private static final double NRZ_LOW = -1.0;  // Уровень для '0'

    // Переменные для хранения данных
    private List<Double> encodedLevels = new ArrayList<>();
    private String currentEncodingType = "NRZ";
    private String inputBits = "";

    public EncodingApp() {
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Signal Encoder - NRZ and 2B1Q");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Панель ввода
        JPanel inputPanel = new JPanel(new FlowLayout());
        inputPanel.add(new JLabel("Input (4-8 bits):"));
        inputField = new JTextField(10);
        inputPanel.add(inputField);

        inputPanel.add(new JLabel("Encoding:"));
        encodingTypeCombo = new JComboBox<>(new String[]{"NRZ", "2B1Q"});
        inputPanel.add(encodingTypeCombo);

        encodeButton = new JButton("Encode");
        inputPanel.add(encodeButton);

        // Панель промежуточных результатов
        JPanel intermediatePanel = new JPanel(new BorderLayout());
        intermediatePanel.setBorder(BorderFactory.createTitledBorder("Intermediate Bit Codes"));
        intermediateArea = new JTextArea(6, 25);
        intermediateArea.setEditable(false);
        intermediatePanel.add(new JScrollPane(intermediateArea), BorderLayout.CENTER);

        // Панель результатов
        JPanel resultPanel = new JPanel(new BorderLayout());
        resultPanel.setBorder(BorderFactory.createTitledBorder("Encoding Result"));
        resultArea = new JTextArea(6, 25);
        resultArea.setEditable(false);
        resultPanel.add(new JScrollPane(resultArea), BorderLayout.CENTER);

        // Графическая панель
        graphPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawSignal(g);
            }
        };
        graphPanel.setPreferredSize(new Dimension(500, 250));
        graphPanel.setBorder(BorderFactory.createTitledBorder("Signal Graph"));

        // Размещение компонентов
        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        topPanel.add(inputPanel);
        topPanel.add(intermediatePanel);

        JPanel bottomPanel = new JPanel(new GridLayout(2, 1));
        bottomPanel.add(resultPanel);
        bottomPanel.add(graphPanel);

        add(topPanel, BorderLayout.NORTH);
        add(bottomPanel, BorderLayout.CENTER);

        // Обработчики событий
        encodeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                encodeSequence();
            }
        });

        encodingTypeCombo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                currentEncodingType = (String) encodingTypeCombo.getSelectedItem();
                if (!inputBits.isEmpty()) {
                    encodeSequence(); // Перекодировать при смене типа
                }
            }
        });

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void encodeSequence() {
        String input = inputField.getText().trim();
        currentEncodingType = (String) encodingTypeCombo.getSelectedItem();

        // Проверка ввода
        if (!isValidInput(input)) {
            JOptionPane.showMessageDialog(this,
                    "Invalid input! Please enter 4-8 bits (only 0 and 1 characters).",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        inputBits = input;
        encodedLevels.clear();
        intermediateArea.setText("");
        resultArea.setText("");

        StringBuilder intermediateText = new StringBuilder();
        StringBuilder resultText = new StringBuilder();

        if ("NRZ".equals(currentEncodingType)) {
            encodeNRZ(input, intermediateText, resultText);
        } else {
            encode2B1Q(input, intermediateText, resultText);
        }

        intermediateArea.setText(intermediateText.toString());
        resultArea.setText(resultText.toString());
        graphPanel.repaint();
    }

    private void encodeNRZ(String input, StringBuilder intermediateText, StringBuilder resultText) {
        intermediateText.append("NRZ ENCODING\n");
        intermediateText.append("============\n");
        intermediateText.append("Input bits: ").append(input).append("\n\n");

        resultText.append("NRZ ENCODING RESULT\n");
        resultText.append("===================\n");

        for (int i = 0; i < input.length(); i++) {
            char bit = input.charAt(i);
            double level = (bit == '1') ? NRZ_HIGH : NRZ_LOW;
            encodedLevels.add(level);

            intermediateText.append("Bit ").append(bit).append(" -> ");
            resultText.append("Bit ").append(bit).append(" -> ");

            if (bit == '1') {
                intermediateText.append("High level (+1.0V)\n");
                resultText.append(String.format("Level %.1fV\n", level));
            } else {
                intermediateText.append("Low level (-1.0V)\n");
                resultText.append(String.format("Level %.1fV\n", level));
            }
        }

        // Анализ NRZ
        resultText.append("\nNRZ ANALYSIS:\n");
        if (input.contains("1111") || input.contains("0000")) {
            resultText.append("⚠️ Warning: Long sequence of ones/zeros detected!\n");
            resultText.append("   This may cause synchronization problems.\n");
        }
        resultText.append("• Fundamental frequency: ").append(input.length()/2).append(" Hz\n");
        resultText.append("• Spectrum: 0 to ").append(input.length()/2).append(" Hz\n");
    }

    private void encode2B1Q(String input, StringBuilder intermediateText, StringBuilder resultText) {
        intermediateText.append("2B1Q ENCODING\n");
        intermediateText.append("=============\n");
        intermediateText.append("Input bits: ").append(input).append("\n");

        List<String> bitPairs = getBitPairs(input);
        intermediateText.append("Bit pairs: ").append(bitPairs).append("\n\n");

        resultText.append("2B1Q ENCODING RESULT\n");
        resultText.append("====================\n");

        for (String pair : bitPairs) {
            double level = encodeBitPair(pair);
            encodedLevels.add(level);

            intermediateText.append("Pair ").append(pair).append(" -> ");
            resultText.append("Pair ").append(pair).append(" -> ");

            switch (pair) {
                case "00":
                    intermediateText.append("Level -2.5V\n");
                    resultText.append(String.format("Level %.3fV\n", level));
                    break;
                case "01":
                    intermediateText.append("Level -0.833V\n");
                    resultText.append(String.format("Level %.3fV\n", level));
                    break;
                case "11":
                    intermediateText.append("Level +0.833V\n");
                    resultText.append(String.format("Level %.3fV\n", level));
                    break;
                case "10":
                    intermediateText.append("Level +2.5V\n");
                    resultText.append(String.format("Level %.3fV\n", level));
                    break;
            }
        }

        // Анализ 2B1Q
        resultText.append("\n2B1Q ANALYSIS:\n");
        resultText.append("• Baud rate: ").append(bitPairs.size()).append(" symbols\n");
        resultText.append("• Data rate: ").append(input.length()).append(" bps\n");
        resultText.append("• Spectrum efficiency: 2x better than NRZ\n");
    }

    private boolean isValidInput(String input) {
        if (input.length() < 4 || input.length() > 8) {
            return false;
        }

        for (char c : input.toCharArray()) {
            if (c != '0' && c != '1') {
                return false;
            }
        }

        return true;
    }

    private List<String> getBitPairs(String input) {
        List<String> pairs = new ArrayList<>();

        // Если количество битов нечетное, добавляем ведущий 0
        String processedInput = input;
        if (input.length() % 2 != 0) {
            processedInput = "0" + input;
        }

        // Разбиваем на пары
        for (int i = 0; i < processedInput.length(); i += 2) {
            String pair = processedInput.substring(i, i + 2);
            pairs.add(pair);
        }

        return pairs;
    }

    private double encodeBitPair(String bitPair) {
        switch (bitPair) {
            case "00": return LEVEL_00;
            case "01": return LEVEL_01;
            case "11": return LEVEL_11;
            case "10": return LEVEL_10;
            default: return 0.0;
        }
    }

    private void drawSignal(Graphics g) {
        if (encodedLevels == null || encodedLevels.isEmpty()) {
            drawPlaceholder(g);
            return;
        }

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = graphPanel.getWidth();
        int height = graphPanel.getHeight();
        int margin = 50;

        // Очистка панели
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, width, height);

        // Заголовок
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        g2d.drawString(currentEncodingType + " Encoding: " + inputBits, width/2 - 80, 20);

        // Рисование осей
        g2d.setColor(Color.BLACK);
        g2d.drawLine(margin, height / 2, width - margin, height / 2); // X-axis
        g2d.drawLine(margin, margin, margin, height - margin); // Y-axis

        // Подписи осей
        g2d.setFont(new Font("Arial", Font.PLAIN, 12));
        g2d.drawString("Time", width - 30, height / 2 + 15);
        g2d.drawString("Voltage (V)", 5, 20);

        // Масштабирование и рисование сетки
        drawGridAndLabels(g2d, width, height, margin);

        // Рисование сигнала
        drawSignalWaveform(g2d, width, height, margin);
    }

    private void drawGridAndLabels(Graphics2D g2d, int width, int height, int margin) {
        int signalWidth = width - 2 * margin;
        int signalHeight = height - 2 * margin;

        g2d.setColor(Color.LIGHT_GRAY);

        if ("NRZ".equals(currentEncodingType)) {
            // Сетка для NRZ
            double[] voltageLevels = {-1.0, 0.0, 1.0};
            String[] voltageLabels = {"-1.0V", "0V", "+1.0V"};

            for (int i = 0; i < voltageLevels.length; i++) {
                int y = (int) (height / 2 - voltageLevels[i] * (signalHeight / 2.0));
                g2d.drawLine(margin, y, width - margin, y);
                g2d.setColor(Color.BLACK);
                g2d.drawString(voltageLabels[i], 5, y + 5);
                g2d.setColor(Color.LIGHT_GRAY);
            }
        } else {
            // Сетка для 2B1Q
            double[] voltageLevels = {-2.5, -0.833, 0.0, 0.833, 2.5};
            String[] voltageLabels = {"-2.5V", "-0.833V", "0V", "+0.833V", "+2.5V"};

            for (int i = 0; i < voltageLevels.length; i++) {
                int y = (int) (height / 2 - voltageLevels[i] * (signalHeight / 5.0));
                g2d.drawLine(margin, y, width - margin, y);
                g2d.setColor(Color.BLACK);
                g2d.drawString(voltageLabels[i], 5, y + 5);
                g2d.setColor(Color.LIGHT_GRAY);
            }
        }

        // Временные метки
        g2d.setColor(Color.BLACK);
        int steps = encodedLevels.size();
        double xStep = (double) (width - 2 * margin) / steps;

        for (int i = 0; i <= steps; i++) {
            int x = margin + (int) (i * xStep);
            g2d.drawLine(x, margin, x, height - margin);
            if ("NRZ".equals(currentEncodingType)) {
                g2d.drawString("B" + i, x - 5, height - margin + 15);
            } else {
                g2d.drawString("T" + (i/2.0), x - 8, height - margin + 15);
            }
        }
    }

    private void drawSignalWaveform(Graphics2D g2d, int width, int height, int margin) {
        int signalWidth = width - 2 * margin;
        int signalHeight = height - 2 * margin;
        double xStep = (double) signalWidth / encodedLevels.size();

        // Рисование сигнала
        g2d.setColor(Color.RED);
        g2d.setStroke(new BasicStroke(2));

        int prevX = margin;
        double yScale = "NRZ".equals(currentEncodingType) ? (signalHeight / 2.0) : (signalHeight / 5.0);
        int prevY = (int) (height / 2 - encodedLevels.get(0) * yScale);

        for (int i = 0; i < encodedLevels.size(); i++) {
            double level = encodedLevels.get(i);
            int x = margin + (int) (i * xStep);
            int y = (int) (height / 2 - level * yScale);

            // Линия к текущей точке
            g2d.drawLine(prevX, prevY, x, y);

            // Горизонтальная линия в течение такта
            int nextX = margin + (int) ((i + 1) * xStep);
            g2d.drawLine(x, y, nextX, y);

            // Маркер точки
            g2d.setColor(Color.BLUE);
            g2d.fillOval(x - 3, y - 3, 6, 6);
            g2d.setColor(Color.RED);

            prevX = nextX;
            prevY = y;
        }
    }

    private void drawPlaceholder(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, graphPanel.getWidth(), graphPanel.getHeight());

        g2d.setColor(Color.GRAY);
        g2d.setFont(new Font("Arial", Font.ITALIC, 16));
        String message = "Enter 4-8 bits and click 'Encode' to see signal";
        int textWidth = g2d.getFontMetrics().stringWidth(message);
        g2d.drawString(message, (graphPanel.getWidth() - textWidth) / 2, graphPanel.getHeight() / 2);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new EncodingApp();
            }
        });
    }
}