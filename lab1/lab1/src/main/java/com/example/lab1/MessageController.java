package com.example.lab1; // Убедитесь, что пакет совпадает с вашим

import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

@RestController
public class MessageController {

    private List<String> userMessages = new ArrayList<>();

    @GetMapping("/")
    public String helloWorld() {
        return "Hello, World!";
    }

    @GetMapping("/messages")
    public List<String> getAllMessages() {
        return userMessages;
    }

    @PostMapping("/messages")
    public String publishMessage(@RequestBody String message) {
        // --- ДОПОЛНИТЕЛЬНОЕ ЗАДАНИЕ 2 ---
        // Проверяем, пустая ли строка (или состоит только из пробелов)
        if (message == null || message.trim().isEmpty()) {
            return "Ошибка: Сообщение не может быть пустым!";
        }
        // --------------------------------

        userMessages.add(message);
        return "Message published successfully!";
    }

    @PutMapping("/messages/{index}")
    public String updateMessage(@PathVariable int index, @RequestBody String message) {
        if (index >= 0 && index < userMessages.size()) {
            userMessages.set(index, message);
            return "Message updated successfully!";
        }
        return "Message not found at index " + index;
    }

    @DeleteMapping("/messages/{index}")
    public String deleteMessage(@PathVariable int index) {
        if (index >= 0 && index < userMessages.size()) {
            userMessages.remove(index);
            return "Message deleted successfully!";
        }
        return "Message not found at index " + index;
    }

    // --- ДОПОЛНИТЕЛЬНОЕ ЗАДАНИЕ 6 ---
    @GetMapping("/messages/count")
    public String countMessages() {
        return "Общее количество сообщений: " + userMessages.size();
    }
    // --------------------------------
}