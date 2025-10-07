package org.example.stepdefs;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.And;
import io.qameta.allure.Allure;
import org.example.utils.DBUtils;
import org.example.model.FoodProduct;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class FoodProductSteps {

    private Connection connection;
    private DBUtils dbUtils;
    private String lastProductName;
    private Exception lastException;

    @Given("установлено соединение с базой данных")
    public void установлено_соединение_с_базой_данных() throws SQLException {
        connection = DBUtils.getConnection();
        dbUtils = new DBUtils(connection);
        Allure.step("Установлено соединение с БД H2");
    }

    @When("я добавляю новый товар с параметрами:")
    public void я_добавляю_новый_товар_с_параметрами(io.cucumber.datatable.DataTable dataTable) {
        try {
            List<Map<String, String>> data = dataTable.asMaps(String.class, String.class);
            Map<String, String> params = data.get(0);

            String name = params.get("Наименование");
            String type = params.get("Тип");
            boolean exotic = Boolean.parseBoolean(params.get("Экзотический"));

            Allure.step("Добавление товара: " + name + ", тип: " + type + ", экзотический: " + exotic);

            dbUtils.addFoodProduct(name, type, exotic);
            lastProductName = name;

        } catch (SQLException e) {
            lastException = e;
            Allure.step("Ошибка при добавлении товара: " + e.getMessage());
        }
    }

    @When("я пытаюсь добавить товар с пустым именем")
    public void я_пытаюсь_добавить_товар_с_пустым_именем() {
        try {
            dbUtils.addFoodProduct("", "Фрукт", true);
        } catch (Exception e) {
            lastException = e;
            Allure.step("Получена ожидаемая ошибка: " + e.getMessage());
        }
    }

    @When("я удаляю товар {string}")
    public void я_удаляю_товар(String productName) throws SQLException {
        Allure.step("Удаление товара: " + productName);
        dbUtils.deleteFoodProduct(productName);
        lastProductName = productName;
    }

    @Then("товар {string} должен присутствовать в базе данных")
    public void товар_должен_присутствовать_в_базе_данных(String productName) throws SQLException {
        Allure.step("Проверка наличия товара: " + productName);
        List<FoodProduct> products = dbUtils.getProductByName(productName);
        assertFalse(products.isEmpty(), "Товар " + productName + " должен присутствовать в БД");
        assertEquals(1, products.size(), "Должен быть ровно один товар с именем " + productName);
    }

    @Then("товар {string} должен отсутствовать в базе данных")
    public void товар_должен_отсутствовать_в_базе_данных(String productName) throws SQLException {
        Allure.step("Проверка отсутствия товара: " + productName);
        List<FoodProduct> products = dbUtils.getProductByName(productName);
        assertTrue(products.isEmpty(), "Товар " + productName + " должен отсутствовать в БД");
    }

    @And("параметры товара {string} должны быть:")
    public void параметры_товара_должны_быть(String productName, io.cucumber.datatable.DataTable dataTable) throws SQLException {
        List<Map<String, String>> data = dataTable.asMaps(String.class, String.class);
        Map<String, String> expectedParams = data.get(0);

        Allure.step("Проверка параметров товара: " + productName);

        List<FoodProduct> products = dbUtils.getProductByName(productName);

        assertEquals(1, products.size(), "Товар должен существовать");

        FoodProduct product = products.get(0);

        assertEquals(expectedParams.get("Тип"), product.getType(),
                "Тип товара должен соответствовать ожидаемому");

        boolean expectedExotic = Boolean.parseBoolean(expectedParams.get("Экзотический"));
        assertEquals(expectedExotic, product.isExotic(),
                "Параметр экзотичности должен соответствовать ожидаемому");
    }

    @Then("должно отображаться сообщение об ошибке")
    public void должно_отображаться_сообщение_об_ошибке() {
        assertNotNull(lastException, "Должна была возникнуть ошибка");
        Allure.step("Подтверждена ошибка: " + lastException.getMessage());
    }
}