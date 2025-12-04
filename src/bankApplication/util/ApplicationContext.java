package bankApplication.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ApplicationContext extends ApplicationProperties {
    private static final ApplicationContext dbConnection = new ApplicationContext();
    private static Connection con;

    private ApplicationContext() {
    }

    public static Connection getConnection() throws SQLException{
        if (con==null){
            con=DriverManager.getConnection(URL,USERNAME,PASSWORD);
        }
        return con;
    }


}
