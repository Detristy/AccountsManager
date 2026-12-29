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
import java.util.Collection;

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
    public boolean supportsRowOperations(){
        return true;
    }

    @Override
    public boolean insertRecord(Record record){
        String insertSql = "INSERT INTO records (name, price, type, date, remark) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = DriverManager.getConnection(jdbcUrl); PreparedStatement  insertPs = connection.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)){
            insertPs.setString(1,record.getName());
            insertPs.setString(2,record.getPrice().toPlainString());
            insertPs.setString(3,record.getType().name());
            insertPs.setString(4,record.getDate().toString());
            insertPs.setString(5,record.getRemark());

            int rows = insertPs.executeUpdate();
            if (rows == 0){
                return false;
            }
            try (ResultSet keys = insertPs.getGeneratedKeys()){
                if (keys.next()){
                    record.setId(keys.getInt(1));
                }
            }
            return true;
        }
        catch (SQLException e) {
            System.out.println("Failed to insert record: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean updateRecord(Record record){
        if (record == null || record.getId() == null){
            return false;
        }
        String updateSql = "UPDATE records SET name = ? , price = ?, type = ?, date = ?, remark = ? WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(jdbcUrl); PreparedStatement updatePs = connection.prepareStatement(updateSql)){
            updatePs.setString(1,record.getName());
            updatePs.setString(2,record.getPrice().toPlainString());
            updatePs.setString(3,record.getType().name());
            updatePs.setString(4,record.getDate().toString());
            updatePs.setString(5,record.getRemark());

            updatePs.setInt(6,record.getId());

            return (updatePs.executeUpdate() == 1);
        }
        catch (SQLException e) {
            System.out.println("Failed to update record: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteRecord(Record record){
        if (record == null || record.getId() == null){
            return false;
        }
        String deleteSql = "DELETE FROM records WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(jdbcUrl); PreparedStatement deletePs = connection.prepareStatement(deleteSql)){
             deletePs.setInt(1,record.getId());
             return (deletePs.executeUpdate() == 1);
        }
        catch (SQLException e) {
            System.out.println("Failed to delete record: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteRecord(Collection<Record> targets){
        if (targets == null || targets.isEmpty()){
            return true;
        }
        String deleteSql = "DELETE FROM records WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(jdbcUrl)){
             connection.setAutoCommit(false);
             try(PreparedStatement deletePs = connection.prepareStatement(deleteSql)){
                 for (Record record : targets){
                     if (record.getId() == null){
                         continue;
                     }
                     deletePs.setInt(1, record.getId());
                     deletePs.executeUpdate();
                 }
                 connection.commit();
                 return true;
             }
             catch (SQLException e) {
                 connection.rollback();
                 System.out.println("Failed to delete records: " + e.getMessage());
                 return false;
            }
        }
        catch (SQLException e) {
            System.out.println("Failed to delete records: " + e.getMessage());
            return false;
        }
    }

    @Override
    public ArrayList<Record> loadRecords(){
        ArrayList<Record> records = new ArrayList<>();
        String sql = "SELECT id, name, price, type, date, remark FROM records ORDER BY id ASC";

        try (Connection connection = DriverManager.getConnection(jdbcUrl); PreparedStatement statement = connection.prepareStatement(sql); ResultSet resSet = statement.executeQuery()){
            while (resSet.next()){
                Integer id = resSet.getInt("id");
                String name = resSet.getString("name");
                BigDecimal price = new BigDecimal(resSet.getString("price"));
                RecordType type = RecordType.valueOf(resSet.getString("type"));
                LocalDate date = LocalDate.parse(resSet.getString("date"));
                String remark = resSet.getString("remark");

                Record record = new Record(name,price,type,remark,date);
                record.setId(id);
                records.add(record);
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
