import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class TaskManagerApp extends JFrame {

    private final ArrayList<Task> tasks = new ArrayList<>();

    private JPanel tasksPanel;
    private JLabel statAll, statNew, statProc, statDone;

    private String currentFilter = "ALL";

    public TaskManagerApp() {
        super("Task Manager Pro");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setMinimumSize(new Dimension(900, 600));

        add(createSidebar(), BorderLayout.WEST);
        add(createMainPanel(), BorderLayout.CENTER);
    }

    // =======================================================
    //                      SIDEBAR
    // =======================================================
    private JPanel createSidebar() {

        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(new Color(44, 62, 80));
        side.setPreferredSize(new Dimension(260, 0));
        side.setBorder(new EmptyBorder(20, 15, 20, 15));

        JLabel title = new JLabel("📋 Задачи");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        side.add(title);
        side.add(Box.createRigidArea(new Dimension(0, 20)));

        // ---------- кнопка добавления ----------
        JButton addBtn = createMenuButton("➕ Создать задачу");
        addBtn.setBackground(new Color(46, 204, 113));
        addBtn.addActionListener(e -> {
            Task t = TaskDialogs.showAddDialog(this);
            if (t != null) {
                tasks.add(t);
                refreshTasksDisplay();
            }
        });

        side.add(addBtn);
        side.add(Box.createRigidArea(new Dimension(0, 25)));

        // ---------- Фильтры ----------
        String[][] filters = {
                {"ALL", "📋 Все задачи"},
                {"NEW", "🆕 Новые"},
                {"PROCESS", "⚙️ В процессе"},
                {"DONE", "✅ Готово"}
        };

        for (String[] f : filters) {

            JButton b = createMenuButton(f[1]);
            b.addActionListener(e -> {
                currentFilter = f[0];
                refreshTasksDisplay();
            });

            side.add(b);
            side.add(Box.createRigidArea(new Dimension(0, 10)));
        }

        side.add(Box.createVerticalGlue());

        return side;
    }

    private JButton createMenuButton(String text) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(240, 40));
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(52, 73, 94));
        btn.setBorder(new EmptyBorder(10, 15, 10, 15));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        return btn;
    }

    // =======================================================
    //                       MAIN PANEL
    // =======================================================
    private JPanel createMainPanel() {

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Color.WHITE);

        // ---------- СОЗДАНИЕ ЗАГОЛОВКА ----------
        JLabel header = new JLabel("Мои задачи");
        header.setFont(new Font("Segoe UI", Font.BOLD, 30));
        header.setBorder(new EmptyBorder(20, 20, 10, 20));

        main.add(header, BorderLayout.NORTH);

        // ---------- ПАНЕЛЬ ДЛЯ КАРТОЧЕК ----------
        tasksPanel = new JPanel();
        tasksPanel.setLayout(new BoxLayout(tasksPanel, BoxLayout.Y_AXIS));
        tasksPanel.setBackground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(tasksPanel);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        main.add(scroll, BorderLayout.CENTER);

        // ---------- СТАТИСТИКА ----------
        main.add(createStatsPanel(), BorderLayout.SOUTH);

        return main;
    }

    // =======================================================
    //                        STATS
    // =======================================================
    private JPanel createStatsPanel() {

        JPanel stats = new JPanel(new GridLayout(1, 4));
        stats.setPreferredSize(new Dimension(0, 60));
        stats.setBackground(new Color(236, 240, 241));

        statAll = createStatLabel("Всего: 0");
        statNew = createStatLabel("Новых: 0");
        statProc = createStatLabel("В процессе: 0");
        statDone = createStatLabel("Готово: 0");

        stats.add(statAll);
        stats.add(statNew);
        stats.add(statProc);
        stats.add(statDone);

        return stats;
    }

    private JLabel createStatLabel(String text) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(new Font("Segoe UI", Font.BOLD, 14));
        return l;
    }

    private void updateStats() {

        int all = tasks.size();
        int n = 0, p = 0, d = 0;

        for (Task t : tasks) {
            switch (t.getStatus()) {
                case "Новая" -> n++;
                case "В процессе" -> p++;
                case "Готово" -> d++;
            }
        }

        statAll.setText("Всего: " + all);
        statNew.setText("Новых: " + n);
        statProc.setText("В процессе: " + p);
        statDone.setText("Готово: " + d);
    }

    // =======================================================
    //                   ОБНОВЛЕНИЕ СПИСКА
    // =======================================================
    private void refreshTasksDisplay() {

        tasksPanel.removeAll();

        for (Task t : tasks) {

            boolean show = switch (currentFilter) {
                case "NEW" -> t.getStatus().equals("Новая");
                case "PROCESS" -> t.getStatus().equals("В процессе");
                case "DONE" -> t.getStatus().equals("Готово");
                default -> true;
            };

            if (show) {
                tasksPanel.add(createTaskCard(t));
                tasksPanel.add(Box.createRigidArea(new Dimension(0, 10)));
            }
        }

        updateStats();
        tasksPanel.revalidate();
        tasksPanel.repaint();
    }

    // =======================================================
    //                  КАРТОЧКА ЗАДАЧИ
    // =======================================================
    private JPanel createTaskCard(Task task) {

        JPanel card = new JPanel(new BorderLayout(15, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(new LineBorder(new Color(220, 220, 220), 1, true));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

        // ----------------- ЛЕВАЯ ЧАСТЬ -----------------
        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);

        JCheckBox check = new JCheckBox();
        check.setSelected(task.getStatus().equals("Готово"));
        check.addActionListener(e -> {
            task.setStatus(check.isSelected() ? "Готово" : "В процессе");
            refreshTasksDisplay();
        });

        JLabel title = new JLabel(task.getTitle());
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));

        JPanel head = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        head.setOpaque(false);
        head.add(check);
        head.add(title);

        JTextArea desc = new JTextArea(task.getDescription());
        desc.setEditable(false);
        desc.setOpaque(false);
        desc.setLineWrap(true);
        desc.setWrapStyleWord(true);
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        left.add(head, BorderLayout.NORTH);
        left.add(desc, BorderLayout.CENTER);

        // ----------------- ПРАВАЯ ЧАСТЬ -----------------
        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setPreferredSize(new Dimension(240, 0));
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));

        JLabel status = new JLabel(task.getStatus());
        status.setOpaque(true);
        status.setBackground(getStatusColor(task.getStatus()));
        status.setForeground(Color.WHITE);
        status.setBorder(new EmptyBorder(5, 10, 5, 10));
        status.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel date = new JLabel("Создано: " +
                task.getCreatedAt().format(DateTimeFormatter.ofPattern("dd.MM.yy HH:mm")));
        date.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        date.setForeground(new Color(120, 120, 120));
        date.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton edit = createActionButton("✏️ Редактировать", new Color(52, 152, 219));
        edit.addActionListener(e ->
                TaskDialogs.showEditDialog(this, task, this::refreshTasksDisplay)
        );

        JButton del = createActionButton("🗑️ Удалить", new Color(231, 76, 60));
        del.addActionListener(e -> {
            tasks.remove(task);
            refreshTasksDisplay();
        });

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        btns.setOpaque(false);
        btns.add(edit);
        btns.add(del);
        btns.setAlignmentX(Component.LEFT_ALIGNMENT);

        right.add(status);
        right.add(Box.createRigidArea(new Dimension(0, 10)));
        right.add(date);
        right.add(Box.createRigidArea(new Dimension(0, 10)));
        right.add(btns);
        right.add(Box.createVerticalGlue());

        // ----------------- СБОРКА -----------------
        card.add(left, BorderLayout.CENTER);
        card.add(right, BorderLayout.EAST);

        return card;
    }

    private JButton createActionButton(String text, Color color) {
        JButton b = new JButton(text);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(5, 10, 5, 10));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private Color getStatusColor(String status) {
        return switch (status) {
            case "Новая" -> new Color(41, 128, 185);
            case "В процессе" -> new Color(243, 156, 18);
            default -> new Color(39, 174, 96);
        };
    }
}
