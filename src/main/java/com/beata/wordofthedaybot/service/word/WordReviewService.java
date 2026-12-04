package com.beata.wordofthedaybot.service.word;

import com.beata.wordofthedaybot.dto.WordContent;
import com.beata.wordofthedaybot.entity.word.Collocation;
import com.beata.wordofthedaybot.entity.word.Phrase;
import com.beata.wordofthedaybot.entity.word.Word;
import com.beata.wordofthedaybot.repository.word.CollocationRepository;
import com.beata.wordofthedaybot.repository.word.PhraseRepository;
import com.beata.wordofthedaybot.repository.word.WordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WordReviewService {

    private final WordRepository wordRepository;
    private final CollocationRepository collocationRepository;
    private final PhraseRepository phraseRepository;

    public List<WordContent> getRandomWordsForReview(Integer lastSequenceNumber) {
        List<Word> words = wordRepository.findRandomWordsForReview(lastSequenceNumber);

        return words.stream().map(word -> {
            Collocation collocation = collocationRepository
                    .findRandomByWordId(word.getId())
                    .orElseThrow();

            Phrase phrase = phraseRepository
                    .findRandomByWordId(word.getId())
                    .orElseThrow();

            return new WordContent(
                    word,
                    List.of(collocation),
                    List.of(phrase)
            );
        }).toList();
    }

    public String compileReviewMessage(List<WordContent> words) {
        StringBuilder message = new StringBuilder("\uD83D\uDD01 Повторяем слова\n\n");

        for (int i = 0; i < words.size(); i++) {
            WordContent wordContent = words.get(i);

            Word word = wordContent.word();
            Collocation collocation = wordContent.collocations().getFirst();
            Phrase phrase = wordContent.phrases().getFirst();

            message.append(i + 1)
                    .append(". ")
                    .append(word.getWord())
                    .append(" — ")
                    .append(word.getTranslation())
                    .append("\n");

            message.append("• ")
                    .append(collocation.getText())
                    .append(" — ")
                    .append(collocation.getTranslation())
                    .append("\n");

            message.append("• ")
                    .append(phrase.getText())
                    .append(" — ")
                    .append(phrase.getTranslation())
                    .append("\n\n");
        }

        String result = message.toString().stripTrailing();

        if (result.length() > 4096) {
            throw new IllegalStateException(
                    "Review message exceeds Telegram's 4096-character limit"
            );
        }
        return result;
    }
}
