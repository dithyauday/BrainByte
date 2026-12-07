package quiz.db;

import quiz.model.Question;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:quizgame.db";
    private static final String DEFAULT_DATASET_FILE = "Brainbyte_CN_Cleaned_3.csv";
    private static DatabaseManager instance;

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    private DatabaseManager() {
        initDatabase();
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    private void initDatabase() {
        try {

            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("Notice: SQLite JDBC Driver not found in classpath. Standard fallback enabled: " + e.getMessage());
        }

        String createPlayersTable = "CREATE TABLE IF NOT EXISTS players (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT UNIQUE NOT NULL, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ");";

        String createQuestionsTable = "CREATE TABLE IF NOT EXISTS questions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "question_text TEXT NOT NULL, " +
                "option_a TEXT NOT NULL, " +
                "option_b TEXT NOT NULL, " +
                "option_c TEXT NOT NULL, " +
                "option_d TEXT NOT NULL, " +
                "correct_option INTEGER NOT NULL, " +
                "category TEXT, " +
                "explanation TEXT" +
                ");";

        String createScoresTable = "CREATE TABLE IF NOT EXISTS scores (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "player_id INTEGER NOT NULL, " +
                "score INTEGER NOT NULL, " +
                "questions_answered INTEGER NOT NULL, " +
                "correct_answers INTEGER NOT NULL, " +
                "played_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (player_id) REFERENCES players(id)" +
                ");";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createPlayersTable);
            stmt.execute(createQuestionsTable);
            ensureExplanationColumn(stmt);
            stmt.execute(createScoresTable);
        } catch (SQLException e) {
            System.err.println("Database initialization error: " + e.getMessage());
        }

        loadDefaultDataset();
    }

    private void ensureExplanationColumn(Statement stmt) throws SQLException {
        boolean hasExplanation = false;
        try (ResultSet rs = stmt.executeQuery("PRAGMA table_info(questions);")) {
            while (rs.next()) {
                if ("explanation".equalsIgnoreCase(rs.getString("name"))) {
                    hasExplanation = true;
                    break;
                }
            }
        }
        if (!hasExplanation) {
            stmt.execute("ALTER TABLE questions ADD COLUMN explanation TEXT;");
        }
    }

    private void loadDefaultDataset() {
        File dataset = new File(DEFAULT_DATASET_FILE);
        if (!dataset.isFile()) {
            wipeQuestions();
            System.err.println("Default dataset not found: " + dataset.getAbsolutePath()
                    + ". Questions table left empty (no seeded fallback questions).");
            return;
        }

        try {
            int count = replaceQuestionsFromFile(dataset);
            System.out.println("Question dataset loaded from " + dataset.getName()
                    + ": " + count + " questions with explanations.");
        } catch (Exception e) {
            wipeQuestions();
            System.err.println("Failed to load default dataset " + dataset.getName()
                    + ": " + e.getMessage() + ". Questions table left empty.");
        }
    }

    private void wipeQuestions() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM questions;");
        } catch (SQLException e) {
            System.err.println("Error clearing questions table: " + e.getMessage());
        }
    }

    public synchronized int getOrCreatePlayer(String username) {
        String cleanUser = (username == null || username.trim().isEmpty()) ? "Player_" + System.currentTimeMillis() % 1000 : username.trim();
        String selectSql = "SELECT id FROM players WHERE username = ?;";
        String insertSql = "INSERT INTO players (username) VALUES (?);";

        try (Connection conn = getConnection()) {
            try (PreparedStatement pstmt = conn.prepareStatement(selectSql)) {
                pstmt.setString(1, cleanUser);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }

            try (PreparedStatement pstmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, cleanUser);
                pstmt.executeUpdate();
                ResultSet generatedKeys = pstmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error in getOrCreatePlayer: " + e.getMessage());
        }
        return -1;
    }

    public synchronized List<Question> loadQuestions(int limit) {
        List<Question> list = new ArrayList<>();
        String sql = "SELECT id, question_text, option_a, option_b, option_c, option_d, correct_option, category, explanation " +
                     "FROM questions ORDER BY RANDOM() LIMIT ?;";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, limit);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Question q = new Question(
                        rs.getInt("id"),
                        rs.getString("question_text"),
                        rs.getString("option_a"),
                        rs.getString("option_b"),
                        rs.getString("option_c"),
                        rs.getString("option_d"),
                        rs.getInt("correct_option"),
                        rs.getString("category"),
                        rs.getString("explanation")
                );
                list.add(q);
            }
        } catch (SQLException e) {
            System.err.println("Error loading questions from DB: " + e.getMessage());
        }

        return list;
    }

    public synchronized void saveScore(int playerId, int score, int totalAnswered, int correctAnswers) {
        if (playerId <= 0) return;
        String sql = "INSERT INTO scores (player_id, score, questions_answered, correct_answers) VALUES (?, ?, ?, ?);";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, playerId);
            pstmt.setInt(2, score);
            pstmt.setInt(3, totalAnswered);
            pstmt.setInt(4, correctAnswers);
            pstmt.executeUpdate();
            System.out.println("Saved score for player ID " + playerId + ": " + score + " points.");
        } catch (SQLException e) {
            System.err.println("Error saving score: " + e.getMessage());
        }
    }

    public synchronized String getGlobalLeaderboardFormatted(int topN) {
        StringBuffer sb = new StringBuffer();
        sb.append("RANK | PLAYER           | HIGH SCORE | ACCURACY   | DATE\n");
        sb.append("-----+------------------+------------+------------+---------------------\n");

        String sql = "SELECT p.username, s.score, s.correct_answers, s.questions_answered, s.played_at " +
                     "FROM scores s " +
                     "JOIN players p ON s.player_id = p.id " +
                     "ORDER BY s.score DESC, s.played_at DESC LIMIT ?;";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, topN);
            ResultSet rs = pstmt.executeQuery();
            int rank = 1;
            boolean hasRows = false;
            while (rs.next()) {
                hasRows = true;
                String user = rs.getString("username");
                int score = rs.getInt("score");
                int correct = rs.getInt("correct_answers");
                int total = rs.getInt("questions_answered");
                String date = rs.getString("played_at");
                String acc = correct + "/" + total;

                sb.append(String.format("#%-3d | %-16s | %-10d | %-10s | %s\n",
                        rank++, user, score, acc, (date != null ? date : "Just now")));
            }
            if (!hasRows) {
                sb.append("No recorded scores yet. Play a game to make history!\n");
            }
        } catch (SQLException e) {
            sb.append("Error retrieving leaderboard: ").append(e.getMessage()).append("\n");
        }
        return sb.toString();
    }

    /**
     * Replaces all quiz questions from a .csv or .txt dataset file.
     * CSV column order is detected from the header and may include:
     *   id, category/topic, difficulty, question, option_a, option_b,
     *   option_c, option_d, correct_answer, explanation
     * Quoted fields containing commas are supported. If no header is present,
     * the legacy order is used:
     *   question, optA, optB, optC, optD, correctAnswer, category[, explanation]
     * correctAnswer accepts A/B/C/D or 0/1/2/3.
     * Returns the number of questions imported.
     */
    public synchronized int replaceQuestionsFromFile(File file) throws Exception {
        if (file == null || !file.exists() || !file.isFile()) {
            throw new IllegalArgumentException("Dataset file not found.");
        }

        List<Question> parsed = parseQuestionsFromFile(file);
        if (parsed.isEmpty()) {
            throw new IllegalArgumentException("No valid questions found. Expected columns: question, option_a, "
                    + "option_b, option_c, option_d, correct_answer, category/topic, explanation.");
        }
        return replaceQuestions(parsed);
    }

    private List<Question> parseQuestionsFromFile(File file) throws Exception {
        List<Question> parsed = new ArrayList<Question>();
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"));
            String line;
            boolean firstContentLine = true;
            boolean layoutResolved = false;
            Map<String, Integer> header = null;

            while ((line = reader.readLine()) != null) {
                if (firstContentLine && line.length() > 0 && line.charAt(0) == '\uFEFF') {
                    line = line.substring(1);
                }
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }

                String[] parts = parseDatasetLine(trimmed);
                if (parts == null || parts.length < 2) {
                    firstContentLine = false;
                    continue;
                }

                if (!layoutResolved) {
                    if (isHeaderRow(parts)) {
                        header = buildHeaderMap(parts);
                        layoutResolved = true;
                        firstContentLine = false;
                        continue;
                    }
                    layoutResolved = true;
                }
                firstContentLine = false;

                int questionIdx;
                int optionAIdx;
                int optionBIdx;
                int optionCIdx;
                int optionDIdx;
                int correctIdx;
                int categoryIdx;
                int explanationIdx;

                if (header != null) {
                    questionIdx = findColumn(header, "question", "question_text", "prompt", "q");
                    optionAIdx = findColumn(header, "option_a", "opta", "opt_a", "a", "choice_a");
                    optionBIdx = findColumn(header, "option_b", "optb", "opt_b", "b", "choice_b");
                    optionCIdx = findColumn(header, "option_c", "optc", "opt_c", "c", "choice_c");
                    optionDIdx = findColumn(header, "option_d", "optd", "opt_d", "d", "choice_d");
                    correctIdx = findColumn(header, "correct_answer", "correct_option", "correct", "answer");
                    categoryIdx = findColumn(header, "category", "topic", "category_topic", "topic_category");
                    explanationIdx = findColumn(header, "explanation", "explanation_2_line", "explanation_2line",
                            "explanation2line", "explanation_text", "rationale", "reason");
                    if (questionIdx < 0 || optionAIdx < 0 || optionBIdx < 0
                            || optionCIdx < 0 || optionDIdx < 0 || correctIdx < 0) {
                        continue;
                    }
                } else if (parts.length >= 10 && safeTrim(parts[0]).matches("\\d+")) {
                    // Headerless BrainByte dataset shape: id, category, difficulty, question, ...
                    categoryIdx = 1;
                    questionIdx = 3;
                    optionAIdx = 4;
                    optionBIdx = 5;
                    optionCIdx = 6;
                    optionDIdx = 7;
                    correctIdx = 8;
                    explanationIdx = 9;
                } else if (parts.length >= 8) {
                    questionIdx = 0;
                    optionAIdx = 1;
                    optionBIdx = 2;
                    optionCIdx = 3;
                    optionDIdx = 4;
                    correctIdx = 5;
                    categoryIdx = 6;
                    explanationIdx = 7;
                } else if (parts.length >= 7) {
                    questionIdx = 0;
                    optionAIdx = 1;
                    optionBIdx = 2;
                    optionCIdx = 3;
                    optionDIdx = 4;
                    correctIdx = 5;
                    categoryIdx = 6;
                    explanationIdx = -1;
                } else {
                    continue;
                }

                String questionText = fieldAt(parts, questionIdx);
                String optA = fieldAt(parts, optionAIdx);
                String optB = fieldAt(parts, optionBIdx);
                String optC = fieldAt(parts, optionCIdx);
                String optD = fieldAt(parts, optionDIdx);
                String correctRaw = fieldAt(parts, correctIdx);
                String category = fieldAt(parts, categoryIdx);
                String explanation = fieldAt(parts, explanationIdx)
                        .replace("\r", " ").replace("\n", " ").trim();

                if (questionText.isEmpty() || optA.isEmpty() || optB.isEmpty()
                        || optC.isEmpty() || optD.isEmpty()) {
                    continue;
                }

                int correctIndex = parseCorrectAnswer(correctRaw);
                if (correctIndex < 0 || correctIndex > 3) {
                    continue;
                }
                if (category.isEmpty()) {
                    category = "General";
                }

                parsed.add(new Question(0, questionText, optA, optB, optC, optD,
                        correctIndex, category, explanation));
            }
        } finally {
            if (reader != null) {
                try { reader.close(); } catch (Exception ignored) {}
            }
        }
        return parsed;
    }

    private int replaceQuestions(List<Question> parsed) throws Exception {
        Connection conn = null;
        boolean oldAutoCommit = true;
        try {
            conn = getConnection();
            oldAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("DELETE FROM questions;");
            }

            String insertSql = "INSERT INTO questions (question_text, option_a, option_b, option_c, " +
                    "option_d, correct_option, category, explanation) VALUES (?, ?, ?, ?, ?, ?, ?, ?);";
            try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                for (Question q : parsed) {
                    pstmt.setString(1, q.getQuestionText());
                    pstmt.setString(2, q.getOption(0));
                    pstmt.setString(3, q.getOption(1));
                    pstmt.setString(4, q.getOption(2));
                    pstmt.setString(5, q.getOption(3));
                    pstmt.setInt(6, q.getCorrectOption());
                    pstmt.setString(7, q.getCategory());
                    pstmt.setString(8, q.getExplanation());
                    pstmt.addBatch();
                }
                pstmt.executeBatch();
            }

            conn.commit();
            return parsed.size();
        } catch (Exception e) {
            if (conn != null) {
                try { conn.rollback(); } catch (Exception ignored) {}
            }
            throw e;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(oldAutoCommit); } catch (Exception ignored) {}
                try { conn.close(); } catch (Exception ignored) {}
            }
        }
    }

    private String[] parseDatasetLine(String line) {
        if (line.indexOf('|') >= 0 && line.indexOf(',') < 0) {
            // Pipe-delimited format
            String[] parts = line.split("\\|", -1);
            return parts;
        }
        // CSV (supports quoted fields and commas inside quotes)
        List<String> fields = new ArrayList<String>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++; // skip escaped quote
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields.toArray(new String[0]);
    }

    private boolean isHeaderRow(String[] parts) {
        if (parts == null || parts.length == 0) return false;
        boolean hasQuestion = false;
        boolean hasOption = false;
        for (String part : parts) {
            String normalized = normalizeHeader(part);
            if (normalized.equals("question") || normalized.equals("question_text") || normalized.equals("q")) {
                hasQuestion = true;
            }
            if (normalized.equals("option_a") || normalized.equals("opta")
                    || normalized.equals("opt_a") || normalized.equals("a")) {
                hasOption = true;
            }
        }
        return hasQuestion && hasOption;
    }

    private Map<String, Integer> buildHeaderMap(String[] parts) {
        Map<String, Integer> map = new HashMap<String, Integer>();
        for (int i = 0; i < parts.length; i++) {
            String key = normalizeHeader(parts[i]);
            if (!key.isEmpty() && !map.containsKey(key)) {
                map.put(key, i);
            }
        }
        return map;
    }

    private String normalizeHeader(String value) {
        String normalized = safeTrim(value).toLowerCase(Locale.ROOT).replace("\uFEFF", "");
        normalized = normalized.replaceAll("[^a-z0-9]+", "_");
        while (normalized.startsWith("_")) {
            normalized = normalized.substring(1);
        }
        while (normalized.endsWith("_")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }

    private int findColumn(Map<String, Integer> header, String... names) {
        for (String name : names) {
            Integer index = header.get(name);
            if (index != null) {
                return index;
            }
        }
        return -1;
    }

    private String fieldAt(String[] parts, int index) {
        if (index < 0 || index >= parts.length) {
            return "";
        }
        return safeTrim(parts[index]);
    }

    private int parseCorrectAnswer(String raw) {
        if (raw == null) return -1;
        String v = raw.trim();
        if (v.isEmpty()) return -1;
        // Numeric 0-3
        if (v.matches("[0-3]")) {
            return Integer.parseInt(v);
        }
        // Letter A-D
        String upper = v.toUpperCase(Locale.ROOT);
        if (upper.equals("A")) return 0;
        if (upper.equals("B")) return 1;
        if (upper.equals("C")) return 2;
        if (upper.equals("D")) return 3;
        // Also allow "Option A" etc.
        if (upper.startsWith("A")) return 0;
        if (upper.startsWith("B")) return 1;
        if (upper.startsWith("C")) return 2;
        if (upper.startsWith("D")) return 3;
        return -1;
    }

    private String safeTrim(String s) {
        if (s == null) return "";
        String t = s.trim();
        // Remove surrounding quotes if present
        if (t.length() >= 2 && t.charAt(0) == '"' && t.charAt(t.length() - 1) == '"') {
            t = t.substring(1, t.length() - 1).trim();
        }
        return t;
    }
}


