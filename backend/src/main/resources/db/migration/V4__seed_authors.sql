-- V4__seed_authors.sql
-- Seed authors ("My Writers") and link to books

INSERT INTO authors (id, name, slug, bio, nationality) VALUES
('30000000-0000-0000-0000-000000000001', 'Arjun Patel', 'arjun-patel', 'Arjun Patel is a cognitive performance researcher and bestselling author focused on deep work and attention mastery.', 'India'),
('30000000-0000-0000-0000-000000000002', 'Raj Patel', 'raj-patel', 'Raj Patel writes about accelerated learning systems, memory architecture, and lifelong intellectual curiosity.', 'India'),
('30000000-0000-0000-0000-000000000003', 'James Wright', 'james-wright', 'James Wright is an executive coach and author of practical frameworks for personal clarity and sustainable achievement.', 'United Kingdom'),
('30000000-0000-0000-0000-000000000004', 'James Adams', 'james-adams', 'James Adams crafts atmospheric mysteries and psychological thrillers set along mist-covered coastlines.', 'United States'),
('30000000-0000-0000-0000-000000000005', 'Jessica Martin', 'jessica-martin', 'Jessica Martin is an acclaimed romance and contemporary drama novelist whose stories explore human connection.', 'Canada'),
('30000000-0000-0000-0000-000000000006', 'Laura Mitchell', 'laura-mitchell', 'Laura Mitchell is an astrophysicist turned science fiction novelist blending hard science with gripping human drama.', 'United States'),
('30000000-0000-0000-0000-000000000007', 'Daniel Reed', 'daniel-reed', 'Daniel Reed is a writer, minimalist, and productivity coach based in San Francisco. With a passion for intentional living, Daniel has dedicated his career to helping individuals simplify their lives - one habit, one space, and one thought at a time. He is the author of The Joy of Minimalism, an acclaimed guide to decluttering both physically and mentally.', 'United States'),
('30000000-0000-0000-0000-000000000008', 'Clara Nelson', 'clara-nelson', 'Clara Nelson is a gothic mystery writer known for haunted architecture and tightly wound suspense.', 'Ireland'),
('30000000-0000-0000-0000-000000000009', 'Emily Parker', 'emily-parker', 'Emily Parker writes illustrated children''s adventures celebrating curiosity, empathy, and animal companions.', 'Australia');

INSERT INTO book_authors (book_id, author_id, author_order) VALUES
('20000000-0000-0000-0000-000000000001', '30000000-0000-0000-0000-000000000001', 1),
('20000000-0000-0000-0000-000000000002', '30000000-0000-0000-0000-000000000002', 1),
('20000000-0000-0000-0000-000000000003', '30000000-0000-0000-0000-000000000003', 1),
('20000000-0000-0000-0000-000000000004', '30000000-0000-0000-0000-000000000004', 1),
('20000000-0000-0000-0000-000000000005', '30000000-0000-0000-0000-000000000005', 1),
('20000000-0000-0000-0000-000000000006', '30000000-0000-0000-0000-000000000006', 1),
('20000000-0000-0000-0000-000000000007', '30000000-0000-0000-0000-000000000007', 1),
('20000000-0000-0000-0000-000000000008', '30000000-0000-0000-0000-000000000008', 1),
('20000000-0000-0000-0000-000000000009', '30000000-0000-0000-0000-000000000009', 1),
('20000000-0000-0000-0000-000000000010', '30000000-0000-0000-0000-000000000007', 1),
('20000000-0000-0000-0000-000000000011', '30000000-0000-0000-0000-000000000006', 1),
('20000000-0000-0000-0000-000000000012', '30000000-0000-0000-0000-000000000001', 1);
