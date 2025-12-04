package bankApplication;

import bankApplication.app.App;
import bankApplication.util.ApplicationContext;

import java.sql.Connection;
import java.sql.SQLException;

public class Main {
    static void main() throws SQLException {


        Connection con = ApplicationContext.getConnection();
        App app = new App(con);
        app.start();


    }
}