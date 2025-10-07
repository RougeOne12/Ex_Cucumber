package org.example.hooks;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.qameta.allure.Allure;
import org.example.utils.DBUtils;

import java.sql.Connection;
import java.sql.SQLException;

public class Hooks {

    private Connection connection;

    @Before
    public void beforeScenario(Scenario scenario) {
        Allure.step("Начало сценария: " + scenario.getName());
    }

    @After
    public void afterScenario(Scenario scenario) {
        try {
            // Очистка тестовых данных после каждого сценария
            if (connection != null && !connection.isClosed()) {
                DBUtils.cleanUpTestData(connection);
                connection.close();
            }
        } catch (SQLException e) {
            Allure.step("Ошибка при очистке данных: " + e.getMessage());
        }

        if (scenario.isFailed()) {
            Allure.step("Сценарий завершился неудачно: " + scenario.getName());
        } else {
            Allure.step("Сценарий успешно завершен: " + scenario.getName());
        }
    }
}