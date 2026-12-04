package com.beata.wordofthedaybot.repository.word;

import com.beata.wordofthedaybot.entity.word.Phrase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PhraseRepository
        extends JpaRepository<Phrase, Long> {
    List<Phrase> findAllByWord_IdOrderBySortOrderAsc(Long wordId);

    @Query(value = """
        SELECT *
        FROM phrases
        WHERE word_id = :wordId
        ORDER BY RANDOM()
        LIMIT 1
        """, nativeQuery = true)
    Optional<Phrase> findRandomByWordId(
            @Param("wordId") Long wordId
    );
}
