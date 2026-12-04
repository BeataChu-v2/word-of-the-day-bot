package com.beata.wordofthedaybot.repository.word;

import com.beata.wordofthedaybot.entity.word.Collocation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CollocationRepository
extends JpaRepository<Collocation, Long> {
    List<Collocation> findAllByWord_IdOrderBySortOrderAsc(Long wordId);

    @Query(value = """
        SELECT *
        FROM collocations
        WHERE word_id = :wordId
        ORDER BY RANDOM()
        LIMIT 1
        """, nativeQuery = true)
    Optional<Collocation> findRandomByWordId(
            @Param("wordId") Long wordId
    );
}
