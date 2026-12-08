package dev.xcwyh.lab.research;

import dev.xcwyh.lab.common.TableColumnEnum;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
class NoteService {
    private final NoteMapper mapper;

    NoteService(NoteMapper mapper) {
        this.mapper = mapper;
    }

    void create(String title) {
        mapper.insert(title.strip());
    }

    List<NoteView> recent() {
        return mapper.recent(TableColumnEnum.DEL_FLAG_0.getCode());
    }
}
