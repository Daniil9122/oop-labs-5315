package ru.leti.lab9.test;

import org.junit.runner.Description;
import org.junit.runner.JUnitCore;
import org.junit.runner.Result;
import org.junit.runner.RunWith;
import org.junit.runner.notification.Failure;
import org.junit.runner.notification.RunListener;
import org.junit.runners.Suite;

/**
 * Набор всех тестов программы. Может быть запущен в Eclipse
 * (Run As - JUnit Test) или из консоли через метод main.
 *
 * @author Кушниренко Д.П., гр. 5315
 * @version 1.0
 */
@RunWith(Suite.class)
@Suite.SuiteClasses({HotelFormTest.class, PeriodTest.class})
public class AllTests {

    /**
     * Запуск набора тестов из консоли. Для каждого теста выводится
     * класс, имя метода и результат, в конце - итог.
     *
     * @param args не используются
     */
    public static void main(String[] args) {
        JUnitCore core = new JUnitCore();
        core.addListener(new RunListener() {
            private String error;

            public void testStarted(Description d) {
                error = null;
            }

            public void testFailure(Failure f) {
                error = f.getMessage();
            }

            public void testFinished(Description d) {
                String name = d.getTestClass().getSimpleName() + "." + d.getMethodName();
                System.out.println(String.format("%-45s %s", name, error == null ? "пройден" : "ОШИБКА: " + error));
            }
        });
        Result r = core.run(AllTests.class);
        System.out.println("--------------------------------------------------------");
        System.out.println("Выполнено тестов: " + r.getRunCount() + ", не пройдено: " + r.getFailureCount()
                + ", время " + r.getRunTime() + " мс");
    }
}
