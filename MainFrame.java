import java.awt.*;
import java.io.IOException;
import java.util.List;
import javax.swing.*;

public class MainFrame extends JFrame {
    private final VerseManager manager = new VerseManager("verses.txt");

    private final JTextField surahField = new JTextField(20);
    private final JTextField numberField = new JTextField(20);
    private final JTextArea textArea = new JTextArea(3, 20);
    private final JTextArea reflectionArea = new JTextArea(3, 20);
    private final JTextField searchField = new JTextField(20);
    private final JTextArea displayArea = new JTextArea(15, 50);

    public MainFrame() {
        super("Quran Verse Note Keeper");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Verse"));
        addRow(form, 0, "Surah name:", surahField);
        addRow(form, 1, "Verse number:", numberField);
        addRow(form, 2, "Text / translation:", scroll(textArea));
        addRow(form, 3, "Reflection:", scroll(reflectionArea));

        JPanel searchPanel = new JPanel();
        searchPanel.add(new JLabel("Search (Surah or keyword):"));
        searchPanel.add(searchField);
        JButton searchButton = button("Search", this::search);
        searchPanel.add(searchButton);
        searchPanel.add(button("Show All", this::showAll));
        searchField.addActionListener(e -> search());

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(searchPanel, BorderLayout.SOUTH);

        displayArea.setEditable(false);
        displayArea.setLineWrap(true);
        displayArea.setWrapStyleWord(true);

        JPanel buttons = new JPanel();
        buttons.add(button("Add Verse", this::addVerse));
        buttons.add(button("Save Reflection", this::saveReflection));
        buttons.add(button("Delete", this::deleteVerse));
        buttons.add(button("Logout", this::logout));
        buttons.add(button("Exit", () -> System.exit(0)));

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(displayArea), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        loadVerses();
        pack();
        setLocationRelativeTo(null);
    }

    private static JScrollPane scroll(JTextArea area) {
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        return new JScrollPane(area);
    }

    private static void addRow(JPanel panel, int row, String label, Component field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.insets = new Insets(3, 5, 3, 5);
        c.anchor = GridBagConstraints.LINE_START;
        panel.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, c);
    }

    private static JButton button(String title, Runnable action) {
        JButton b = new JButton(title);
        b.addActionListener(e -> action.run());
        return b;
    }

    private void loadVerses() {
        try {
            manager.readFromFile();
            showAll();
        } catch (IOException e) {
            showError("Could not load verses: " + e.getMessage());
            System.exit(1);
        }
    }

    private void addVerse() {
        String surah = surahField.getText().trim();
        String text = textArea.getText().trim();
        int number;
        try {
            number = Integer.parseInt(numberField.getText().trim());
        } catch (NumberFormatException e) {
            showError("Verse number must be a whole number.");
            return;
        }
        if (surah.isEmpty() || text.isEmpty() || number <= 0) {
            showError("Enter the Surah name, a positive verse number and the verse text.");
            return;
        }
        try {
            manager.addVerse(surah, number, text, reflectionArea.getText().trim());
            surahField.setText("");
            numberField.setText("");
            textArea.setText("");
            reflectionArea.setText("");
            showAll();
        } catch (IOException e) {
            showError("Could not save: " + e.getMessage());
        }
    }

    private void saveReflection() {
        Integer id = askForId("Enter the ID of the verse for this reflection:");
        if (id == null) return;
        String reflection = reflectionArea.getText().trim();
        if (reflection.isEmpty()) {
            showError("Write the reflection in the Reflection box first.");
            return;
        }
        try {
            manager.updateReflection(id, reflection);
            reflectionArea.setText("");
            showAll();
        } catch (IOException e) {
            showError("Could not save: " + e.getMessage());
        }
    }

    private void deleteVerse() {
        Integer id = askForId("Enter the ID of the verse to delete:");
        if (id == null) return;
        int answer = JOptionPane.showConfirmDialog(this, "Delete verse " + id + "?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;
        try {
            manager.deleteFromFile(id);
            showAll();
        } catch (IOException e) {
            showError("Could not delete: " + e.getMessage());
        }
    }

    private Integer askForId(String message) {
        String input = JOptionPane.showInputDialog(this, message);
        if (input == null) return null;
        try {
            int id = Integer.parseInt(input.trim());
            if (manager.findById(id) != null) return id;
        } catch (NumberFormatException e) {
        }
        showError("No verse has that ID.");
        return null;
    }

    private void search() {
        show(manager.search(searchField.getText().trim()), "No matching verses.");
    }

    private void showAll() {
        show(manager.getVerses(), "No saved verses yet.");
    }

    private void show(List<QuranVerse> list, String emptyMessage) {
        StringBuilder sb = new StringBuilder();
        for (Note note : list) {
            sb.append(note.displayDetails()).append('\n');
        }
        displayArea.setText(list.isEmpty() ? emptyMessage : sb.toString());
        displayArea.setCaretPosition(0);
    }

    private void logout() {
        dispose();
        new LoginFrame().setVisible(true);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
