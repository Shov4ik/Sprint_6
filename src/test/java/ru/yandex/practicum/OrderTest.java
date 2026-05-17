package ru.yandex.practicum;

import io.qameta.allure.Step;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ru.yandex.practicum.pageobject.MainPage;
import ru.yandex.practicum.pageobject.OrderPage;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class OrderTest extends BaseTest {

    private static final String ORDER_FROM_HEADER = "кнопка «Заказать» в шапке";
    private static final String ORDER_FROM_FOOTER = "кнопка «Заказать» внизу страницы";

    @ParameterizedTest(name = "Проверка успешного оформления заказа самоката: {0}, {1}")
    @MethodSource("positiveOrderScenariosWithBrowsers")
    @Step("Проверка успешного оформления заказа самоката: заполнение формы и подтверждение заказа")
    void positiveOrderFlow(
            String browser,
            String scenarioName,
            String name,
            String surname,
            String address,
            String metro,
            String phone,
            String deliveryDate,
            String rentalPeriod,
            String color,
            String comment
    ) {
        setUpDriver(browser);
        try {
            MainPage mainPage = new MainPage(driver);
            OrderPage orderPage = new OrderPage(driver);

            mainPage.open();
            openOrderForm(mainPage, scenarioName);

            orderPage.fillFirstStep(name, surname, address, metro, phone);
            orderPage.clickNext();
            orderPage.fillSecondStep(deliveryDate, rentalPeriod, color, comment);
            orderPage.clickOrder();
            assertTrue(orderPage.isConfirmOrderModalDisplayed(),
                    "Не открылось окно подтверждения «Хотите оформить заказ»");

            orderPage.confirmOrder();
            assertTrue(orderPage.isOrderSuccessDisplayed(),
                    "После клика «Да» не открылось окно с текстом «Заказ оформлен»");
        } finally {
            tearDownDriver();
        }
    }

    private void openOrderForm(MainPage mainPage, String scenarioName) {
        if (ORDER_FROM_HEADER.equals(scenarioName)) {
            mainPage.clickOrderButtonInHeader();
        } else {
            mainPage.clickOrderButtonInFooter();
        }
    }

    private static Stream<Arguments> positiveOrderScenarios() {
        return Stream.of(
                Arguments.of(
                        ORDER_FROM_HEADER,
                        "Иван",
                        "Иванов",
                        "Москва, ул. Ленина, 10",
                        "Сокол",
                        "89991234567",
                        deliveryDateInDays(3),
                        "сутки",
                        "black",
                        "Позвоните за час"
                ),
                Arguments.of(
                        ORDER_FROM_FOOTER,
                        "Мария",
                        "Мариевна",
                        "Москва, проспект Мира, 25",
                        "Комсомольская",
                        "89997654321",
                        deliveryDateInDays(7),
                        "двое суток",
                        "grey",
                        ""
                )
        );
    }

    private static Stream<Arguments> positiveOrderScenariosWithBrowsers() {
        return positiveOrderScenarios().flatMap(scenarioArgs -> Stream.of("chrome", "firefox")
                .map(browser -> () -> {
                    Object[] scenario = scenarioArgs.get();
                    Object[] params = new Object[scenario.length + 1];
                    params[0] = browser;
                    System.arraycopy(scenario, 0, params, 1, scenario.length);
                    return params;
                }));
    }

    private static String deliveryDateInDays(int daysFromToday) {
        return LocalDate.now().plusDays(daysFromToday)
                .format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
    }
}
