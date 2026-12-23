-- V3__seed_books.sql
-- Seed books from Book Worm wireframes and map categories

INSERT INTO books (id, isbn, title, slug, short_description, full_description, price, format, language, page_count, stock_quantity, sold_count, average_rating, review_count, delivery_days, is_bestseller, is_new_launch, is_recommended, cover_theme_color) VALUES
('20000000-0000-0000-0000-000000000001', '9781000000001', 'The Art of Focus', 'the-art-of-focus', 'Practical guide to mastering focus & boosting productivity every day.', 'A comprehensive playbook for deep work, attention management, and sustainable daily focus in a distracted world.', 399.00, 'PAPERBACK', 'English', 248, 120, 480, 4.80, 12, 4, FALSE, FALSE, TRUE, '#f3efe6'),
('20000000-0000-0000-0000-000000000002', '9781000000002', 'The Art of Learning', 'the-art-of-learning', 'Master the mindset and methods for effective lifelong learning.', 'Discover evidence-based techniques for rapid skill acquisition, deliberate practice, and retention.', 259.00, 'PAPERBACK', 'English', 210, 95, 390, 4.70, 9, 4, FALSE, FALSE, TRUE, '#d92b1e'),
('20000000-0000-0000-0000-000000000003', '9781000000003', 'The Path to Success', 'the-path-to-success', 'A practical guide to achieving goals with clarity and confidence.', 'Turn ambition into measurable execution with structured goal setting, resilience habits, and leadership principles.', 359.00, 'PAPERBACK', 'English', 276, 110, 510, 4.85, 15, 4, FALSE, FALSE, TRUE, '#0f5c78'),
('20000000-0000-0000-0000-000000000004', '9781000000004', 'The Midnight Hour', 'the-midnight-hour', 'Haunting tale of a man''s journey & the shadows of a forgotten past.', 'When the clock strikes twelve in an isolated coastal town, buried secrets resurface with chilling consequences.', 299.00, 'PAPERBACK', 'English', 320, 80, 720, 4.65, 24, 4, TRUE, FALSE, FALSE, '#0b2538'),
('20000000-0000-0000-0000-000000000005', '9781000000005', 'Beneath the Stars', 'beneath-the-stars', 'A heartwarming tale, where two souls discover who you need.', 'Under an autumn sky, two strangers bound by fate confront grief, second chances, and enduring love.', 499.00, 'HARDCOVER', 'English', 340, 65, 890, 4.90, 31, 5, TRUE, FALSE, FALSE, '#24142b'),
('20000000-0000-0000-0000-000000000006', '9781000000006', 'The Final Frontier', 'the-final-frontier', 'A mission to space secrets to change humanity forever.', 'A deep-space crew intercepts an ancient orbital signal that challenges everything known about human origins.', 359.00, 'PAPERBACK', 'English', 384, 90, 640, 4.75, 19, 4, TRUE, FALSE, FALSE, '#111a2b'),
('20000000-0000-0000-0000-000000000007', '9781000000007', 'Joy of Minimalism', 'joy-of-minimalism', 'Declutter your life to uncover peace, clarity, and joy.', 'In The Joy of Minimalism, Daniel Reed guides you through practical strategies to declutter your mind, space, and schedule. Whether you are overwhelmed, over-committed, or just over it, this book offers a calm, mindful approach to building a simpler, more fulfilling life.', 149.00, 'PAPERBACK', 'English', 192, 150, 345, 5.00, 1, 3, FALSE, TRUE, TRUE, '#f5c518'),
('20000000-0000-0000-0000-000000000008', '9781000000008', 'The Vanishing House', 'the-vanishing-house', 'A chilling mystery unfolds within a house that disappears.', 'Every winter solstice the manor at Thornhill vanishes from the valley—until an investigator steps inside.', 99.00, 'EBOOK', 'English', 260, 500, 410, 4.60, 14, 1, FALSE, TRUE, FALSE, '#12312d'),
('20000000-0000-0000-0000-000000000009', '9781000000009', 'The Lost Kitten', 'the-lost-kitten', 'A heartwarming tale of courage, friendship, and feline adventure.', 'Milo the ginger kitten wanders beyond the garden gate and discovers kindness, bravery, and the way home.', 339.00, 'HARDCOVER', 'English', 140, 75, 290, 4.95, 18, 4, FALSE, TRUE, FALSE, '#e87a14'),
('20000000-0000-0000-0000-000000000010', '9781000000010', 'Echoes of Kyoto', 'echoes-of-kyoto', 'A serene travel memoir through hidden temples and tea houses.', 'Walk misty bamboo groves and centuries-old artisan alleys across Japan''s cultural heartland.', 279.00, 'PAPERBACK', 'English', 228, 60, 180, 4.55, 7, 5, FALSE, TRUE, FALSE, '#2e4a3d'),
('20000000-0000-0000-0000-000000000011', '9781000000011', 'Quantum Horizons', 'quantum-horizons', 'Exploring entanglement, computation, and the fabric of reality.', 'An accessible tour through quantum mechanics and how next-generation computers reshape science.', 449.00, 'HARDCOVER', 'English', 312, 45, 260, 4.80, 11, 5, TRUE, FALSE, TRUE, '#1d2d50'),
('20000000-0000-0000-0000-000000000012', '9781000000012', 'Spices of the Silk Road', 'spices-of-the-silk-road', '80 heirloom recipes and culinary stories across Asia.', 'A lushly illustrated cookbook celebrating aromatic spice blends, street food, and family feasts.', 549.00, 'HARDCOVER', 'Hindi', 290, 55, 310, 4.70, 10, 5, FALSE, FALSE, FALSE, '#8c2f1b');

-- Book <-> Category associations
INSERT INTO book_categories (book_id, category_id) VALUES
('20000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000007'),
('20000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000020'),
('20000000-0000-0000-0000-000000000002', '10000000-0000-0000-0000-000000000007'),
('20000000-0000-0000-0000-000000000002', '10000000-0000-0000-0000-000000000020'),
('20000000-0000-0000-0000-000000000003', '10000000-0000-0000-0000-000000000007'),
('20000000-0000-0000-0000-000000000003', '10000000-0000-0000-0000-000000000020'),
('20000000-0000-0000-0000-000000000004', '10000000-0000-0000-0000-000000000002'),
('20000000-0000-0000-0000-000000000004', '10000000-0000-0000-0000-000000000021'),
('20000000-0000-0000-0000-000000000005', '10000000-0000-0000-0000-000000000001'),
('20000000-0000-0000-0000-000000000005', '10000000-0000-0000-0000-000000000015'),
('20000000-0000-0000-0000-000000000005', '10000000-0000-0000-0000-000000000021'),
('20000000-0000-0000-0000-000000000006', '10000000-0000-0000-0000-000000000003'),
('20000000-0000-0000-0000-000000000006', '10000000-0000-0000-0000-000000000021'),
('20000000-0000-0000-0000-000000000007', '10000000-0000-0000-0000-000000000007'),
('20000000-0000-0000-0000-000000000007', '10000000-0000-0000-0000-000000000020'),
('20000000-0000-0000-0000-000000000008', '10000000-0000-0000-0000-000000000002'),
('20000000-0000-0000-0000-000000000008', '10000000-0000-0000-0000-000000000021'),
('20000000-0000-0000-0000-000000000009', '10000000-0000-0000-0000-000000000011'),
('20000000-0000-0000-0000-000000000009', '10000000-0000-0000-0000-000000000021'),
('20000000-0000-0000-0000-000000000010', '10000000-0000-0000-0000-000000000009'),
('20000000-0000-0000-0000-000000000010', '10000000-0000-0000-0000-000000000008'),
('20000000-0000-0000-0000-000000000011', '10000000-0000-0000-0000-000000000016'),
('20000000-0000-0000-0000-000000000011', '10000000-0000-0000-0000-000000000020'),
('20000000-0000-0000-0000-000000000012', '10000000-0000-0000-0000-000000000010');
