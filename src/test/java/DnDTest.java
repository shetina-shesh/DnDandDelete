import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.DragAndDropOptions;
import com.codeborne.selenide.SelenideElement;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;

public class DnDTest {

    private static final String BASE_URL = "http://localhost:8080";

    private static final String USERNAME =
            System.getenv("USERNAME");

    private static final String PASSWORD =
            System.getenv("PASSWORD");

    @BeforeEach
    void setup() {
        Configuration.browser = "chrome";
        Configuration.timeout = 10000;

        open(BASE_URL + "/admin");

        if ($x("//*[@id='username']").exists()) {
            login(USERNAME, PASSWORD);
        }

        $x("//*[@id='tbody']").shouldBe(visible);

        open(BASE_URL);

        $x("//*[@id='products-list']").shouldBe(visible);
    }

    private void login(String username, String password) {
        $x("//*[@id='username']")
                .shouldBe(visible)
                .setValue(username);

        $x("//*[@id='password']")
                .shouldBe(visible)
                .setValue(password);

        $x("//button[@type='submit']")
                .shouldBe(visible, enabled)
                .click();
    }

    private void createProduct(String name, String price) {
        open(BASE_URL + "/admin");

        $x("//*[@id='n-name']")
                .shouldBe(visible)
                .setValue(name);

        $x("//*[@id='n-price']")
                .shouldBe(visible)
                .setValue(price);

        $x("//*[@id='add-btn']")
                .shouldBe(visible, enabled)
                .click();

        $x("//a[normalize-space()='Вернуться на сайт']")
                .shouldBe(visible)
                .click();

        $x(productCardXpath(name))
                .shouldBe(visible);
    }
    private String productCardXpath(String name) {
        return "//div[@class='product-card' and @data-name='"
                + name + "']";
    }
    private String cartItemXpath(String name) {
        return "//div[@id='cart-items']/div[@class='cart-item']"
                + "[.//b[normalize-space()='" + name + "']]";
    }

    @Test
    void simpleDnD() {
        String productName = "DnDTest" + UUID.randomUUID();
        String productPrice = "67.13";

        createProduct(productName, productPrice);

        SelenideElement productCart = $x(productCardXpath(productName));

        SelenideElement cartButton = $x("//*[@id='open-cart-btn']");

        productCart.dragAndDrop(DragAndDropOptions.to(cartButton));

        $x("//*[@id='open-cart-btn']")
                .shouldBe(visible)
                .click();

        $x("//*[@id='cartModal']").shouldBe(visible);

        $x(cartItemXpath(productName))
                .shouldBe(
                        visible,
                        text(productName),
                        text(productPrice + " ₽")
                );

    }

    @AfterEach
    void tearDown() {
        closeWebDriver();
    }

}
