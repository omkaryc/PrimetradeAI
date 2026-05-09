package com.primetrade.api.repository;

import com.primetrade.api.entity.Note;
import com.primetrade.api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NoteRepository extends JpaRepository<Note, Long> {
    List<Note> findByUserOrderByCreatedAtDesc(User user);
}
