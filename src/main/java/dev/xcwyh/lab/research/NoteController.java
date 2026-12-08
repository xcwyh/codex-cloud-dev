package dev.xcwyh.lab.research;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notes")
class NoteController {
    record CreateNote(@NotBlank @Size(max = 120) String title) {}

    private final NoteService service;

    NoteController(NoteService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    void create(@Valid @RequestBody CreateNote request) {
        service.create(request.title());
    }

    @GetMapping
    List<NoteView> recent() {
        return service.recent();
    }
}
