package bankApplication.services;

import bankApplication.domain.User;

import bankApplication.repository.UserRepository;

import java.sql.SQLException;

public class AuthenticationService {
    private final UserRepository userRepo;

    public AuthenticationService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    public User register (String username, String password) throws SQLException {
        if(userRepo.findByUsername(username)!=null){
            throw new IllegalArgumentException("username already taken");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        userRepo.save(user);
        return user;
    }
    public User login (String username, String password) throws SQLException {
        User user = userRepo.findByUsername(username);
        if (user==null){
            return null;
        }
        if (user.getPassword().equals(password)){
            return user;
        }
        return null;
    }
}
