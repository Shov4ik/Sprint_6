package ru.yandex.practicum.pageobject;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class OrderPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    // Поле «Имя»
    private final By nameInput = By.xpath("//input[@placeholder='* Имя']");

    // Поле «Фамилия»
    private final By surnameInput = By.xpath("//input[@placeholder='* Фамилия']");

    // Поле «Адрес»
    private final By addressInput = By.xpath("//input[@placeholder='* Адрес: куда привезти заказ']");

    // Поле «Станция метро»
    private final By metroInput = By.xpath("//input[@placeholder='* Станция метро']");

    // Пункт списка станций метро
    private final By metroStationOption = By.xpath("//div[@class='Order_Text__2broi']");

    // Поле «Телефон»
    private final By phoneInput = By.xpath("//input[@placeholder='* Телефон: на него позвонит курьер']");

    // Кнопка «Далее»
    private final By nextButton = By.xpath("//button[text()='Далее']");

    // Поле «Когда привезти самокат»
    private final By deliveryDateInput = By.xpath("//input[@placeholder='* Когда привезти самокат']");

    // Выпадающий список «Срок аренды»
    private final By rentalPeriodDropdown = By.xpath("//div[contains(@class,'Dropdown-control')]");

    // Чекбокс цвета «чёрный практикум»
    private final By blackColorCheckbox = By.id("black");

    // Чекбокс цвета «серый плесень»
    private final By greyColorCheckbox = By.id("grey");

    // Поле «Комментарий для курьера»
    private final By commentInput = By.xpath("//input[@placeholder='Комментарий для курьера']");

    // Кнопка «Заказать» на втором шаге
    private final By orderButton = By.xpath("//div[contains(@class,'Order_Buttons')]//button[text()='Заказать']");

    // Кнопка «Да» во всплывающем окне подтверждения
    private final By confirmYesButton = By.xpath("//button[text()='Да']");

    // Календарь выбора даты
    private final By datePicker = By.cssSelector(".react-datepicker");

    // Окно подтверждения заказа
    private final By confirmOrderModal = By.xpath("//*[contains(text(),'Хотите оформить заказ')]");

    // Модальное окно после оформления заказа
    private final By orderModal = By.xpath("//div[contains(@class,'Order_Modal')]");

    // Текст об успешном оформлении заказа

    private final By orderSuccessText = By.xpath("//*[contains(text(),'Заказ оформлен')]");

    public OrderPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public void fillFirstStep(String name, String surname, String address, String metroSearch, String phone) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(nameInput)).sendKeys(name);
        driver.findElement(surnameInput).sendKeys(surname);
        driver.findElement(addressInput).sendKeys(address);

        WebElement metro = driver.findElement(metroInput);
        metro.click();
        metro.sendKeys(metroSearch);
        wait.until(ExpectedConditions.visibilityOfElementLocated(metroStationOption));
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[@class='Order_Text__2broi' and text()='" + metroSearch + "']"))).click();

        driver.findElement(phoneInput).sendKeys(phone);
    }

    public void clickNext() {
        wait.until(ExpectedConditions.elementToBeClickable(nextButton)).click();
    }

    public void fillSecondStep(String deliveryDate, String rentalPeriod, String color, String comment) {
        selectDeliveryDate(deliveryDate);

        WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(rentalPeriodDropdown));
        dropdown.click();
        WebElement periodOption = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[contains(@class,'Dropdown-option') and text()='" + rentalPeriod + "']")));
        periodOption.click();

        selectColor(color);

        if (comment != null && !comment.isBlank()) {
            driver.findElement(commentInput).sendKeys(comment);
        }
    }

    private void selectDeliveryDate(String deliveryDate) {
        WebElement dateField = wait.until(ExpectedConditions.elementToBeClickable(deliveryDateInput));
        dateField.click();
        dateField.clear();
        dateField.sendKeys(deliveryDate);
        dateField.sendKeys(Keys.ENTER);

        wait.until(ExpectedConditions.attributeToBe(deliveryDateInput, "value", deliveryDate));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(datePicker));
    }

    private void selectColor(String color) {
        if ("black".equalsIgnoreCase(color)) {
            driver.findElement(blackColorCheckbox).click();
        } else if ("grey".equalsIgnoreCase(color)) {
            driver.findElement(greyColorCheckbox).click();
        }
    }

    public void clickOrder() {
        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(orderButton));
        scrollAndClick(button);
        wait.until(ExpectedConditions.visibilityOfElementLocated(confirmOrderModal));
    }

    public void confirmOrder() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(confirmOrderModal));
        WebElement yesButton = wait.until(ExpectedConditions.elementToBeClickable(confirmYesButton));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", yesButton);
    }

    public boolean isConfirmOrderModalDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(confirmOrderModal)).isDisplayed();
    }

    public boolean isOrderSuccessDisplayed() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(orderModal));
        return wait.until(ExpectedConditions.visibilityOfElementLocated(orderSuccessText)).isDisplayed();
    }

    private void scrollAndClick(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
        try {
            element.click();
        } catch (org.openqa.selenium.ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }
}
