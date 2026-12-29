
package com.automation;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.assertions.PlaywrightAssertions;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class AppTest {

    private Playwright playwright;
    private Browser browser;
    private BrowserContext context;
    private Page page;

    @BeforeEach
    void setUp() {

        playwright = Playwright.create();

        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions()
                        .setHeadless(false)
                        .setSlowMo(2000)
        );

        context = browser.newContext();

        page = context.newPage();

        page.navigate("https://www.saucedemo.com/");
    }

    @Order(1)
    @Test
    void loginUsingCssAndXPath() {

        page.locator("#user-name")
                .fill("standard_user");

        page.locator("//input[@id='password']")
                .fill("secret_sauce");

        page.locator("#login-button")
                .click();

        PlaywrightAssertions
                .assertThat(page.locator(".title"))
                .hasText("Products");

        assertEquals(
                "https://www.saucedemo.com/inventory.html",
                page.url()
        );

        page.waitForTimeout(3000);
    }

    @Order(3)
    @Test
    void addProductToShoppingCart() {

        // Login
        page.locator("#user-name")
                .fill("standard_user");

        page.locator("#password")
                .fill("secret_sauce");

        page.locator("#login-button")
                .click();

        // Add product to cart
        page.locator("#add-to-cart-sauce-labs-backpack")
                .click();

        // Verify cart badge
        PlaywrightAssertions
                .assertThat(page.locator(".shopping_cart_badge"))
                .hasText("1");

        // Open shopping cart
        page.locator(".shopping_cart_link")
                .click();

        // Verify cart items count
        PlaywrightAssertions
                .assertThat(page.locator(".cart_item"))
                .hasCount(1);

        // Verify product name
        PlaywrightAssertions
                .assertThat(page.locator(".inventory_item_name"))
                .hasText("Sauce Labs Backpack");

        page.waitForTimeout(3000);
    }

    @Order(2)
    @Test

public void invalidLoginShowsError() {

    page.locator("#user-name")
            .fill("standard_user");

    page.locator("#password")
            .fill("wrong_password");

    page.locator("#login-button")
            .click();

    Locator error =
            page.locator("div.error-message-container.error");

    // Verify error is visible
    PlaywrightAssertions.assertThat(error)
            .isVisible();

    // Verify error message
    PlaywrightAssertions.assertThat(error)
            .containsText(
                "Epic sadface: Username and password do not match any user in this service"
            );

    // Verify URL
    PlaywrightAssertions.assertThat(page)
            .hasURL("https://www.saucedemo.com/");
}

    @AfterEach
    void tearDown() {

        if (context != null) {
            context.close();
        }

        if (browser != null) {
            browser.close();
        }

        if (playwright != null) {
            playwright.close();
        }
    }
}
