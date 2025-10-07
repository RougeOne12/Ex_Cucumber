package org.example.utils;

import io.qameta.allure.Allure;
import org.example.model.FoodProduct;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DBUtils {
    private static final String TABLE_NAME = "FOOD";

    private Connection connection;

    public DBUtils(Connection connection) {
        if (connection == null) {
            throw new IllegalArgumentException("Connection cannot be null");
        }
        this.connection = connection;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection("jdbc:h2:tcp://localhost:9092/mem:testdb", "user", "pass");
    }

    public void addFoodProduct(String name, String type, boolean exotic) throws SQLException {
        String sql = "INSERT INTO " + TABLE_NAME + " (FOOD_NAME, FOOD_TYPE, FOOD_EXOTIC) VALUES (?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setString(2, type);
            statement.setBoolean(3, exotic);
            int affectedRows = statement.executeUpdate();
            Allure.addAttachment("Добавление товара",
                    "text/plain",
                    "Добавлен товар: " + name + ", тип: " + type + ", экзотический: " + exotic + "\nЗатронуто строк: " + affectedRows);
        }
    }

    public void deleteFoodProduct(String name) throws SQLException {
        String sql = "DELETE FROM " + TABLE_NAME + " WHERE FOOD_NAME = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            int affectedRows = statement.executeUpdate();
            Allure.addAttachment("Удаление товара",
                    "text/plain",
                    "Удален товар: " + name + "\nЗатронуто строк: " + affectedRows);
        }
    }

    public List<FoodProduct> getProductByName(String name) throws SQLException {
        String sql = "SELECT FOOD_ID, FOOD_NAME, FOOD_TYPE, FOOD_EXOTIC FROM " + TABLE_NAME + " WHERE FOOD_NAME = ?";
        List<FoodProduct> products = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                FoodProduct product = new FoodProduct(
                        resultSet.getLong("FOOD_ID"),
                        resultSet.getString("FOOD_NAME"),
                        resultSet.getString("FOOD_TYPE"),
                        resultSet.getBoolean("FOOD_EXOTIC")
                );
                products.add(product);
            }
        }

        Allure.addAttachment("Поиск товара",
                "text/plain",
                "Найдено товаров с именем '" + name + "': " + products.size());

        return products;
    }

    public static void cleanUpTestData(Connection connection) throws SQLException {
        // Очистка тестовых данных
        String[] testProducts = {"Личи", "Огурец", "Маракуя", "Томат", "Кокос", "Свекла"};
        String sql = "DELETE FROM " + TABLE_NAME + " WHERE FOOD_NAME = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (String product : testProducts) {
                statement.setString(1, product);
                statement.executeUpdate();
            }
        }

        Allure.step("Очистка тестовых данных завершена");
    }
}
