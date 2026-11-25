package ru.leti.lab10;

/**
 * Исключение "Неверный срок проживания".
 * Возникает, если дата заезда или выезда введена не в формате дд.мм.гггг,
 * такой даты не существует, дата выезда не позже даты заезда,
 * или даты указаны для номера без проживающего.
 *
 * @author Кушниренко Д.П., гр. 5315
 * @version 1.0
 */
public class StayPeriodException extends Exception {

    /**
     * @param message описание ошибки
     */
    public StayPeriodException(String message) {
        super(message);
    }
}
