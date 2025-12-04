package bankApplication.repository.repositoryImpl;

import bankApplication.domain.User;
import bankApplication.repository.UserRepository;

import java.sql.*;


public class UserRepositoryImpl implements UserRepository {

    private final Connection connection;

    public UserRepositoryImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void save(User user) throws SQLException {

        String sql = "insert into users (username, password) values (?,?)";
        PreparedStatement pr = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        pr.setString(1, user.getUsername());
        pr.setString(2, user.getPassword());
        pr.executeUpdate();
        ResultSet keys=pr.getGeneratedKeys();
        if (keys.next()){
            user.setId(keys.getInt(1));
        }
    }

    @Override
    public User findByUsername(String username) throws SQLException {
        String sql = "select * from users where username=?";
        PreparedStatement pr = connection.prepareStatement(sql);
        pr.setString(1, username);
        ResultSet rs = pr.executeQuery();
        if (rs.next()) {
            return new User(rs.getInt(1),
                            rs.getString(2),
                            rs.getString(3));
        }
        return null;
    }

    @Override
    public User findByPassword(String password) throws SQLException {
        String sql="select * from users where password=?";
        PreparedStatement pr = connection.prepareStatement(sql);
        pr.setString(1,password);
        ResultSet rs=pr.executeQuery();
        if(rs.next()){
            return new User(
                    rs.getInt(1),
                    rs.getString(2),
                    rs.getString(3)
            );
        }
        return null;

    }


}
