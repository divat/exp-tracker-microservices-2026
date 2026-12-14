package com.expensetracker.app.domain;


public class ProcessUsers {

    public static void main(String[] args) {
        UserProcessor userProcessor = new UserProcessor(new GuestUserManagement());
        //ProcessUsers users = new ProcessUsers(new AppUserManagement());
        userProcessor.processUser("Guest user");

        //Connect to Db
        DatabaseProcessor databaseProcessor = new DatabaseProcessor(new SQLDatabase());
        databaseProcessor.connectToDb();
        
    }


}

class DatabaseProcessor {
    private Database db;

    public DatabaseProcessor(Database db) {
        this.db = db;
    }

    public void connectToDb() {
        db.connect();
    }
}

class UserProcessor {

    private AbstractUserManagement userManagement;

    public UserProcessor(AbstractUserManagement userManagement) {
        this.userManagement = userManagement;
    }

    public void processUser(String userType) {
        userManagement.processDifferentUserTypes(userType);
    }

}

//Liskov example
class GuestUserManagement extends AbstractUserManagement {

    @Override 
    void processDifferentUserTypes(String userType) {
        System.out.println("Guest user management :: " +userType);
    }

}

class AppUserManagement extends AbstractUserManagement implements  AuthenticateUser {

    @Override 
    void processDifferentUserTypes(String userType) {
        System.out.println("App user management :: " +userType);
    }

    @Override
    public void authenticate(String userName, String password) {
        System.out.println("Valid user");
    }

}

class AdminUserManagement extends AbstractUserManagement implements AuthenticateUser {

    @Override 
    void processDifferentUserTypes(String userType) {
        System.out.println("Admin user management :: " +userType);
    }

    @Override
    public void authenticate(String userName, String password) {
       System.out.println("Valid user");
    }

}

abstract class AbstractUserManagement {
    abstract void processDifferentUserTypes(String userType);
}

//Interface segregation principle
interface AuthenticateUser {
    
    void authenticate(String userName, String password);
}

//Dependency inversion principle
interface Database {
    void connect();
}


class SQLDatabase implements  Database {

    @Override
    public void connect() {
        System.out.println("SQL database connection established....");
    }
    
}

class NoSQLDatabase implements  Database {

    @Override
    public void connect() {
        System.out.println("NoSQL database connection established....");
    }
    
}
