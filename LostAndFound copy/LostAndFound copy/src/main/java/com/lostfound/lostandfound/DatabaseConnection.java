/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


/** *
 * @author rekad
 */
package com.lostfound.lostandfound;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {



    private static final String CONFIG_FILE = "C:/Users/shaden/Downloads/Telegram Desktop/LostAndFound/LostAndFound copy/db.properties";

// private constructor: nobody needs to create an object of this class
    private DatabaseConnection() { }

    public static Connection getConnection() throws SQLException {
        Properties props = new Properties();

        // 1) read the settings from db.properties
        try (InputStream in = new FileInputStream(CONFIG_FILE)) {
            props.load(in);
        } catch (IOException e) {
          String path = new java.io.File(CONFIG_FILE).getAbsolutePath();
          throw new SQLException("Could not find the settings file at: " + path
            + "\nMake sure it is named exactly db.properties (not db.properties.txt)"
            + " and is in the main project folder, next to pom.xml.", e);
}

        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String password = props.getProperty("db.password");

        // 2) open and return a connection to MySQL
        return DriverManager.getConnection(url, user, password);
    }
}


