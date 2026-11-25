package ru.leti.lab10;

/**
 * Исключение "Такой номер уже есть".
 * Возникает при добавлении или изменении записи, если номер комнаты
 * совпадает с номером другой комнаты гостиницы.
 *
 * @author Кушниренко Д.П., гр. 5315
 * @version 1.0
 */
public class DuplicateRoomException extends Exception {

    /** Номер комнаты, который повторяется */
    private String room;

    /**
     * @param room номер комнаты, который уже есть в списке
     */
    public DuplicateRoomException(String room) {
        super("Номер " + room + " уже есть в гостинице");
        this.room = room;
    }

    /**
     * @return номер комнаты, который повторяется
     */
    public String getRoom() {
        return room;
    }
}
