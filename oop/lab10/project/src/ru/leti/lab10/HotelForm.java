package ru.leti.lab10;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.*;
import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

/**
 * Главная экранная форма программы администратора гостиницы.
 * Данные о номерах загружаются из XML-файла и сохраняются в XML-файл.
 *
 * @author Кушниренко Д.П., гр. 5315
 * @version 5.0
 */
public class HotelForm {
    /** События загрузки, редактирования и экспорта. */
    private static final org.apache.logging.log4j.Logger LOG = org.apache.logging.log4j.LogManager.getLogger(HotelForm.class);

    /** Окно программы */
    private JFrame window;
    /** Модель данных таблицы номеров */
    private DefaultTableModel rooms;
    /** Таблица номеров */
    private JTable table;
    /** Сортировщик таблицы, через него задается фильтр строк */
    private TableRowSorter<DefaultTableModel> sorter;
    /** Полоса прокрутки таблицы */
    private JScrollPane scroll;
    /** Панель инструментов */
    private JToolBar tools;
    /** Кнопка "Открыть" */
    private JButton btnLoad;
    /** Кнопка "Сохранить" */
    private JButton btnSave;
    /** Кнопка "Заселить" (добавить запись) */
    private JButton btnAdd;
    /** Кнопка "Изменить" */
    private JButton btnEdit;
    /** Кнопка "Удалить" */
    private JButton btnDelete;
    /** Кнопка "Отчет" */
    private JButton btnReport;
    /** Выбор категории номера */
    private JComboBox<String> category;
    /** Флажок "только свободные" */
    private JCheckBox onlyFree;
    /** Поле ввода фамилии гостя */
    private JTextField guest;
    /** Кнопка "Найти" */
    private JButton btnFind;
    /** Строка состояния */
    private JLabel status;

    /** Заголовки столбцов таблицы */
    private String[] header = {"Номер", "Категория", "Мест", "Цена, руб.", "Проживающий", "Заезд", "Выезд"};
    /** Категории номеров */
    private String[] categories = {"Стандарт", "Улучшенный", "Люкс"};

    /**
     * Создает панель инструментов с кнопками.
     */
    private void createToolBar() {
        btnLoad = new JButton("Открыть", new ImageIcon("img/load.png"));
        btnSave = new JButton("Сохранить", new ImageIcon("img/store.png"));
        btnAdd = new JButton("Заселить", new ImageIcon("img/new.png"));
        btnEdit = new JButton("Изменить", new ImageIcon("img/change.png"));
        btnDelete = new JButton("Удалить", new ImageIcon("img/remove.png"));
        btnReport = new JButton("Отчет", new ImageIcon("img/report.png"));
        btnLoad.setToolTipText("Загрузить данные о номерах из файла");
        btnSave.setToolTipText("Сохранить данные о номерах в файл");
        btnAdd.setToolTipText("Добавить номер или заселить гостя");
        btnEdit.setToolTipText("Изменить данные выбранного номера");
        btnDelete.setToolTipText("Удалить выбранный номер");
        btnReport.setToolTipText("Сформировать отчет");
        tools = new JToolBar("Инструменты");
        tools.add(btnLoad);
        tools.add(btnSave);
        tools.addSeparator();
        tools.add(btnAdd);
        tools.add(btnEdit);
        tools.add(btnDelete);
        tools.addSeparator();
        tools.add(btnReport);
    }

    /**
     * Создает таблицу номеров с начальными данными и полосой прокрутки.
     * Ячейки таблицы не редактируются, изменение выполняется через окно ввода.
     */
    private void createTable() {
        String[][] data = {
            {"101", "Стандарт", "1", "2800", "Смирнов Алексей Петрович", "01.10.2026", "06.10.2026"},
            {"102", "Стандарт", "2", "3500", "Иванова Мария Сергеевна", "03.10.2026", "10.10.2026"},
            {"103", "Стандарт", "2", "3500", "", "", ""},
            {"201", "Улучшенный", "2", "4800", "Кузнецов Дмитрий Олегович", "05.10.2026", "08.10.2026"},
            {"301", "Люкс", "2", "9000", "", "", ""}
        };
        rooms = new DefaultTableModel(data, header) {
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(rooms);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(2).setPreferredWidth(40);
        table.getColumnModel().getColumn(4).setPreferredWidth(220);
        sorter = new TableRowSorter<DefaultTableModel>(rooms);
        table.setRowSorter(sorter);
        scroll = new JScrollPane(table);
    }

    /**
     * Создает нижнюю панель: строку поиска и строку состояния.
     *
     * @return панель для размещения внизу окна
     */
    private JPanel createBottom() {
        category = new JComboBox<String>(new String[]{"Любая категория", "Стандарт", "Улучшенный", "Люкс"});
        onlyFree = new JCheckBox("только свободные");
        guest = new JTextField(15);
        btnFind = new JButton("Найти");
        JPanel find = new JPanel(new FlowLayout(FlowLayout.LEFT));
        find.add(category);
        find.add(onlyFree);
        find.add(new JLabel("Гость:"));
        find.add(guest);
        find.add(btnFind);
        status = new JLabel(" Номеров: " + rooms.getRowCount());
        status.setBorder(BorderFactory.createEtchedBorder());
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(find, BorderLayout.CENTER);
        bottom.add(status, BorderLayout.SOUTH);
        return bottom;
    }

    /**
     * Подключение слушателей событий к компонентам формы.
     */
    private void exportReport() {
        String input = chooseFile(false);
        if (input == null) { LOG.warn("Загрузка отменена"); return; }
        LOG.info("Начата подготовка отчета");
        btnReport.setEnabled(false);
        java.util.concurrent.ExecutorService pool = java.util.concurrent.Executors.newFixedThreadPool(3);
        java.util.concurrent.Future<?> loaded = pool.submit(() -> {
            onScreen(() -> { readXml(input); return null; });
            return null;
        });
        java.util.concurrent.Future<java.nio.file.Path> edited = pool.submit(() -> {
            loaded.get();
            LOG.debug("Таблица загружена");
            return onScreen(() -> {
                if (rooms.getRowCount() == 0) throw new IOException("Список номеров пуст");
                Object[] numbers = new Object[rooms.getRowCount()];
                for (int j = 0; j < numbers.length; j++) numbers[j] = rooms.getValueAt(j, 0);
                Object number = JOptionPane.showInputDialog(window, "Номер для редактирования",
                        "Подготовка отчета", JOptionPane.QUESTION_MESSAGE, null, numbers, numbers[0]);
                if (number == null) throw new IOException("Операция отменена");
                int row = java.util.Arrays.asList(numbers).indexOf(number);
                String[] values = new String[header.length];
                for (int j = 0; j < values.length; j++) values[j] = rooms.getValueAt(row,j).toString();
                values = editDialog("Изменить номер", values);
                if (values == null || !saveRow(values, row)) throw new IOException("Изменения не сохранены");
                java.nio.file.Path dir = java.nio.file.Files.createTempDirectory("hotel-report-");
                writeXml(dir.resolve("edited.xml").toString());
                return dir;
            });
        });
        pool.submit(() -> {
            try {
                java.nio.file.Path dir = edited.get();
                LOG.debug("Изменённый XML записан");
                Reports.build(dir.resolve("edited.xml"), dir, false);
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(window, "Отчет сохранен в " + dir));
            } catch (Exception ex) {
                LOG.warn("Построение прервано", ex);
                Throwable cause = ex;
                while (cause.getCause() != null) cause = cause.getCause();
                String message = cause.toString();
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(window, message));
            } finally {
                SwingUtilities.invokeLater(() -> btnReport.setEnabled(true));
            }
        });
        pool.shutdown();
    }

    /** Выполняет обращение к таблице в потоке событий Swing. */
    private static <T> T onScreen(java.util.concurrent.Callable<T> action) throws Exception {
        java.util.concurrent.FutureTask<T> task = new java.util.concurrent.FutureTask<>(action);
        SwingUtilities.invokeAndWait(task);
        return task.get();
    }

    private void addListeners() {
        btnReport.addActionListener(event -> exportReport());
        /**
         * ActionListener кнопки "Открыть": выбор файла и загрузка данных в таблицу.
         */
        btnLoad.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String fileName = chooseFile(false);
                if (fileName == null) {
                    return;
                }
                try {
                    readXml(fileName);
                    JOptionPane.showMessageDialog(window, "Из файла " + new File(fileName).getName()
                            + " загружено номеров: " + rooms.getRowCount());
                } catch (ParserConfigurationException ex) {
                    ex.printStackTrace();
                } catch (SAXException ex) {
                    JOptionPane.showMessageDialog(window, "Неверная структура XML-файла: " + ex.getMessage(), "Ошибка",
                            JOptionPane.ERROR_MESSAGE);
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(window, "Ошибка чтения файла: " + ex.getMessage(), "Ошибка",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        /**
         * ActionListener кнопки "Сохранить": выбор файла и запись в него данных таблицы.
         */
        btnSave.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String fileName = chooseFile(true);
                if (fileName == null) {
                    return;
                }
                try {
                    writeXml(fileName);
                    JOptionPane.showMessageDialog(window, "Данные сохранены в файл " + new File(fileName).getName());
                } catch (ParserConfigurationException ex) {
                    ex.printStackTrace();
                } catch (TransformerException ex) {
                    JOptionPane.showMessageDialog(window, "Ошибка записи XML-файла: " + ex.getMessage(), "Ошибка",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        /**
         * ActionListener кнопки "Найти": применяет фильтр и сообщает,
         * сколько номеров найдено.
         */
        btnFind.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    checkGuestName(guest.getText());
                    applyFilter();
                    JOptionPane.showMessageDialog(window, "Найдено номеров: " + table.getRowCount(),
                            "Поиск", JOptionPane.INFORMATION_MESSAGE);
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(window, ex.getMessage(), "Ошибка поиска", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        /**
         * ItemListener флажка "только свободные": таблица сразу
         * перестраивается при установке или снятии флажка.
         */
        onlyFree.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                applyFilter();
            }
        });

        /**
         * KeyListener поля "Гость": таблица фильтруется по мере ввода фамилии.
         */
        guest.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                applyFilter();
            }
        });

        /**
         * ListSelectionListener таблицы: при выборе строки в строке состояния
         * выводится справка о жильце номера или о том, что номер свободен.
         */
        table.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                    status.setText(" " + roomInfo(table.convertRowIndexToModel(table.getSelectedRow())));
                }
            }
        });

        /**
         * ActionListener кнопки "Заселить": добавляет новую запись о номере.
         */
        btnAdd.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String[] row = {"", "Стандарт", "", "", "", "", ""};
                while ((row = editDialog("Заселение / новый номер", row)) != null) {
                    if (saveRow(row, -1)) {
                        break;
                    }
                }
            }
        });

        /**
         * ActionListener кнопки "Изменить": изменяет выбранную запись.
         */
        btnEdit.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    int r = selectedRow();
                    String[] row = new String[header.length];
                    for (int i = 0; i < header.length; i++) {
                        row[i] = (String) rooms.getValueAt(r, i);
                    }
                    while ((row = editDialog("Изменение номера", row)) != null) {
                        if (saveRow(row, r)) {
                            break;
                        }
                    }
                } catch (ArrayIndexOutOfBoundsException ex) {
                    JOptionPane.showMessageDialog(window, "Номер для изменения не выбран\n" + ex,
                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        /**
         * ActionListener кнопки "Удалить": после подтверждения удаляет номер.
         */
        btnDelete.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    int r = selectedRow();
                    String number = (String) rooms.getValueAt(r, 0);
                    if (JOptionPane.showConfirmDialog(window, "Удалить номер " + number + "?",
                            "Удаление", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                        rooms.removeRow(r);
                        showCount();
                    }
                } catch (ArrayIndexOutOfBoundsException ex) {
                    JOptionPane.showMessageDialog(window, "Номер для удаления не выбран\n" + ex,
                            "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        /**
         * WindowListener окна: перед закрытием программы запрашивается подтверждение.
         */
        window.addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                if (JOptionPane.showConfirmDialog(window, "Завершить работу программы?",
                        "Выход", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
            }
        });
    }

    /**
     * Диалог выбора файла в папке data.
     *
     * @param forSave true - окно сохранения, false - окно открытия
     * @return полное имя файла или null, если пользователь нажал "Отмена"
     */
    private String chooseFile(boolean forSave) {
        JFileChooser fc = new JFileChooser(new File("data"));
        fc.setFileFilter(new FileNameExtensionFilter("XML-файлы (*.xml)", "xml"));
        int res;
        if (forSave) {
            fc.setDialogTitle("Сохранение данных о номерах");
            res = fc.showSaveDialog(window);
        } else {
            fc.setDialogTitle("Загрузка данных о номерах");
            res = fc.showOpenDialog(window);
        }
        if (res != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        String name = fc.getSelectedFile().getPath();
        if (forSave && !name.endsWith(".xml")) {
            name += ".xml";
        }
        return name;
    }

    /**
     * Запись таблицы в XML-файл.
     * Каждый номер - элемент room с атрибутами number, category, places, price.
     * Если в номере есть проживающий, в room вкладывается элемент guest
     * с атрибутами name, from, to.
     *
     * @param fileName имя файла
     * @throws ParserConfigurationException ошибка создания построителя документа
     * @throws TransformerException ошибка записи документа в файл
     */
    private void writeXml(String fileName) throws ParserConfigurationException, TransformerException {
        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        Element hotel = doc.createElement("hotel");
        hotel.setAttribute("name", "Нева");
        doc.appendChild(hotel);
        for (int i = 0; i < rooms.getRowCount(); i++) {
            Element room = doc.createElement("room");
            room.setAttribute("number", (String) rooms.getValueAt(i, 0));
            room.setAttribute("category", (String) rooms.getValueAt(i, 1));
            room.setAttribute("places", (String) rooms.getValueAt(i, 2));
            room.setAttribute("price", (String) rooms.getValueAt(i, 3));
            String name = (String) rooms.getValueAt(i, 4);
            if (name.length() > 0) {
                Element g = doc.createElement("guest");
                g.setAttribute("name", name);
                g.setAttribute("from", (String) rooms.getValueAt(i, 5));
                g.setAttribute("to", (String) rooms.getValueAt(i, 6));
                room.appendChild(g);
            }
            hotel.appendChild(room);
        }
        Transformer t = TransformerFactory.newInstance().newTransformer();
        t.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
        t.setOutputProperty(OutputKeys.INDENT, "yes");
        t.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
        t.transform(new DOMSource(doc), new StreamResult(new File(fileName)));
    }

    /**
     * Чтение таблицы из XML-файла.
     *
     * @param fileName имя файла
     * @throws ParserConfigurationException ошибка создания парсера
     * @throws SAXException файл не является правильным XML-документом
     * @throws IOException ошибка чтения файла
     */
    private void readXml(String fileName) throws ParserConfigurationException, SAXException, IOException {
        DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
        Document doc = builder.parse(new File(fileName));
        doc.getDocumentElement().normalize();
        if (!doc.getDocumentElement().getTagName().equals("hotel")) {
            throw new SAXException("корневой элемент должен быть hotel");
        }
        sorter.setRowFilter(null);
        rooms.setRowCount(0);
        NodeList list = doc.getElementsByTagName("room");
        for (int i = 0; i < list.getLength(); i++) {
            Element room = (Element) list.item(i);
            String[] row = {room.getAttribute("number"), room.getAttribute("category"),
                room.getAttribute("places"), room.getAttribute("price"), "", "", ""};
            NodeList g = room.getElementsByTagName("guest");
            if (g.getLength() > 0) {
                Element guestElem = (Element) g.item(0);
                row[4] = guestElem.getAttribute("name");
                row[5] = guestElem.getAttribute("from");
                row[6] = guestElem.getAttribute("to");
            }
            rooms.addRow(row);
        }
        showCount();
    }

    /**
     * Номер выбранной строки в модели таблицы.
     *
     * @return индекс строки модели или -1, если строка не выбрана
     */
    private int selectedRow() {
        int r = table.getSelectedRow();
        if (r >= 0) {
            r = table.convertRowIndexToModel(r);
        }
        return r;
    }

    /**
     * Проверяет введенные данные и записывает их в таблицу.
     * Исключения, возникающие при проверке, обрабатываются здесь же.
     *
     * @param row значения полей
     * @param r строка модели для изменения или -1 для добавления
     * @return true, если данные записаны, false, если найдена ошибка
     */
    private boolean saveRow(String[] row, int r) {
        try {
            checkRoom(row, r);
            if (r < 0) {
                rooms.addRow(row);
            } else {
                for (int i = 0; i < header.length; i++) {
                    rooms.setValueAt(row[i], r, i);
                }
            }
            showCount();
            return true;
        } catch (DuplicateRoomException ex) {
            JOptionPane.showMessageDialog(window, ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        } catch (StayPeriodException ex) {
            JOptionPane.showMessageDialog(window, ex.getMessage(), "Неверный срок проживания", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(window, "Номер, число мест и цена должны быть целыми положительными числами\n"
                    + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }

    /**
     * Проверка данных номера.
     *
     * @param row значения полей
     * @param r строка, которая изменяется (ее номер не считается повтором), или -1
     * @throws DuplicateRoomException номер комнаты уже есть в таблице
     * @throws StayPeriodException неверные даты проживания
     * @throws NumberFormatException номер, число мест или цена не являются целыми положительными числами
     */
    private void checkRoom(String[] row, int r)
            throws DuplicateRoomException, StayPeriodException, NumberFormatException {
        if (Integer.parseInt(row[0]) <= 0 || Integer.parseInt(row[2]) <= 0 || Integer.parseInt(row[3]) <= 0) {
            throw new NumberFormatException("Значение должно быть больше нуля");
        }
        for (int i = 0; i < rooms.getRowCount(); i++) {
            if (i != r && rooms.getValueAt(i, 0).equals(row[0])) {
                throw new DuplicateRoomException(row[0]);
            }
        }
        if (row[4].length() == 0) {
            if (row[5].length() > 0 || row[6].length() > 0) {
                throw new StayPeriodException("Указаны даты, но не указан проживающий");
            }
        } else {
            checkPeriod(row[5], row[6]);
        }
    }

    /**
     * Проверка срока проживания.
     *
     * @param from дата заезда
     * @param to дата выезда
     * @throws StayPeriodException даты в неверном формате, не существуют или выезд не позже заезда
     */
    private void checkPeriod(String from, String to) throws StayPeriodException {
        SimpleDateFormat f = new SimpleDateFormat("dd.MM.yyyy");
        f.setLenient(false);
        try {
            if (!from.matches("\\d\\d\\.\\d\\d\\.\\d{4}") || !to.matches("\\d\\d\\.\\d\\d\\.\\d{4}")) {
                throw new ParseException(from, 0);
            }
            if (!f.parse(to).after(f.parse(from))) {
                throw new StayPeriodException("Дата выезда " + to + " должна быть позже даты заезда " + from);
            }
        } catch (ParseException e) {
            throw new StayPeriodException("Даты заезда и выезда нужно ввести в формате дд.мм.гггг, "
                    + "введено: \"" + from + "\" и \"" + to + "\"");
        }
    }

    /**
     * Проверка фамилии гостя для поиска.
     *
     * @param name строка поиска
     * @throws IllegalArgumentException если строка содержит цифры или другие недопустимые символы
     */
    private void checkGuestName(String name) throws IllegalArgumentException {
        if (!name.trim().matches("[А-Яа-яЁёA-Za-z \\-]*")) {
            throw new IllegalArgumentException("В фамилии гостя могут быть только буквы, пробел и дефис: \"" + name + "\"");
        }
    }

    /**
     * Фильтрация таблицы по категории, занятости и фамилии гостя.
     */
    private void applyFilter() {
        final String cat = (String) category.getSelectedItem();
        final boolean free = onlyFree.isSelected();
        final String name = guest.getText().trim().toLowerCase();
        sorter.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> e) {
                if (!cat.equals("Любая категория") && !cat.equals(e.getStringValue(1))) {
                    return false;
                }
                if (free && e.getStringValue(4).length() > 0) {
                    return false;
                }
                return e.getStringValue(4).toLowerCase().contains(name);
            }
        });
        showCount();
    }

    /**
     * Выводит в строку состояния число показанных и свободных номеров.
     */
    private void showCount() {
        int free = 0;
        for (int i = 0; i < rooms.getRowCount(); i++) {
            if (((String) rooms.getValueAt(i, 4)).length() == 0) {
                free++;
            }
        }
        status.setText(" Показано номеров: " + table.getRowCount() + " из " + rooms.getRowCount()
                + ", свободно: " + free);
    }

    /**
     * Справка о номере: кто проживает, срок проживания и стоимость.
     *
     * @param r номер строки в модели таблицы
     * @return текст справки
     */
    private String roomInfo(int r) {
        String number = (String) rooms.getValueAt(r, 0);
        String name = (String) rooms.getValueAt(r, 4);
        if (name.length() == 0) {
            return "Номер " + number + " (" + rooms.getValueAt(r, 1) + ", мест: " + rooms.getValueAt(r, 2)
                    + ") свободен, цена " + rooms.getValueAt(r, 3) + " руб./сутки";
        }
        String text = "Номер " + number + ": " + name + ", с " + rooms.getValueAt(r, 5)
                + " по " + rooms.getValueAt(r, 6);
        try {
            SimpleDateFormat f = new SimpleDateFormat("dd.MM.yyyy");
            long days = (f.parse((String) rooms.getValueAt(r, 6)).getTime()
                    - f.parse((String) rooms.getValueAt(r, 5)).getTime()) / 86400000L;
            text += " (" + days + " сут.), к оплате " + days * Integer.parseInt((String) rooms.getValueAt(r, 3)) + " руб.";
        } catch (ParseException e) {
            text += " (даты введены неверно)";
        }
        return text;
    }

    /**
     * Окно ввода данных номера. Категория выбирается из списка.
     *
     * @param title заголовок окна
     * @param values начальные значения полей
     * @return введенные значения или null, если нажата "Отмена"
     */
    private String[] editDialog(String title, String[] values) {
        JPanel p = new JPanel(new GridLayout(header.length, 2, 4, 4));
        JTextField[] f = new JTextField[header.length];
        JComboBox<String> cat = new JComboBox<String>(categories);
        cat.setSelectedItem(values[1]);
        for (int i = 0; i < header.length; i++) {
            p.add(new JLabel(header[i]));
            if (i == 1) {
                p.add(cat);
            } else {
                f[i] = new JTextField(values[i], 18);
                p.add(f[i]);
            }
        }
        if (JOptionPane.showConfirmDialog(window, p, title, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return null;
        }
        String[] res = new String[header.length];
        for (int i = 0; i < header.length; i++) {
            res[i] = (i == 1) ? (String) cat.getSelectedItem() : f[i].getText().trim();
        }
        return res;
    }

    /**
     * Построение и отображение экранной формы.
     */
    public void show() {
        window = new JFrame("Гостиница - номерной фонд");
        window.setSize(860, 400);
        window.setLocation(100, 100);
        window.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        /** 1. Панель инструментов с кнопками */
        createToolBar();
        /** 2. Таблица номеров в полосе прокрутки */
        createTable();
        /** 3. Размещение частей формы по краям и в центре окна */
        window.setLayout(new BorderLayout());
        window.add(tools, BorderLayout.NORTH);
        window.add(scroll, BorderLayout.CENTER);
        window.add(createBottom(), BorderLayout.SOUTH);
        /** 4. Подключение слушателей */
        addListeners();
        /** 5. Отображение окна */
        window.setVisible(true);
    }

    /**
     * Запуск программы.
     *
     * @param args не используются
     */
    public static void main(String[] args) {
        UIManager.put("OptionPane.yesButtonText", "Да");
        UIManager.put("OptionPane.noButtonText", "Нет");
        UIManager.put("OptionPane.cancelButtonText", "Отмена");
        UIManager.put("OptionPane.messageDialogTitle", "Сообщение");
        UIManager.put("FileChooser.openButtonText", "Открыть");
        UIManager.put("FileChooser.saveButtonText", "Сохранить");
        UIManager.put("FileChooser.cancelButtonText", "Отмена");
        UIManager.put("FileChooser.lookInLabelText", "Папка:");
        UIManager.put("FileChooser.saveInLabelText", "Папка:");
        UIManager.put("FileChooser.fileNameLabelText", "Имя файла:");
        UIManager.put("FileChooser.filesOfTypeLabelText", "Тип файлов:");
        HotelForm form = new HotelForm();
        form.show();
    }
}
