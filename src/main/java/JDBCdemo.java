import model.*;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JDBCdemo {

    public static int insertAuthor(String firstName, String secondName) throws SQLException {
        String sql = "INSERT INTO author (first_name, second_name) VALUES (?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, firstName);
            ps.setString(2, secondName);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    public static List<Author> findAllAuthors() throws SQLException {
        String sql = "SELECT author_id, first_name, second_name FROM author ORDER BY author_id";
        List<Author> authors = new ArrayList<>();
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                authors.add(new Author(
                        rs.getInt("author_id"),
                        rs.getString("first_name"),
                        rs.getString("second_name")
                ));
            }
        }
        return authors;
    }

    public static boolean updateAuthor(int id, String firstName, String secondName) throws SQLException {
        String sql = "UPDATE author SET first_name = ?, second_name = ? WHERE author_id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, firstName);
            ps.setString(2, secondName);
            ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean deleteAuthor(int id) throws SQLException {
        String sql = "DELETE FROM author WHERE author_id = ?";
        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

//Бизнес запросы
    public static void showTop3Works() throws SQLException {
        String sql = """
                SELECT w.name, a.second_name, w.safe_cost
                FROM work w
                JOIN author a ON w.author_id = a.author_id
                ORDER BY w.safe_cost DESC
                LIMIT 3
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.println("\n ТОП-3 САМЫХ ДОРОГИХ ПРОИЗВЕДЕНИЙ:");
            System.out.println("-".repeat(50));
            while (rs.next()) {
                System.out.printf("  %s (%s) — %d руб.%n",
                        rs.getString("name"),
                        rs.getString("second_name"),
                        rs.getInt("safe_cost"));
            }
        }
    }

    public static void showTopCollectors() throws SQLException {
        String sql = """
                SELECT c.collector_last_name, COALESCE(SUM(b.amount), 0) AS total_bets
                FROM collector c
                LEFT JOIN bet b ON c.collector_id = b.collector_id
                GROUP BY c.collector_id, c.collector_last_name
                ORDER BY total_bets DESC
                LIMIT 3
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.println("\n ТОП-3 КОЛЛЕКЦИОНЕРА ПО СУММЕ СТАВОК:");
            System.out.println("-".repeat(50));
            int i = 1;
            while (rs.next()) {
                System.out.printf("  %d. %s — %d руб.%n",
                        i++, rs.getString("collector_last_name"), rs.getInt("total_bets"));
            }
        }
    }

    public static void showProfitableAuctions() throws SQLException {
        String sql = """
                SELECT w.name, l.first_price, b.amount, (b.amount - l.first_price) AS profit
                FROM lot l
                JOIN work w ON l.work_id = w.work_id
                JOIN bet b ON l.winning_bet_id = b.bet_id
                WHERE b.amount > l.first_price
                ORDER BY profit DESC
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.println("\n АУКЦИОНЫ, ЗАВЕРШИВШИЕСЯ С ПРИБЫЛЬЮ:");
            System.out.println("-".repeat(60));
            while (rs.next()) {
                System.out.printf("  %s | Старт: %d | Продажа: %d | Прибыль: %d%n",
                        rs.getString("name"),
                        rs.getInt("first_price"),
                        rs.getInt("amount"),
                        rs.getInt("profit"));
            }
        }
    }

    public static void showWorksWithoutBets() throws SQLException {
        String sql = """
                SELECT w.name, a.second_name
                FROM work w
                JOIN author a ON w.author_id = a.author_id
                LEFT JOIN lot l ON w.work_id = l.work_id
                LEFT JOIN bet b ON l.lot_id = b.lot_id
                GROUP BY w.work_id, w.name, a.second_name
                HAVING COUNT(b.bet_id) = 0
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.println("\n ПРОИЗВЕДЕНИЯ БЕЗ СТАВОК:");
            System.out.println("-".repeat(40));
            while (rs.next()) {
                System.out.printf("  %s (%s)%n",
                        rs.getString("name"),
                        rs.getString("second_name"));
            }
        }
    }

    public static void showAuthorsWithTotalValue() throws SQLException {
        String sql = """
                SELECT a.second_name, COUNT(w.work_id) AS works_count, SUM(w.safe_cost) AS total_value
                FROM author a
                JOIN work w ON a.author_id = w.author_id
                GROUP BY a.author_id, a.second_name
                HAVING SUM(w.safe_cost) > 100000
                ORDER BY total_value DESC
                """;
        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.println("\n АВТОРЫ С ОБЩЕЙ СТОИМОСТЬЮ ПРОИЗВЕДЕНИЙ > 100 000 руб.:");
            System.out.println("-".repeat(60));
            while (rs.next()) {
                System.out.printf("  %s | Произведений: %d | Общая стоимость: %d%n",
                        rs.getString("second_name"),
                        rs.getInt("works_count"),
                        rs.getInt("total_value"));
            }
        }
    }

//    public static void insertDemoData() throws SQLException {
//
//        try (Connection conn = ConnectionManager.getConnection()) {
//            conn.setAutoCommit(false);
//            try (Statement stmt = conn.createStatement()) {
//                stmt.executeUpdate("DELETE FROM bet");
//                stmt.executeUpdate("DELETE FROM receipt");
//                stmt.executeUpdate("DELETE FROM lot");
//                stmt.executeUpdate("DELETE FROM work");
//                stmt.executeUpdate("DELETE FROM collector");
//                stmt.executeUpdate("DELETE FROM author");
//            }
//
//            try (PreparedStatement ps = conn.prepareStatement(
//                    "INSERT INTO author (first_name, second_name) VALUES (?, ?)")) {
//                ps.setString(1, "Иван"); ps.setString(2, "Иванов"); ps.executeUpdate();
//                ps.setString(1, "Пётр"); ps.setString(2, "Петров"); ps.executeUpdate();
//                ps.setString(1, "Мария"); ps.setString(2, "Сидорова"); ps.executeUpdate();
//            }
//
//            try (PreparedStatement ps = conn.prepareStatement(
//                    "INSERT INTO collector (collector_first_name, collector_last_name) VALUES (?, ?)")) {
//                ps.setString(1, "Алексей"); ps.setString(2, "Смирнов"); ps.executeUpdate();
//                ps.setString(1, "Елена"); ps.setString(2, "Кузнецова"); ps.executeUpdate();
//                ps.setString(1, "Дмитрий"); ps.setString(2, "Попов"); ps.executeUpdate();
//            }
//
//            int author1, author2, author3;
//            try (Statement stmt = conn.createStatement();
//                 ResultSet rs = stmt.executeQuery("SELECT author_id FROM author ORDER BY author_id")) {
//                rs.next(); author1 = rs.getInt(1);
//                rs.next(); author2 = rs.getInt(1);
//                rs.next(); author3 = rs.getInt(1);
//            }
//
//            int coll1, coll2, coll3;
//            try (Statement stmt = conn.createStatement();
//                 ResultSet rs = stmt.executeQuery("SELECT collector_id FROM collector ORDER BY collector_id")) {
//                rs.next(); coll1 = rs.getInt(1);
//                rs.next(); coll2 = rs.getInt(1);
//                rs.next(); coll3 = rs.getInt(1);
//            }
//
//            try (PreparedStatement ps = conn.prepareStatement(
//                    "INSERT INTO work (author_id, name, technique, length, width, height, safe_cost) VALUES (?, ?, ?, ?, ?, ?, ?)")) {
//                ps.setInt(1, author1); ps.setString(2, "Утро в лесу"); ps.setString(3, "масло");
//                ps.setBigDecimal(4, BigDecimal.valueOf(80.5)); ps.setBigDecimal(5, BigDecimal.valueOf(60.0));
//                ps.setBigDecimal(6, BigDecimal.valueOf(2.5)); ps.setInt(7, 150000); ps.executeUpdate();
//
//                ps.setInt(1, author1); ps.setString(2, "Зимний вечер"); ps.setString(3, "акварель");
//                ps.setBigDecimal(4, BigDecimal.valueOf(50.0)); ps.setBigDecimal(5, BigDecimal.valueOf(40.0));
//                ps.setBigDecimal(6, BigDecimal.valueOf(1.2)); ps.setInt(7, 75000); ps.executeUpdate();
//
//                ps.setInt(1, author2); ps.setString(2, "Морской пейзаж"); ps.setString(3, "масло");
//                ps.setBigDecimal(4, BigDecimal.valueOf(120.0)); ps.setBigDecimal(5, BigDecimal.valueOf(80.0));
//                ps.setBigDecimal(6, BigDecimal.valueOf(3.0)); ps.setInt(7, 250000); ps.executeUpdate();
//            }
//
//            int work1, work2, work3;
//            try (Statement stmt = conn.createStatement();
//                 ResultSet rs = stmt.executeQuery("SELECT work_id FROM work ORDER BY work_id")) {
//                rs.next(); work1 = rs.getInt(1);
//                rs.next(); work2 = rs.getInt(1);
//                rs.next(); work3 = rs.getInt(1);
//            }
//
//            try (PreparedStatement ps = conn.prepareStatement(
//                    "INSERT INTO lot (work_id, first_price) VALUES (?, ?)")) {
//                ps.setInt(1, work1); ps.setInt(2, 100000); ps.executeUpdate();
//                ps.setInt(1, work2); ps.setInt(2, 50000);  ps.executeUpdate();
//                ps.setInt(1, work3); ps.setInt(2, 200000); ps.executeUpdate();
//            }
//
//            int lot1, lot2, lot3;
//            try (Statement stmt = conn.createStatement();
//                 ResultSet rs = stmt.executeQuery("SELECT lot_id FROM lot ORDER BY lot_id")) {
//                rs.next(); lot1 = rs.getInt(1);
//                rs.next(); lot2 = rs.getInt(1);
//                rs.next(); lot3 = rs.getInt(1);
//            }
//
//            try (PreparedStatement ps = conn.prepareStatement(
//                    "INSERT INTO bet (amount, collector_id, lot_id, bet_time) VALUES (?, ?, ?, NOW())")) {
//                ps.setInt(1, 110000); ps.setInt(2, coll1); ps.setInt(3, lot1); ps.executeUpdate();
//                ps.setInt(1, 120000); ps.setInt(2, coll2); ps.setInt(3, lot1); ps.executeUpdate();
//                ps.setInt(1, 60000);  ps.setInt(2, coll1); ps.setInt(3, lot2); ps.executeUpdate();
//                ps.setInt(1, 210000); ps.setInt(2, coll3); ps.setInt(3, lot3); ps.executeUpdate();
//                ps.setInt(1, 230000); ps.setInt(2, coll2); ps.setInt(3, lot3); ps.executeUpdate();
//            }
//
//            int bet1, bet2, bet3, bet4, bet5;
//            try (Statement stmt = conn.createStatement();
//                 ResultSet rs = stmt.executeQuery("SELECT bet_id FROM bet ORDER BY bet_id")) {
//                rs.next(); bet1 = rs.getInt(1);
//                rs.next(); bet2 = rs.getInt(1);
//                rs.next(); bet3 = rs.getInt(1);
//                rs.next(); bet4 = rs.getInt(1);
//                rs.next(); bet5 = rs.getInt(1);
//            }
//
//            try (PreparedStatement ps = conn.prepareStatement(
//                    "UPDATE lot SET winning_bet_id = ? WHERE lot_id = ?")) {
//                ps.setInt(1, bet2); ps.setInt(2, lot1); ps.executeUpdate(); // lot1 → bet2
//                ps.setInt(1, bet5); ps.setInt(2, lot3); ps.executeUpdate(); // lot3 → bet5
//            }
//
//            try (PreparedStatement ps = conn.prepareStatement(
//                    "INSERT INTO receipt (work_id, sender_id, recipient_id, package_date, send_place, recipient_place) VALUES (?, ?, ?, NOW(), ?, ?)")) {
//                ps.setInt(1, work1); ps.setInt(2, coll1); ps.setInt(3, coll2);
//                ps.setString(4, "Москва"); ps.setString(5, "Санкт-Петербург"); ps.executeUpdate();
//
//                ps.setInt(1, work3); ps.setInt(2, coll3); ps.setInt(3, coll2);
//                ps.setString(4, "Казань"); ps.setString(5, "Москва"); ps.executeUpdate();
//            }
//
//            conn.commit();
//        }
//    }


    public static void main(String[] args) {
        System.out.println("АУКЦИОННАЯ СИСТЕМА (JDBC)");

        try {
//            insertDemoData();
            System.out.println(" Все авторы (READ):");
            List<Author> authors = findAllAuthors();
            for (Author a : authors) {
                System.out.println("   " + a);
            }

            System.out.println(" Добавляем нового автора (CREATE)");
            int newId = insertAuthor("Сергей", "Есенин");
            System.out.println(" Добавлен с ID: " + newId);

            System.out.println(" Обновляем автора (UPDATE)");
            updateAuthor(newId, "Сергей", "Есенин-Обновлённый");


            System.out.println(" Удаляем автора (DELETE)");
            deleteAuthor(newId);

            System.out.println("\n БИЗНЕС-ЗАПРОСЫ");

            showTop3Works();
            showTopCollectors();
            showProfitableAuctions();
            showWorksWithoutBets();
            showAuthorsWithTotalValue();


        } catch (SQLException e) {
            System.err.println("❌ Ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }
}