import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class TaskDialogs {

    private static JButton createButton(String text, Color color) {
        JButton b = new JButton(text);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(8, 15, 8, 15));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // --------------------- ДИАЛОГ ДОБАВЛЕНИЯ -----------------------

    public static Task showAddDialog(JFrame owner) {

        JDialog dialog = new JDialog(owner, "Создать задачу", true);
        dialog.setSize(450, 330);
        dialog.setLocationRelativeTo(owner);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(Color.WHITE);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel tLabel = new JLabel("Заголовок:");
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(tLabel, gbc);

        JTextField titleField = new JTextField();
        gbc.gridx = 1; gbc.gridy = 0;
        panel.add(titleField, gbc);

        JLabel dLabel = new JLabel("Описание:");
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(dLabel, gbc);

        JTextArea descArea = new JTextArea(5, 20);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(descArea);

        gbc.gridx = 1; gbc.gridy = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1; gbc.weighty = 1;
        panel.add(scroll, gbc);

        dialog.add(panel, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setBackground(Color.WHITE);

        JButton cancel = createButton("Отмена", new Color(149, 165, 166));
        cancel.addActionListener(e -> dialog.dispose());

        JButton create = createButton("Создать", new Color(46, 204, 113));
        final Task[] created = { null };

        create.addActionListener(e -> {
            String title = titleField.getText().trim();
            if (title.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Введите заголовок!", "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }

            created[0] = new Task(title, descArea.getText().trim());
            dialog.dispose();
        });

        buttons.add(cancel);
        buttons.add(create);

        dialog.add(buttons, BorderLayout.SOUTH);
        dialog.setVisible(true);

        return created[0];
    }

    // --------------------- ДИАЛОГ РЕДАКТИРОВАНИЯ -----------------------

    public static void showEditDialog(JFrame owner, Task task, Runnable onSave) {

        JDialog dialog = new JDialog(owner, "Редактировать задачу", true);
        dialog.setSize(500, 380);
        dialog.setLocationRelativeTo(owner);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(Color.WHITE);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // ---------- Заголовок ----------
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Заголовок:"), gbc);

        JTextField titleField = new JTextField(task.getTitle());
        gbc.gridx = 1; gbc.gridy = 0;
        panel.add(titleField, gbc);

        // ---------- Описание ----------
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Описание:"), gbc);

        JTextArea descArea = new JTextArea(task.getDescription(), 5, 20);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(descArea);

        gbc.gridx = 1; gbc.gridy = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1; gbc.weighty = 1;
        panel.add(scroll, gbc);

        // ---------- Статус ----------
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weighty = 0;
        panel.add(new JLabel("Статус:"), gbc);

        JComboBox<String> statusBox =
                new JComboBox<>(new String[]{"Новая", "В процессе", "Готово"});
        statusBox.setSelectedItem(task.getStatus());

        gbc.gridx = 1; gbc.gridy = 2;
        panel.add(statusBox, gbc);

        dialog.add(panel, BorderLayout.CENTER);

        // ---------- Кнопки ----------
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setBackground(Color.WHITE);

        JButton cancel = createButton("Отмена", new Color(149, 165, 166));
        cancel.addActionListener(e -> dialog.dispose());

        JButton save = createButton("Сохранить", new Color(46, 204, 113));
        save.addActionListener(e -> {
            task.setTitle(titleField.getText().trim());
            task.setDescription(descArea.getText().trim());
            task.setStatus(statusBox.getSelectedItem().toString());
            onSave.run();
            dialog.dispose();
        });

        buttons.add(cancel);
        buttons.add(save);

        dialog.add(buttons, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }
}
