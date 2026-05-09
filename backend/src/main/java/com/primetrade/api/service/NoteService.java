package com.primetrade.api.service;

import com.primetrade.api.dto.NoteDtos.*;
import com.primetrade.api.entity.*;
import com.primetrade.api.exception.ApiException;
import com.primetrade.api.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NoteService {
    private final NoteRepository noteRepository;
    private final UserRepository userRepository;

    private User currentUser(Authentication auth) {
        return userRepository.findByEmail(auth.getName()).orElseThrow(() -> new ApiException("User not found"));
    }

    private NoteResponse map(Note note) {
        return new NoteResponse(note.getId(), note.getTitle(), note.getContent(), note.getCreatedAt(), note.getUpdatedAt(), note.getUser().getEmail());
    }

    public List<NoteResponse> getAll(Authentication auth) {
        User user = currentUser(auth);
        if (user.getRole() == Role.ADMIN) return noteRepository.findAll().stream().map(this::map).toList();
        return noteRepository.findByUserOrderByCreatedAtDesc(user).stream().map(this::map).toList();
    }

    public NoteResponse create(NoteRequest request, Authentication auth) {
        User user = currentUser(auth);
        Note note = Note.builder().title(request.title().trim()).content(request.content().trim()).user(user).build();
        return map(noteRepository.save(note));
    }

    public NoteResponse update(Long id, NoteRequest request, Authentication auth) {
        User user = currentUser(auth);
        Note note = noteRepository.findById(id).orElseThrow(() -> new ApiException("Note not found"));
        if (user.getRole() != Role.ADMIN && !note.getUser().getId().equals(user.getId())) throw new ApiException("Access denied");
        note.setTitle(request.title().trim());
        note.setContent(request.content().trim());
        return map(noteRepository.save(note));
    }

    public void delete(Long id, Authentication auth) {
        User user = currentUser(auth);
        Note note = noteRepository.findById(id).orElseThrow(() -> new ApiException("Note not found"));
        if (user.getRole() != Role.ADMIN && !note.getUser().getId().equals(user.getId())) throw new ApiException("Access denied");
        noteRepository.delete(note);
    }
}
