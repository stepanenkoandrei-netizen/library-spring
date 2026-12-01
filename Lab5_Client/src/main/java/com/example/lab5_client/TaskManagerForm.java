import javax.swing.*;
import java.awt.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class TaskManagerForm extends JFrame {
    private JList<String> taskList;
    private DefaultListModel<String> taskListModel;
    private String authHeader;

    public TaskManagerForm(String authHeader) {
        this.authHeader = authHeader;
        setTitle("Task Manager (Client)");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        taskListModel = new DefaultListModel<>();
        taskList = new JList<>(taskListModel);
        add(new JScrollPane(taskList), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton refreshButton = new JButton("Обновить задачи");
        JButton deleteButton = new JButton("Удалить выбранную (Moderator)");
        buttonPanel.add(refreshButton);
        buttonPanel.add(deleteButton);
        add(buttonPanel, BorderLayout.SOUTH);

        refreshButton.addActionListener(e -> loadTasks());
        deleteButton.addActionListener(e -> deleteSelectedTask());

        loadTasks(); // Загрузка при старте
    }

    private void loadTasks() {
        try {
            // Запрос к серверу (Localhost)
            URL url = new URL("http://localhost:8080/api");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Authorization", "Basic " + authHeader);

            if (conn.getResponseCode() == 200) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder json = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) json.append(line);
                in.close();

                parseJson(json.toString());
            } else {
                JOptionPane.showMessageDialog(this, "Ошибка загрузки: код " + conn.getResponseCode());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Простой парсинг JSON-массива [{"id":1,"title":"...","description":"..."}]
    private void parseJson(String json) {
        taskListModel.clear();
        // Разбиваем по объектам (костыль, но для простых данных работает)
        String[] items = json.split("\\},\\{");
        for (String item : items) {
            item = item.replace("[", "").replace("]", "").replace("{", "").replace("}", "");
            // Извлекаем id и title/description
            String id = extractValue(item, "id");
            String title = extractValue(item, "title");
            String desc = extractValue(item, "description");

            if (title != null) {
                taskListModel.addElement(id + " | " + title + " — " + desc);
            }
        }
    }

    private String extractValue(String json, String key) {
        // Ищем вхождение "key":"value"
        int startIndex = json.indexOf("\"" + key + "\":");
        if (startIndex == -1) return null;

        startIndex = json.indexOf(":", startIndex) + 1;
        // Если значение в кавычках
        if (json.charAt(startIndex) == '"') {
            int endIndex = json.indexOf("\"", startIndex + 1);
            if (endIndex != -1) return json.substring(startIndex + 1, endIndex);
        } else {
            // Числовое значение
            int endIndex = json.indexOf(",", startIndex);
            if (endIndex == -1) endIndex = json.length();
            return json.substring(startIndex, endIndex).trim();
        }
        return null;
    }

    private void deleteSelectedTask() {
        String selected = taskList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Выберите задачу для удаления");
            return;
        }
        // Извлекаем ID из строки формата "1 | Название"
        String idStr = selected.split("\\|")[0].trim();

        try {
            URL url = new URL("http://localhost:8080/api/" + idStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("DELETE");
            conn.setRequestProperty("Authorization", "Basic " + authHeader);

            if (conn.getResponseCode() == 200) {
                JOptionPane.showMessageDialog(this, "Удалено!");
                loadTasks(); // Обновляем список
            } else {
                JOptionPane.showMessageDialog(this, "Ошибка: нет прав или задача не найдена (код " + conn.getResponseCode() + ")");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}