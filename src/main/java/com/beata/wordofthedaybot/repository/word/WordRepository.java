package com.beata.wordofthedaybot.repository.word;

import com.beata.wordofthedaybot.entity.word.Word;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WordRepository extends JpaRepository<Word, Long> {

    Optional<Word> findBySequenceNumber(Integer sequenceNumber);

    @Query(value = """
        SELECT w.*
        FROM words w
        WHERE w.sequence_number < :lastSequenceNumber
          AND EXISTS (
              SELECT 1
              FROM collocations c
              WHERE c.word_id = w.id
          )
          AND EXISTS (
              SELECT 1
              FROM phrases p
              WHERE p.word_id = w.id
          )
        ORDER BY RANDOM()
        LIMIT 3
        """, nativeQuery = true)
    List<Word> findRandomWordsForReview(
            @Param("lastSequenceNumber") Integer lastSequenceNumber
    );
}
