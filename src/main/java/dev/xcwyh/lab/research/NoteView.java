package dev.xcwyh.lab.research;

import java.time.LocalDateTime;

public record NoteView(long id, String title, LocalDateTime createTime) {}
