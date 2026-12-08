package dev.xcwyh.lab.research;

import java.util.List;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
interface NoteMapper {
    @Insert("INSERT INTO experiment_note (title) VALUES (#{title})")
    void insert(String title);

    @Select("""
        SELECT id, title, create_time
        FROM experiment_note
        WHERE del_flag = #{activeFlag}
        ORDER BY id DESC
        LIMIT 50
        """)
    List<NoteView> recent(int activeFlag);
}
