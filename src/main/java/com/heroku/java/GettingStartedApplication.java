package com.heroku.java;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Map;

@SpringBootApplication
@Controller
public class GettingStartedApplication {
    private final DataSource dataSource;

    @Autowired
    public GettingStartedApplication(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    // Name printed to the deploy logs
    private static final String STUDENT_NAME = "Calvin Arnold";

    private static String getRandomString() {
        final var letters = "abcdefghijklmnopqrstuvwxyz";
        final var random = new SecureRandom();
        final var sb = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            sb.append(letters.charAt(random.nextInt(letters.length())));
        }
        return sb.toString();
    }

    private void insertRow(Connection connection, String value) throws SQLException {
        try (var statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS table_timestamp_and_random_string (tick timestamp, random_string varchar(50))");
        }
        try (var ps = connection.prepareStatement("INSERT INTO table_timestamp_and_random_string VALUES (now(), ?)")) {
            ps.setString(1, value);
            ps.executeUpdate();
        }
    }

    @GetMapping("/database")
    String database(Map<String, Object> model) throws SQLException {
        System.out.println("Print statement inside the GettingStartedApplication.database() method. " + STUDENT_NAME);
        try (Connection connection = dataSource.getConnection()) {
            final var randomString = getRandomString();
            System.out.println("generatedString=" + randomString);
            insertRow(connection, randomString);
            final var output = new ArrayList<String>();
            try (var statement = connection.createStatement();
                 var resultSet = statement.executeQuery("SELECT tick, random_string FROM table_timestamp_and_random_string ORDER BY tick DESC")) {
                while (resultSet.next()) {
                    output.add("Read from DB: " + resultSet.getTimestamp("tick") + " " + resultSet.getString("random_string"));
                }
            }
            model.put("records", output);
            return "database";
        }
    }

    // Extra credit: HTML form whose input is stored in the random_string column
    @GetMapping("/dbinput")
    String dbInputForm() {
        return "dbinput";
    }

    @PostMapping("/dbinput")
    String dbInputSubmit(@RequestParam("userString") String userString) throws SQLException {
        final var value = userString.length() > 50 ? userString.substring(0, 50) : userString;
        try (Connection connection = dataSource.getConnection()) {
            insertRow(connection, value);
        }
        return "redirect:/database";
    }
    public static void main(String[] args) {
        SpringApplication.run(GettingStartedApplication.class, args);
    }
}
