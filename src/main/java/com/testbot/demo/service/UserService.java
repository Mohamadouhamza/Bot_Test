package com.testbot.demo.service;

import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.Update;

import com.testbot.demo.model.User;
import com.testbot.demo.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService{

    private final UserRepository userRepository;

    public User getOrCreateUser(Update update) {
        Long chatId = update.getMessage().getChatId();
        String username = update.getMessage().getFrom().getUserName();
        String firstName = update.getMessage().getFrom().getFirstName();
        String lastName = update.getMessage().getFrom().getLastName();

        return userRepository.findByChatId(chatId)
            .orElseGet(() -> {
                User newUser = new User();
                newUser.setChatId(chatId);
                newUser.setUsername(username);
                newUser.setFirstName(firstName);
                newUser.setLastName(lastName);
                return userRepository.save(newUser);
            });
    }

    public void updateLastSeen(User user) {
        userRepository.save(user);
    }

}