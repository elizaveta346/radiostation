import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.HashMap;

public class RadioGUI extends JFrame {
    private JPanel programsPanel;
    private JTextArea logArea;
    private JButton startButton;
    private JButton stopButton;
    private JButton nextDayButton;
    private JLabel dayLabel;
    private JLabel statusLabel;
    private JLabel currentTrackLabel;

    private HashMap<String, JLabel> tracksLabels;
    private HashMap<String, JLabel> nowLabels;

    private RadioStation station;

    private final Color COLOR_BG = new Color(242, 240, 236);
    private final Color COLOR_CARD = new Color(255, 255, 255);
    private final Color COLOR_LOG_BG = new Color(250, 249, 246);
    private final Color COLOR_PRIMARY = new Color(65, 75, 95);
    private final Color COLOR_ACCENT = new Color(200, 80, 70);
    private final Color COLOR_GREEN = new Color(70, 140, 110);
    private final Color COLOR_ORANGE = new Color(210, 150, 70);
    private final Color COLOR_BLUE_SOFT = new Color(80, 130, 180);
    private final Color COLOR_BORDER = new Color(215, 212, 207);
    private final Color COLOR_TEXT_DARK = new Color(55, 55, 60);
    private final Color COLOR_TEXT_GRAY = new Color(140, 135, 130);
    private final Color COLOR_TEXT_LIGHT = new Color(210, 215, 225);

    public RadioGUI(RadioStation station) {
        super("Симуляция радиостанции");
        this.station = station;

        setSize(1300, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_BG);

        tracksLabels = new HashMap<>();
        nowLabels = new HashMap<>();

        //верхняя панель
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(COLOR_PRIMARY);
        topPanel.setBorder(BorderFactory.createEmptyBorder(14, 25, 14, 25));

        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 35, 0));
        infoPanel.setOpaque(false);

        statusLabel = new JLabel("Остановлена");
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        statusLabel.setForeground(Color.WHITE);

        dayLabel = new JLabel("День 0 / 0");
        dayLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        dayLabel.setForeground(COLOR_ORANGE);

        currentTrackLabel = new JLabel("Сейчас ничего не играет");
        currentTrackLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
        currentTrackLabel.setForeground(COLOR_TEXT_LIGHT);

        infoPanel.add(statusLabel);
        infoPanel.add(dayLabel);
        infoPanel.add(currentTrackLabel);
        topPanel.add(infoPanel, BorderLayout.WEST);
        add(topPanel, BorderLayout.NORTH);

        //панель с карточками программ
        programsPanel = new JPanel(new GridLayout(0, 2, 14, 14));
        programsPanel.setBackground(COLOR_BG);
        programsPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JScrollPane leftScroll = new JScrollPane(programsPanel);
        leftScroll.setBorder(null);
        leftScroll.getViewport().setBackground(COLOR_BG);
        leftScroll.setPreferredSize(new Dimension(600, 0));

        //лог событий
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        logArea.setBackground(COLOR_LOG_BG);
        logArea.setForeground(COLOR_TEXT_DARK);

        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_BORDER),
                "Лента событий"
        ));


        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        centerPanel.setBackground(COLOR_BG);
        centerPanel.add(leftScroll);
        centerPanel.add(logScroll);
        add(centerPanel, BorderLayout.CENTER);

        //нижняя панель с кнопками
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 14));
        bottomPanel.setBackground(COLOR_BG);
        bottomPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, COLOR_BORDER));

        startButton = createStyledButton("Запустить эфир", COLOR_PRIMARY);
        stopButton = createStyledButton("Остановить / статистика", COLOR_ACCENT);
        nextDayButton = createStyledButton("Следующий день", COLOR_GREEN);

        //действия кнопок
        startButton.addActionListener(e -> station.startSimulation());
        stopButton.addActionListener(e -> {
            station.stopSimulation();
            showStatistics(station.getStatistics());
        });
        nextDayButton.addActionListener(e -> station.fastForwardDay());

        bottomPanel.add(startButton);
        bottomPanel.add(stopButton);
        bottomPanel.add(nextDayButton);
        add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    //окно настроек
    public static int[] showSettingsDialog(JFrame parent) {
        JTextField kField = new JTextField("", 5);
        JTextField nField = new JTextField("", 5);
        kField.setFont(new Font("Monospaced", Font.PLAIN, 13));
        nField.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JLabel kLabel = new JLabel("Программ в день (7–12):");
        JLabel nLabel = new JLabel("Дней симуляции (1–7):");
        kLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        nLabel.setFont(new Font("SansSerif", Font.BOLD, 12));

        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.add(kLabel);
        panel.add(kField);
        panel.add(nLabel);
        panel.add(nField);

        int ok = JOptionPane.showConfirmDialog(
                parent, panel, "Параметры симуляции",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (ok != JOptionPane.OK_OPTION) return null;

        try {
            int K = Integer.parseInt(kField.getText());
            int N = Integer.parseInt(nField.getText());
            if (K < 7) K = 7;
            if (K > 12) K = 12;
            if (N < 1) N = 1;
            if (N > 7) N = 7;
            return new int[]{K, N};
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(parent, "Введите корректные числа!");
            return null;
        }
    }

    //создание кнопок с единым стилем
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createEmptyBorder(10, 28, 10, 28));
        return button;
    }

    //создание карточки программы
    public void addProgramCard(String name, String genre, String type, int hours) {
        SwingUtilities.invokeLater(() -> {
            JPanel card = new JPanel(new GridLayout(4, 1, 4, 4));
            card.setBackground(COLOR_CARD);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(COLOR_BORDER, 1),
                    BorderFactory.createEmptyBorder(14, 16, 14, 16)
            ));

            JLabel nameLabel = new JLabel(name);
            nameLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
            nameLabel.setForeground(COLOR_PRIMARY);

            JLabel genreLabel = new JLabel(genre + "  ·  " + type + "  ·  " + hours + " ч");
            genreLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
            genreLabel.setForeground(COLOR_TEXT_GRAY);

            JLabel tracksLabel = new JLabel("треков: 0");
            tracksLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
            tracksLabel.setForeground(COLOR_BLUE_SOFT);

            JLabel nowLabel = new JLabel(" ");
            nowLabel.setFont(new Font("SansSerif", Font.ITALIC, 11));
            nowLabel.setForeground(COLOR_ACCENT);

            tracksLabels.put(name, tracksLabel);
            nowLabels.put(name, nowLabel);

            card.add(nameLabel);
            card.add(genreLabel);
            card.add(tracksLabel);
            card.add(nowLabel);

            programsPanel.add(card);
            programsPanel.revalidate();
            programsPanel.repaint();
        });
    }

    //удаление всех карточек
    public void clearProgramCards() {
        SwingUtilities.invokeLater(() -> {
            programsPanel.removeAll();
            tracksLabels.clear();
            nowLabels.clear();
            programsPanel.revalidate();
            programsPanel.repaint();
        });
    }

    //обновление количества треков в карточке
    public void updateProgramTracks(String programName, int trackCount) {
        SwingUtilities.invokeLater(() -> {
            JLabel label = tracksLabels.get(programName);
            if (label != null) {
                label.setText("треков: " + trackCount);
            }
        });
    }

    //удаление названия трека из карточки
    public void clearPlayingTrack(String programName) {
        SwingUtilities.invokeLater(() -> {
            JLabel label = nowLabels.get(programName);
            if (label != null) {
                label.setText(" ");
            }
        });
    }

    //добавление названия трека в карточку и верхнюю панель
    public void setPlayingTrack(String programName, String trackTitle) {
        SwingUtilities.invokeLater(() -> {
            currentTrackLabel.setText("Сейчас: " + trackTitle);
            JLabel label = nowLabels.get(programName);
            if (label != null) {
                label.setText(trackTitle);
            }
        });
    }

    //добавление строки в ленту событий
    public void appendLog(String text) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(text + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    //обновление информации в верхней панели
    public void setDay(int currentDay, int totalDays) {
        SwingUtilities.invokeLater(() -> dayLabel.setText("День " + currentDay + " / " + totalDays));
    }

    public void setStatusRunning() {
        SwingUtilities.invokeLater(() -> statusLabel.setText("В ЭФИРЕ"));
    }

    public void setStatusStopped() {
        SwingUtilities.invokeLater(() -> statusLabel.setText("ОСТАНОВЛЕНА"));
    }

    //показ окна статистики
    public void showStatistics(String stats) {
        SwingUtilities.invokeLater(() -> {
            JDialog dialog = new JDialog(this, "Статистика", false);
            dialog.setSize(850, 700);
            dialog.setLocationRelativeTo(this);

            JTextArea ta = new JTextArea(stats);
            ta.setEditable(false);
            ta.setFont(new Font("Monospaced", Font.PLAIN, 13));
            ta.setBackground(COLOR_LOG_BG);
            ta.setForeground(COLOR_TEXT_DARK);

            JScrollPane sp = new JScrollPane(ta);
            dialog.add(sp);

            JButton closeButton = new JButton("Закрыть");
            closeButton.setFont(new Font("SansSerif", Font.PLAIN, 13));
            closeButton.addActionListener(e -> dialog.dispose());
            JPanel buttonPanel = new JPanel();
            buttonPanel.setBackground(COLOR_BG);
            buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            buttonPanel.add(closeButton);
            dialog.add(buttonPanel, BorderLayout.SOUTH);

            dialog.setVisible(true);
        });
    }
}