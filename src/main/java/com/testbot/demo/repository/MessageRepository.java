package com.testbot.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.testbot.demo.model.Message;
import com.testbot.demo.model.User;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query("SELECT m FROM Message m WHERE m.user.id = :#{#user.id} ORDER BY m.createdAt DESC LIMIT 50")
    List<Message> findTop50ByUserChatIdOrderByCreatedAtDesc(@Param("user") User user);

}
