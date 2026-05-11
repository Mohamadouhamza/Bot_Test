package com.testbot.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.testbot.demo.model.Message;
import com.testbot.demo.model.User;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findTop50ByUserChatIdOrderByCreatedAtDesc(User user);

}
