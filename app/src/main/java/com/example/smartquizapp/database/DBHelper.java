package com.example.smartquizapp.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class DBHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "SmartQuiz.db";
    public static final int DATABASE_VERSION = 3;

    // Tables
    public static final String TABLE_USERS = "users";
    public static final String TABLE_QUESTIONS = "questions";
    public static final String TABLE_SCORES = "scores";

    // Table creation SQL
    private static final String CREATE_TABLE_USERS =
            "CREATE TABLE " + TABLE_USERS + " (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "username TEXT UNIQUE," +
                    "email TEXT," +
                    "password TEXT," +
                    "nickname TEXT" +
                    ")";

    private static final String CREATE_TABLE_QUESTIONS =
            "CREATE TABLE " + TABLE_QUESTIONS + " (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "question TEXT," +
                    "option1 TEXT," +
                    "option2 TEXT," +
                    "option3 TEXT," +
                    "option4 TEXT," +
                    "answer TEXT," +
                    "category TEXT" +
                    ")";

    private static final String CREATE_TABLE_SCORES =
            "CREATE TABLE " + TABLE_SCORES + " (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "username TEXT," +
                    "score INTEGER," +
                    "category TEXT," +
                    "created_at DATETIME DEFAULT CURRENT_TIMESTAMP" +
                    ")";

    public DBHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_QUESTIONS);
        db.execSQL(CREATE_TABLE_SCORES);

        // seed questions
        insertDummyQuestions(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_QUESTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SCORES);
        onCreate(db);
    }

    // ================== Users handling ==================

    public boolean registerUser(String username, String email, String password, String nickname) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("username", username);
        values.put("email", email);
        values.put("password", password);
        values.put("nickname", nickname);
        long id = db.insert(TABLE_USERS, null, values);
        return id != -1;
    }

    public boolean resetPassword(String username, String nickname, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM users WHERE username=? AND nickname=?",
                new String[]{username, nickname}
        );

        if (cursor.getCount() > 0) {
            ContentValues values = new ContentValues();
            values.put("password", newPassword);

            long result = db.update(
                    "users",
                    values,
                    "username=? AND nickname=?",
                    new String[]{username, nickname}
            );

            cursor.close();
            db.close();
            return result > 0;
        }

        cursor.close();
        db.close();
        return false;
    }
    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM users WHERE username=? AND password=?",
                new String[]{username, password});

        boolean exists = cursor.getCount() > 0;

        cursor.close();
        db.close();
        return exists;
    }
    public boolean checkUsername(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM users WHERE username=?",
                new String[]{username});

        boolean exists = cursor.getCount() > 0;

        cursor.close();
        db.close();
        return exists;
    }
    public boolean isUsernameExists(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM " + TABLE_USERS + " WHERE username=?", new String[]{username});
        boolean ok = cursor.moveToFirst();
        cursor.close();
        return ok;
    }

    public boolean resetPasswordUsingNickname(String usernameOrEmail, String nickname, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM " + TABLE_USERS + " WHERE (username=? OR email=?) AND nickname=?",
                new String[]{usernameOrEmail, usernameOrEmail, nickname});
        if (cursor.moveToFirst()) {
            int id = cursor.getInt(0);
            ContentValues values = new ContentValues();
            values.put("password", newPassword);
            db.update(TABLE_USERS, values, "id=?", new String[]{String.valueOf(id)});
            cursor.close();
            return true;
        }
        cursor.close();
        return false;
    }

    // ================== Scores & Stats ==================

    public void saveScore(String username, int score, String category) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("username", username);
        values.put("score", score);
        values.put("category", category);
        db.insert(TABLE_SCORES, null, values);
    }

    public int getLastScore(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT score FROM " + TABLE_SCORES + " WHERE username=? ORDER BY id DESC LIMIT 1",
                new String[]{username});
        if (cursor.moveToFirst()) {
            int s = cursor.getInt(0);
            cursor.close();
            return s;
        }
        cursor.close();
        return 0;
    }

    public int getTotalQuizzes(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT COUNT(*) FROM scores WHERE username=?",
                new String[]{username}
        );
        if (c.moveToFirst()) {
            int total = c.getInt(0);
            c.close();
            return total;
        }
        return 0;
    }

    public int getPassedQuizzes(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT COUNT(*) FROM scores WHERE username=? AND score>=5",
                new String[]{username} // Assuming a passing score is 5 out of 10
        );
        if (c.moveToFirst()) {
            int passed = c.getInt(0);
            c.close();
            return passed;
        }
        return 0;
    }

    public double getAverageScore(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT AVG(score) FROM scores WHERE username=?",
                new String[]{username}
        );
        if (c.moveToFirst()) {
            double avg = c.getDouble(0);
            c.close();
            return avg;
        }
        return 0.0;
    }

    // ================== Questions handling ==================

    public Cursor getAllCategories() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT DISTINCT category FROM " + TABLE_QUESTIONS, null);
    }

    public Cursor getQuestionsByCategory(String category) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM " + TABLE_QUESTIONS + " WHERE category=? ORDER BY RANDOM() LIMIT 10",
                new String[]{category}
        );
    }

    // helper insert
    private void insertQuestion(SQLiteDatabase db, String question, String o1, String o2, String o3, String o4, String ans, String category) {
        ContentValues values = new ContentValues();
        values.put("question", question);
        values.put("option1", o1);
        values.put("option2", o2);
        values.put("option3", o3);
        values.put("option4", o4);
        values.put("answer", ans);
        values.put("category", category);
        db.insert(TABLE_QUESTIONS, null, values);
    }

    private void insertDummyQuestions(SQLiteDatabase db) {
        // --- 10 Categories with 10 Questions Each (Total 100 Questions) ---

        // Category 1: General Knowledge
        String gk = "General Knowledge";
        insertQuestion(db, "What is the capital of France?", "Berlin", "Madrid", "Paris", "Rome", "Paris", gk);
        insertQuestion(db, "Which planet is known as the Red Planet?", "Earth", "Mars", "Jupiter", "Venus", "Mars", gk);
        insertQuestion(db, "Who wrote 'Romeo and Juliet'?", "Charles Dickens", "William Shakespeare", "Leo Tolstoy", "Mark Twain", "William Shakespeare", gk);
        insertQuestion(db, "How many continents are there on Earth?", "5", "6", "7", "8", "7", gk);
        insertQuestion(db, "What is the largest ocean on Earth?", "Atlantic Ocean", "Indian Ocean", "Southern Ocean", "Pacific Ocean", "Pacific Ocean", gk);
        insertQuestion(db, "What is the main ingredient in guacamole?", "Tomato", "Avocado", "Onion", "Lime", "Avocado", gk);
        insertQuestion(db, "In which year did the Titanic sink?", "1910", "1912", "1914", "1916", "1912", gk);
        insertQuestion(db, "Which gas do plants primarily absorb from the atmosphere?", "Oxygen", "Nitrogen", "Carbon Dioxide", "Hydrogen", "Carbon Dioxide", gk);
        insertQuestion(db, "What is the currency of Japan?", "Yuan", "Won", "Yen", "Dollar", "Yen", gk);
        insertQuestion(db, "What is the name of the longest river in the world?", "Amazon River", "Nile River", "Yangtze River", "Mississippi River", "Nile River", gk);

        // Category 2: Programming
        String prog = "Programming";
        insertQuestion(db, "Which language is primarily used for Android app development (native)?", "Python", "Java", "Ruby", "Swift", "Java", prog);
        insertQuestion(db, "Which data structure uses LIFO order?", "Queue", "Stack", "LinkedList", "Tree", "Stack", prog);
        insertQuestion(db, "What does SQL stand for?", "Structured Query Language", "Simple Query Language", "Sequential Query Language", "Structured Queue Language", "Structured Query Language", prog);
        insertQuestion(db, "Which keyword is used to create a class in Java?", "struct", "class", "def", "function", "class", prog);
        insertQuestion(db, "What is the purpose of the 'finally' block in a try-catch-finally statement?", "Execute if an error occurs", "Execute only if no error occurs", "Execute regardless of error occurrence", "Handle memory allocation", "Execute regardless of error occurrence", prog);
        insertQuestion(db, "Which programming paradigm is JavaScript primarily known for?", "Functional", "Procedural", "Object-Oriented", "Logical", "Object-Oriented", prog);
        insertQuestion(db, "In C++, what does 'cout' stand for?", "Console Output", "Character Out", "Code Utility", "Compiler Output", "Console Output", prog);
        insertQuestion(db, "What is 'int a = 10;' an example of?", "Declaration", "Initialization", "Definition", "Compilation", "Initialization", prog);
        insertQuestion(db, "Which symbol is used for the logical AND operator in Java and C++?", "||", "&&", "!", "+", "&&", prog);
        insertQuestion(db, "What is the smallest unit of data storage in a computer?", "Byte", "Kilobyte", "Bit", "Gigabyte", "Bit", prog);

        // Category 3: Networking
        String net = "Networking";
        insertQuestion(db, "What does IP stand for in IP address?", "Internet Protocol", "Internal Program", "Internet Process", "Internal Protocol", "Internet Protocol", net);
        insertQuestion(db, "Which device forwards packets between different networks?", "Switch", "Router", "Hub", "Repeater", "Router", net);
        insertQuestion(db, "What protocol is used to send email?", "HTTP", "FTP", "SMTP", "SNMP", "SMTP", net);
        insertQuestion(db, "Which layer of OSI model is responsible for routing?", "Transport", "Network", "Session", "Application", "Network", net);
        insertQuestion(db, "What is the standard port number for HTTP?", "21", "23", "80", "443", "80", net);
        insertQuestion(db, "What does DHCP stand for?", "Domain Host Configuration Protocol", "Dynamic Host Control Protocol", "Dynamic Host Configuration Protocol", "Data Hyperlink Control Protocol", "Dynamic Host Configuration Protocol", net);
        insertQuestion(db, "What is a group of computers connected in a small geographical area called?", "WAN", "MAN", "LAN", "GAN", "LAN", net);
        insertQuestion(db, "Which media access method is used by standard Ethernet?", "Token Passing", "CSMA/CD", "Polling", "Reservation", "CSMA/CD", net);
        insertQuestion(db, "Which address is unique for every device on a LAN and is part of the Data Link Layer?", "IP Address", "Port Address", "MAC Address", "Network Address", "MAC Address", net);
        insertQuestion(db, "What is 127.0.0.1 commonly known as?", "Default Gateway", "Broadcast Address", "Loopback Address", "Subnet Mask", "Loopback Address", net);

        // Category 4: History
        String hist = "History";
        insertQuestion(db, "In which century was the Magna Carta signed?", "11th century", "12th century", "13th century", "14th century", "13th century", hist);
        insertQuestion(db, "Who was the first President of the United States?", "Thomas Jefferson", "Abraham Lincoln", "George Washington", "John Adams", "George Washington", hist);
        insertQuestion(db, "When did World War II end?", "1942", "1945", "1950", "1939", "1945", hist);
        insertQuestion(db, "What ancient civilization built the pyramids of Giza?", "Roman", "Greek", "Egyptian", "Mesopotamian", "Egyptian", hist);
        insertQuestion(db, "The fall of the Berlin Wall occurred in which year?", "1985", "1989", "1991", "2000", "1989", hist);
        insertQuestion(db, "Who is credited with inventing the printing press?", "Leonardo da Vinci", "Johannes Gutenberg", "Galileo Galilei", "Isaac Newton", "Johannes Gutenberg", hist);
        insertQuestion(db, "Which country was known as Persia until 1935?", "Turkey", "Iraq", "Iran", "Saudi Arabia", "Iran", hist);
        insertQuestion(db, "What was the primary cause of the Opium Wars in China?", "Territorial disputes", "Trade imbalance and drug trafficking", "Religious conflict", "Dynastic succession", "Trade imbalance and drug trafficking", hist);
        insertQuestion(db, "The Renaissance began in which European country?", "France", "Spain", "Italy", "England", "Italy", hist);
        insertQuestion(db, "The Byzantine Empire's capital was what city?", "Athens", "Rome", "Constantinople", "Alexandria", "Constantinople", hist);

        // Category 5: Science
        String science = "Science";
        insertQuestion(db, "What is the chemical symbol for gold?", "Ag", "Au", "Fe", "Cu", "Au", science);
        insertQuestion(db, "What force keeps planets in orbit around the sun?", "Electromagnetism", "Tension", "Gravity", "Friction", "Gravity", science);
        insertQuestion(db, "What is the pH level of pure water?", "0", "7", "14", "10", "7", science);
        insertQuestion(db, "Which scientist developed the theory of relativity?", "Isaac Newton", "Albert Einstein", "Nikola Tesla", "Galileo Galilei", "Albert Einstein", science);
        insertQuestion(db, "What is the hardest natural substance on Earth?", "Gold", "Iron", "Diamond", "Quartz", "Diamond", science);
        insertQuestion(db, "What are the building blocks of proteins?", "Lipids", "Amino Acids", "Nucleic Acids", "Carbohydrates", "Amino Acids", science);
        insertQuestion(db, "In which part of a plant does photosynthesis primarily take place?", "Roots", "Stem", "Flowers", "Leaves", "Leaves", science);
        insertQuestion(db, "What is the process of a solid turning directly into a gas called?", "Evaporation", "Condensation", "Sublimation", "Deposition", "Sublimation", science);
        insertQuestion(db, "What astronomical unit is the distance light travels in one year?", "Light-hour", "Light-year", "Parsec", "Astronomical Unit (AU)", "Light-year", science);
        insertQuestion(db, "Which element is the most abundant in the Earth's atmosphere?", "Oxygen", "Argon", "Carbon Dioxide", "Nitrogen", "Nitrogen", science);

        // Category 6: Literature
        String lit = "Literature";
        insertQuestion(db, "Who is the author of '1984'?", "Aldous Huxley", "George Orwell", "F. Scott Fitzgerald", "Ernest Hemingway", "George Orwell", lit);
        insertQuestion(db, "What literary device is the repetition of initial consonant sounds in successive words?", "Metaphor", "Alliteration", "Simile", "Hyperbole", "Alliteration", lit);
        insertQuestion(db, "Homer is traditionally credited with authoring which epic poem?", "The Aeneid", "The Odyssey", "Beowulf", "Divine Comedy", "The Odyssey", lit);
        insertQuestion(db, "The character 'Sherlock Holmes' was created by which author?", "Edgar Allan Poe", "Arthur Conan Doyle", "Agatha Christie", "Mark Twain", "Arthur Conan Doyle", lit);
        insertQuestion(db, "In 'Moby Dick,' what is the name of Captain Ahab's ship?", "The Pequod", "The Nautilus", "The Flying Dutchman", "The Hispaniola", "The Pequod", lit);
        insertQuestion(db, "Which poet wrote the line, 'Two roads diverged in a yellow wood'?", "Walt Whitman", "Robert Frost", "T.S. Eliot", "Emily Dickinson", "Robert Frost", lit);
        insertQuestion(db, "A story told through letters is an example of what kind of novel?", "Picaresque", "Epistolary", "Gothic", "Novella", "Epistolary", lit);
        insertQuestion(db, "Who is the playwright of 'A Midsummer Night's Dream'?", "Ben Jonson", "Christopher Marlowe", "William Shakespeare", "John Milton", "William Shakespeare", lit);
        insertQuestion(db, "What is the name of the protagonist in 'The Great Gatsby'?", "Tom Buchanan", "Nick Carraway", "Jay Gatsby", "Jordan Baker", "Jay Gatsby", lit);
        insertQuestion(db, "What is a group of lines forming the basic recurring metrical unit in a poem called?", "Couplet", "Verse", "Stanza", "Rhyme", "Stanza", lit);

        // Category 7: Geography
        String geo = "Geography";
        insertQuestion(db, "What is the highest mountain peak in Africa?", "Mount Kilimanjaro", "Mount Kenya", "Mount Stanley", "Mount Everest", "Mount Kilimanjaro", geo);
        insertQuestion(db, "Which country is both an island and a continent?", "Greenland", "New Zealand", "Australia", "Japan", "Australia", geo);
        insertQuestion(db, "The Sahara Desert is located on which continent?", "Asia", "South America", "Africa", "North America", "Africa", geo);
        insertQuestion(db, "Which strait separates Europe from Africa?", "Strait of Hormuz", "Strait of Malacca", "Strait of Gibraltar", "Bosphorus Strait", "Strait of Gibraltar", geo);
        insertQuestion(db, "What is the world's most populous city (by city proper definition)?", "Beijing", "Delhi", "Tokyo", "Shanghai", "Tokyo", geo);
        insertQuestion(db, "Which US state is known as the 'Sunshine State'?", "California", "Hawaii", "Florida", "Arizona", "Florida", geo);
        insertQuestion(db, "What is a narrow strip of land connecting two larger landmasses?", "Peninsula", "Archipelago", "Isthmus", "Plateau", "Isthmus", geo);
        insertQuestion(db, "The Ring of Fire is located in which ocean?", "Atlantic", "Indian", "Arctic", "Pacific", "Pacific", geo);
        insertQuestion(db, "The Prime Meridian passes through which English city?", "London", "Manchester", "Greenwich", "Birmingham", "Greenwich", geo);
        insertQuestion(db, "The capital city of Canada is?", "Toronto", "Vancouver", "Montreal", "Ottawa", "Ottawa", geo);

        // Category 8: Sports
        String sport = "Sports";
        insertQuestion(db, "How many players are on a soccer team (on the field)?", "10", "11", "12", "9", "11", sport);
        insertQuestion(db, "What is the term for a score of zero in tennis?", "Null", "Deuce", "Love", "Ad", "Love", sport);
        insertQuestion(db, "Which country won the first-ever FIFA World Cup in 1930?", "Brazil", "Italy", "Uruguay", "Argentina", "Uruguay", sport);
        insertQuestion(db, "In which sport would you perform a slam dunk?", "Baseball", "Ice Hockey", "Basketball", "Volleyball", "Basketball", sport);
        insertQuestion(db, "What is the maximum number of times a player can hit a volleyball before it must cross the net?", "1", "2", "3", "4", "3", sport);
        insertQuestion(db, "What famous cyclist was stripped of his seven Tour de France titles?", "Chris Froome", "Lance Armstrong", "Eddy Merckx", "Miguel Indurain", "Lance Armstrong", sport);
        insertQuestion(db, "The Olympics are held every how many years?", "2", "3", "4", "5", "4", sport);
        insertQuestion(db, "What is the name of the professional American football league?", "MLB", "NBA", "NFL", "NHL", "NFL", sport);
        insertQuestion(db, "How many holes are played in a standard round of golf?", "9", "12", "18", "24", "18", sport);
        insertQuestion(db, "Which martial art originated in Korea and emphasizes kicking techniques?", "Karate", "Judo", "Taekwondo", "Kung Fu", "Taekwondo", sport);

        // Category 9: Movies & TV
        String media = "Movies & TV";
        insertQuestion(db, "Which director is known for films like 'Pulp Fiction' and 'Reservoir Dogs'?", "Steven Spielberg", "Quentin Tarantino", "Martin Scorsese", "Christopher Nolan", "Quentin Tarantino", media);
        insertQuestion(db, "What animated film features a character named Buzz Lightyear?", "A Bug's Life", "Monsters, Inc.", "Toy Story", "Finding Nemo", "Toy Story", media);
        insertQuestion(db, "What is the name of the spaceship in the 'Star Wars' saga that Han Solo captains?", "Star Destroyer", "Millennium Falcon", "X-Wing", "Executor", "Millennium Falcon", media);
        insertQuestion(db, "Which actress played Hermione Granger in the 'Harry Potter' films?", "Evanna Lynch", "Bonnie Wright", "Emma Watson", "Katie Leung", "Emma Watson", media);
        insertQuestion(db, "What fictional city is Batman's base of operations?", "Metropolis", "Starling City", "Gotham City", "Central City", "Gotham City", media);
        insertQuestion(db, "What TV show's theme song famously begins with the lyrics, 'So no one told you life was gonna be this way'?", "Seinfeld", "The Office", "Friends", "How I Met Your Mother", "Friends", media);
        insertQuestion(db, "The Lord of the Rings trilogy was directed by whom?", "Peter Jackson", "Guillermo del Toro", "Steven Spielberg", "Ridley Scott", "Peter Jackson", media);
        insertQuestion(db, "Which actor played Captain Jack Sparrow in the 'Pirates of the Caribbean' series?", "Orlando Bloom", "Johnny Depp", "Geoffrey Rush", "Keira Knightley", "Johnny Depp", media);
        insertQuestion(db, "In the TV show 'Breaking Bad,' what is Walter White's alias?", "Saul Goodman", "Mike Ehrmantraut", "Heisenberg", "Jesse Pinkman", "Heisenberg", media);
        insertQuestion(db, "What classic film famously features the line, 'Frankly, my dear, I don't give a damn'?", "Casablanca", "Gone with the Wind", "Citizen Kane", "The Godfather", "Gone with the Wind", media);

        // Category 10: Music
        String music = "Music";
        insertQuestion(db, "Which instrument is often called the 'King of Instruments'?", "Guitar", "Piano", "Violin", "Organ", "Organ", music);
        insertQuestion(db, "Who is known as the 'King of Pop'?", "Elvis Presley", "Prince", "Michael Jackson", "Madonna", "Michael Jackson", music);
        insertQuestion(db, "What does the musical abbreviation 'tempo' refer to?", "Volume", "Speed", "Pitch", "Style", "Speed", music);
        insertQuestion(db, "Which famous band sang the hit song 'Bohemian Rhapsody'?", "The Beatles", "Led Zeppelin", "Queen", "Pink Floyd", "Queen", music);
        insertQuestion(db, "What is a group of eight notes called in music?", "Octave", "Chord", "Scale", "Arpeggio", "Octave", music);
        insertQuestion(db, "Who composed the 'Four Seasons' concertos?", "Bach", "Mozart", "Beethoven", "Vivaldi", "Vivaldi", music);
        insertQuestion(db, "What year did Elvis Presley die?", "1975", "1977", "1980", "1985", "1977", music);
        insertQuestion(db, "What type of music originated in the African-American communities of New Orleans in the late 19th and early 20th centuries?", "Blues", "Gospel", "Jazz", "Folk", "Jazz", music);
        insertQuestion(db, "What does the 'B' stand for in the name of the band 'The Bee Gees'?", "Brothers", "Boys", "Band", "Beat", "Brothers", music);
        insertQuestion(db, "How many strings does a standard acoustic guitar have?", "4", "5", "6", "7", "6", music);
    }
}