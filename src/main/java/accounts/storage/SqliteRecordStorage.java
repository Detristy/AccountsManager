package accounts.storage;

import accounts.model.RecordType;
import accounts.model.Record;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class SqliteRecordStorage implements RecordRepository {
    private final String jdbcUrl;

    public SqliteRecordStorage(String path) {
        this.jdbcUrl = "jdbc:sqlite:" + path;
        initDatabase(Paths.get(path));
    }

    private void initDatabase(Path dbPath){
        try {
            if (dbPath.getParent() != null){
                Files.createDirectories(dbPath.getParent());
            }
            String sql =
                    """
                    CREATE TABLE IF NOT EXISTS records (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        name TEXT NOT NULL,
                        price TEXT NOT NULL,
                        type TEXT NOT NULL,
                        date TEXT NOT NULL,
                        remark TEXT
                    )
                    """;
            try (Connection connection = DriverManager.getConnection(jdbcUrl); Statement statement = connection.createStatement()){
                statement.execute(sql);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
        catch (IOException e) {
            System.out.println("Failed to init database: " + e.getMessage());
        }
    }

    @Override
    public ArrayList<Record> loadRecords(){
        ArrayList<Record> records = new ArrayList<>();
        String sql = "SELECT id, name, price, type, date, remark FROM records ORDER BY id ASC";

        try (Connection connection = DriverManager.getConnection(jdbcUrl); PreparedStatement statement = connection.prepareStatement(sql); ResultSet resSet = statement.executeQuery()){
            while (resSet.next()){
                String name = resSet.getString("name");
                BigDecimal price = new BigDecimal(resSet.getString("price"));
                RecordType type = RecordType.valueOf(resSet.getString("type"));
                LocalDate date = LocalDate.parse(resSet.getString("date"));
                String remark = resSet.getString("remark");
                records.add(new Record(name,price,type,remark,date));
            }
        }
        catch (SQLException e) {
            System.out.println("Failed to load records: " + e.getMessage());
        }

        return records;
    }

    @Override
    public boolean saveRecords(ArrayList<Record> records){
        String deleteSql = "DELETE FROM records";
        String insertSql = "INSERT INTO records (name, price, type, date, remark) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DriverManager.getConnection(jdbcUrl)) {
            connection.setAutoCommit(false);
            try (Statement deleteStatement = connection.createStatement(); PreparedStatement insertPs = connection.prepareStatement(insertSql)){
                deleteStatement.executeUpdate(deleteSql);

                for (Record record : records){
                    insertPs.setString(1,record.getName());
                    insertPs.setString(2,record.getPrice().toPlainString());
                    insertPs.setString(3,record.getType().name());
                    insertPs.setString(4,record.getDate().toString());
                    insertPs.setString(5,record.getRemark());
                    insertPs.executeUpdate();
                }

                connection.commit();
                return true;
            }
            catch (SQLException e){
                connection.rollback();
                System.out.println("Failed to save records: " + e.getMessage());
                return false;
            }
        }
        catch (SQLException e){
            System.out.println("Failed to save records: " + e.getMessage());
            return false;
        }
    }
}
