-- Add a word AIR
INSERT INTO words (sequence_number, word, translation, image_file_id)
VALUES (
           7,
           'air',             -- English word
           'воздух',       -- Russian translation,
            'AgACAgIAAxkBAAIB12sSdYFnVBJbwlJRo_zNIWTVXJwzAAJZKGsbJ9SYSKksJ-GRoFHWAQADAgADeQADPQQ'  --image id in Telegram
       );

-- Add collocations
INSERT INTO collocations (word_id, text, translation, sort_order)
SELECT id, 'in the open air', 'на свежем воздухе, на улице', 1
FROM words WHERE sequence_number = 7;

INSERT INTO collocations (word_id, text, translation, sort_order)
SELECT id, 'cold/warm air', 'холодный/теплый воздух', 2
FROM words WHERE sequence_number = 7;

INSERT INTO collocations (word_id, text, translation, sort_order)
SELECT id, 'air travel', 'авиаперелёт, воздушные перевозки', 3
FROM words WHERE sequence_number = 7;

INSERT INTO collocations (word_id, text, translation, sort_order)
SELECT id, 'to breath the fresh air', 'дышать свежим воздухом', 4
FROM words WHERE sequence_number = 7;

INSERT INTO collocations (word_id, text, translation, sort_order)
SELECT id, 'air-conditioning', 'кондиционер', 5
FROM words WHERE sequence_number = 7;

INSERT INTO collocations (word_id, text, translation, sort_order)
SELECT id, 'hot air balloon', 'воздушный шар', 6
FROM words WHERE sequence_number = 7;

-- Add phrases
INSERT INTO phrases (word_id, text, translation, sort_order)
SELECT id, 'Let''s eat in the open air.', 'Давайте поедим на свежем воздухе', 1
FROM words WHERE sequence_number = 7;

INSERT INTO phrases (word_id, text, translation, sort_order)
SELECT id, 'It is nice to breath the clear air here.', 'Как хорошо здесь дышать свежим воздухом.', 2
FROM words WHERE sequence_number = 7;

INSERT INTO phrases (word_id, text, translation, sort_order)
SELECT id, 'We installed AC in the living room.', 'Мы установили кондиционер в гостиной', 3
FROM words WHERE sequence_number = 7;