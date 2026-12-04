package com.beata.wordofthedaybot.bot;

import com.beata.wordofthedaybot.dto.WordContent;
import com.beata.wordofthedaybot.entity.user.User;
import com.beata.wordofthedaybot.entity.user.UserProgress;
import com.beata.wordofthedaybot.entity.word.Word;
import com.beata.wordofthedaybot.exception.UserNotRegisteredException;
import com.beata.wordofthedaybot.service.DeliveryService;
import com.beata.wordofthedaybot.service.user.UserService;
import com.beata.wordofthedaybot.service.word.WordReviewService;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.PhotoSize;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.message.Message;

import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Component
public class WordOfTheDayBot implements LongPollingSingleThreadUpdateConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(WordOfTheDayBot.class);

    private final DeliveryService deliveryService;
    private final UserService userService;
    private final WordReviewService wordReviewService;
    @Value("${telegram.bot.admin-id}")
    private Long adminId;

    public WordOfTheDayBot(
            UserService userService,
            DeliveryService deliveryService,
            WordReviewService wordReviewService) {

        this.userService = userService;
        this.deliveryService = deliveryService;
        this.wordReviewService = wordReviewService;
    }

    @PostConstruct
    public void registerCommands() {
        deliveryService.setBotCommands();
    }

    @Override
    public void consume(Update update) {
        if (update.hasCallbackQuery()) {
            try {
                handleCallbackQuery(update.getCallbackQuery());
            } catch (Exception e) {
                log.error("Unexpected error while processing callback query", e);
            }
            return;
        }

        if (!update.hasMessage()) {
            return;
        }

        Message message = update.getMessage();

        if (message.getPhoto() != null && !message.getPhoto().isEmpty()) {
            handlePhotoMessage(message);
        }

        if (!message.hasText()) {
            return;
        }

        try {
            switch (message.getText()) {
                case "/start" -> handleStartCommand(message);
                case "/next" -> handleNextCommand(message);
                case "/progress" -> handleProgressCommand(message);
                case "/review" -> handleReviewCommand(message);
                case "/stop" -> handleStopCommand(message);

                default -> log.info("Unknown command: {}", message.getText());
            }
        } catch (Exception e) {
            log.error("Unexpected error while processing Telegram update", e);

            deliveryService.sendNotification(
                    update.getMessage().getChatId(),
                    "Что-то пошло не так. Попробуйте еще раз"
            );
        }
    }

    private void handlePhotoMessage(Message message) {
        Long tgUserId = message.getFrom().getId();
        Long chatId = message.getChatId();

        if (!tgUserId.equals(adminId)) {
            deliveryService.sendNotification(
                    chatId,
                    "Эта команда доступна только для админа."
            );
            return;
        }
        List<PhotoSize> photos = message.getPhoto();

        String fileId = photos.stream()
                .max(Comparator.comparing(PhotoSize::getFileSize))
                .map(PhotoSize::getFileId)
                .orElseThrow();

        deliveryService.sendNotification(chatId,
                "Telegram file_id:\n" + fileId);
    }

    private void handleStartCommand(Message message) {
        Long tgUserId = message.getFrom().getId();
        Long chatId = message.getChatId();

        Optional<User> user = userService.findUserByTgUserId(tgUserId);

        if (user.isPresent() && user.get().isActive()) {
            deliveryService.sendNotification(
                    chatId,
                    "Вы уже с нами!\n\n" +
                            "Ежедневная рассылка английских слов включена.\n" +
                            "Следующее слово придёт по расписанию.\n\n" +
                            "Используйте /next, чтобы получить слово прямо сейчас."
            );
            return;
        }
        deliveryService.sendWelcomeMessage(message.getChatId());
    }

    private void handleNextCommand(Message message) {
        Long tgUserId = message.getFrom().getId();
        deliveryService.sendNextDelivery(tgUserId);
    }

    private void handleStopCommand(Message message) {
        Long tgUserId = message.getFrom().getId();
        Long chatId = message.getChatId();

        boolean deactivated = userService.deactivateUser(tgUserId);
        if (deactivated) {
            deliveryService.sendNotification(
                    chatId,
                    "Ежедневная рассылка слов отключена. Ее можно возобновить с помощью команды /start"
            );
        } else {
            deliveryService.sendNotification(
                    chatId,
                    "Вы не зарегистрированы. Для регистрации отправьте команду /start"
            );
        }
    }


    private void handleProgressCommand(Message message) {
        Long tgUserId = message.getFrom().getId();
        Long chatId = message.getChatId();

        try {
            boolean isActive = userService.isUserActive(tgUserId);
            UserProgress progress = userService.getUserProgress(tgUserId);

            String deliveryStatus = isActive? "рассылка активна" : "рассылка приостановлена";

            String lastDeliveryDate = progress.getLastSentAt() == null
                    ? "вы пока не получали слова"
                    : progress.getLastSentAt()
                    .format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));

            String text = String.format("""
                            📊 Ваш прогресс
                            
                            📌 Статус: %s
                            📚 Изучено слов: %d
                            📅 Дата последней рассылки: %s
                            """,
                    deliveryStatus,
                    progress.getLastSequenceNumber(),
                    lastDeliveryDate
            );

            deliveryService.sendNotification(chatId, text);

        } catch (UserNotRegisteredException e) {
            deliveryService.sendNotification(
                    chatId,
                    "Вы еще не зарегистрированы. Отправьте /start, чтобы начать обучение."
            );
        }
    }

    private void handleCallbackQuery(CallbackQuery callbackQuery) {
        String callbackData = callbackQuery.getData();
        var telegramUser = callbackQuery.getFrom();

        if (!"REGISTER_USER".equals(callbackData) || userService.isUserActive(telegramUser.getId())) {
            deliveryService.answerCallbackQuery(callbackQuery.getId());
            return;
        }

        userService.registerUser(
                telegramUser.getId(),
                telegramUser.getUserName(),
                telegramUser.getFirstName()
        );
        deliveryService.answerCallbackQuery(callbackQuery.getId());

        deliveryService.sendNotification(
                callbackQuery.getMessage().getChatId(),
                "Ежедневная рассылка слов включена!"
        );
    }

    private void handleReviewCommand(Message message) {
        Long tgUserId = message.getFrom().getId();
        Long chatId = message.getChatId();

        try {
            UserProgress progress = userService.getUserProgress(tgUserId);

            if (progress.getLastSequenceNumber() < 3) {
                deliveryService.sendNotification(
                        chatId,
                        "Для повторения необходимо изучить минимум три слова. " +
                                "Получайте новые слова, а затем возвращайтесь к команде /review"
                );
                return;
            }

            List<WordContent> words = wordReviewService
                    .getRandomWordsForReview(progress.getLastSequenceNumber());

            if (words.size() < 3) {
                deliveryService.sendNotification(
                        chatId,
                        "Пока не удалось подобрать слова для повторения. Попробуйте позже."
                );
                return;
            }

            String reviewMessage = wordReviewService.compileReviewMessage(words);
            deliveryService.sendNotification(chatId, reviewMessage);
        } catch (UserNotRegisteredException e) {
            deliveryService.sendNotification(
                    chatId,
                    "Вы еще не зарегистрированы, отправьте /start, чтобы начать обучение."
            );
        }

    }
}
