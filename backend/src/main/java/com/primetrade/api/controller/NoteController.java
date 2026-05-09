package com.primetrade.api.controller;

import com.primetrade.api.dto.NoteDtos.*;
import com.primetrade.api.service.NoteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/notes")
@RequiredArgsConstructor
public class NoteController {
    private final NoteService noteService;

    @GetMapping
    public ResponseEntity<List<NoteResponse>> all(Authentication auth) {
        return ResponseEntity.ok(noteService.getAll(auth));
    }

    @PostMapping
    public ResponseEntity<NoteResponse> create(@Valid @RequestBody NoteRequest request, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED).body(noteService.create(request, auth));
    }

    @PutMapping("/{id}")
    public ResponseEntity<NoteResponse> update(@PathVariable Long id, @Valid @RequestBody NoteRequest request, Authentication auth) {
        return ResponseEntity.ok(noteService.update(id, request, auth));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication auth) {
        noteService.delete(id, auth);
        return ResponseEntity.noContent().build();
    }
}
