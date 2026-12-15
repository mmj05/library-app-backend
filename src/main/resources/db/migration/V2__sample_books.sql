-- Sample catalog so a fresh database has something to browse.
-- Categories match the frontend filter: FE, BE, Data, DevOps.
INSERT INTO book (title, author, description, copies, copies_available, category) VALUES
 ('Eloquent JavaScript', 'Marijn Haverbeke', 'A tour of JavaScript from the basics to the browser and Node.', 5, 5, 'FE'),
 ('Learning React', 'Alex Banks and Eve Porcello', 'Building user interfaces with React and modern JavaScript.', 3, 3, 'FE'),
 ('Spring in Action', 'Craig Walls', 'Building applications with the Spring Framework and Spring Boot.', 4, 4, 'BE'),
 ('Effective Java', 'Joshua Bloch', 'Practical advice for writing clear, correct Java.', 2, 2, 'BE'),
 ('Designing Data-Intensive Applications', 'Martin Kleppmann', 'How databases and distributed systems store and move data.', 3, 3, 'Data'),
 ('The Phoenix Project', 'Gene Kim, Kevin Behr and George Spafford', 'A novel about IT, DevOps and delivering work faster.', 1, 1, 'DevOps');
