package messenger.db;

import messenger.exception.UsernameTakenException;
import messenger.model.User;

import java.sql.*;

public class UserDao {
    private Database db;

    public UserDao(Database db) {
        this.db = db;
    }

    public User register(String username, String password) throws SQLException, UsernameTakenException{
        String sql="INSERT INTO users (username,password) VALUES (?,?)";
        try(Connection conn= db.getConnection();
            PreparedStatement preparedStatement=conn.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)) {
            preparedStatement.setString(1, username);
            preparedStatement.setString(2, password);
            preparedStatement.executeUpdate();

            try (ResultSet keys = preparedStatement.getGeneratedKeys()) {
                if (keys.next()) {
                    return findById(keys.getInt(1));
                }
            }
            throw new SQLException("Creating user failed, no ID obtained");
        }catch (SQLIntegrityConstraintViolationException e){
            throw new UsernameTakenException(username);
        }
    }
    public User findByUsername(String username) throws SQLException{
        String sql="Select id, username, password, created_at FROM users WHERE username=?";
        try(Connection conn= db.getConnection();
        PreparedStatement preparedStatement= conn.prepareStatement(sql)){
            preparedStatement.setString(1,username);
            try(ResultSet rs=preparedStatement.executeQuery()){
                if(rs.next()){
                    return new User(rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getTimestamp("created_at").toLocalDateTime());
                }
            }
        }return null;
    }
    public User findById(int id) throws SQLException{
        String sql="Select id, username, password, created_at FROM users WHERE id=?";
        try(Connection conn= db.getConnection();
            PreparedStatement preparedStatement= conn.prepareStatement(sql)){
            preparedStatement.setInt(1,id);
            try(ResultSet rs=preparedStatement.executeQuery()){
                if(rs.next()){
                    return new User(rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getTimestamp("created_at").toLocalDateTime());
                }
            }
        }return null;
    }
    public User checkLogin(String username,String password) throws SQLException{
        User user=findByUsername(username);
        if(user!=null && user.getPassword().equals(password)){
            return user;
        }
        return null;
    }


}
