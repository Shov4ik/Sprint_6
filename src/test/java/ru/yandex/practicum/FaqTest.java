package ru.yandex.practicum;

import io.qameta.allure.Step;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ru.yandex.practicum.pageobject.MainPage;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class FaqTest extends BaseTest {

    @ParameterizedTest(name = "Проверка ответа в FAQ: {0}, {1}")
    @MethodSource("faqItemsWithBrowsers")
    @Step("Проверка, что при клике на вопрос в разделе «Вопросы о важном» открывается соответствующий текст ответа")
    void accordionOpensCorrespondingText(String browser, String questionText, int index, String expectedAnswerStart) {
        setUpDriver(browser);
        try {
            MainPage mainPage = new MainPage(driver);
            mainPage.open();

            assertTrue(mainPage.isFaqSectionDisplayed());

            mainPage.clickHeading(index);

            String answerText = mainPage.getPanelText(index).strip();
            assertTrue(answerText.contains(expectedAnswerStart),
                    "Текст ответа не совпал для вопроса «" + questionText + "». Фактический текст: " + answerText);
        } finally {
            tearDownDriver();
        }
    }

    private static Stream<Arguments> faqItems() {
        return Stream.of(
                Arguments.of("Сколько это стоит? И как оплатить?", 0, "Сутки — 400 рублей"),
                Arguments.of("Хочу сразу несколько самокатов! Так можно?", 1, "Пока что у нас так: один заказ — один самокат"),
                Arguments.of("Как рассчитывается время аренды?", 2, "Допустим, вы оформляете заказ на 8 мая"),
                Arguments.of("Можно ли заказать самокат прямо на сегодня?", 3, "Только начиная с завтрашнего дня"),
                Arguments.of("Можно ли продлить заказ или вернуть самокат раньше?", 4, "Пока что нет! Но если что-то срочное"),
                Arguments.of("Вы привозите зарядку вместе с самокатом?", 5, "Самокат приезжает к вам с полной зарядкой"),
                Arguments.of("Можно ли отменить заказ?", 6, "Да, пока самокат не привезли. Штрафа не будет"),
                Arguments.of("Я жизу за МКАДом, привезёте?", 7, "Да, обязательно. Всем самокатов")
        );
    }

    private static Stream<Arguments> faqItemsWithBrowsers() {
        return faqItems().flatMap(faqArgs -> Stream.of("chrome", "firefox")
                .map(browser -> Arguments.of(browser, faqArgs.get()[0], faqArgs.get()[1], faqArgs.get()[2])));
    }
}
