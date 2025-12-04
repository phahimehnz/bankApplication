package bankApplication.repository;

import bankApplication.domain.User;

import java.sql.SQLException;

public interface UserRepository {
    void save(User user) throws SQLException;
    User findByUsername(String username) throws SQLException;
    User findByPassword(String password) throws SQLException;
}
