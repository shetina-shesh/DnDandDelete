import com.codeborne.selenide.Configuration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;

public class DeleteElementTest {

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
    void deleteGoodFromCart() {
        String productName = "DeleteTest" + java.util.UUID.randomUUID();
        String productPrice = "55.55";

        createProduct(productName, productPrice);

        $x(productCardXpath(productName)
                + "//button[@data-action='add-to-cart']")
                .shouldBe(visible, enabled)
                .click();

        $x("//*[@id='open-cart-btn']")
                .shouldBe(visible, enabled)
                .click();

        $x("//*[@id='cartModal']")
                .shouldBe(visible);

        $x(cartItemXpath(productName))
                .shouldBe(visible)
                .shouldHave(text(productName))
                .shouldHave(text(productPrice + " ₽"));

        $x(cartItemXpath(productName)
                + "//button[@data-action='remove']")
                .shouldBe(visible, enabled)
                .click();

        $x(cartItemXpath(productName))
                .shouldNot(exist);

        $x("//*[@id='empty-cart']")
                .shouldBe(visible)
                .shouldHave(text("Пусто"));

        $x("//*[@id='cart-count']")
                .shouldHave(text("0"));
    }

    @AfterEach
    void tearDown() {
        closeWebDriver();
    }
}
