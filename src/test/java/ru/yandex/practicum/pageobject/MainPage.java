package ru.yandex.practicum.pageobject;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class MainPage {

    public static final String URL = "https://qa-scooter.education-services.ru";

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Кнопка «Заказать» в шапке страницы
    private final By orderButtonHeader = By.xpath("(//button[text()='Заказать'])[1]");

    // Кнопка «Заказать» в нижней части главной страницы
    private final By orderButtonFooter = By.xpath("(//button[text()='Заказать'])[last()]");

    // Раздел «Вопросы о важном»
    private final By faqSection = By.className("accordion");

    // Заголовок и панель с ответом в аккордеоне (по индексу)
    private static final String ACCORDION_HEADING_ID_TEMPLATE = "accordion__heading-%d";
    private static final String ACCORDION_PANEL_ID_TEMPLATE = "accordion__panel-%d";

    public MainPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void open() {
        driver.get(URL);
    }

    public void clickOrderButtonInHeader() {
        wait.until(ExpectedConditions.elementToBeClickable(orderButtonHeader)).click();
    }

    public void clickOrderButtonInFooter() {
        WebElement footerButton = wait.until(ExpectedConditions.presenceOfElementLocated(orderButtonFooter));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", footerButton);
        wait.until(ExpectedConditions.elementToBeClickable(footerButton)).click();
    }

    public void clickHeading(int index) {
        By heading = By.id(String.format(ACCORDION_HEADING_ID_TEMPLATE, index));
        WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(heading));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
        wait.until(ExpectedConditions.elementToBeClickable(element)).click();
        wait.until(driver -> !getPanelText(index).isBlank());
    }

    public String getPanelText(int index) {
        return driver.findElement(By.id(String.format(ACCORDION_PANEL_ID_TEMPLATE, index))).getText();
    }

    public boolean isFaqSectionDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(faqSection)).isDisplayed();
    }
}
