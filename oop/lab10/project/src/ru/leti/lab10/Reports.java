package ru.leti.lab10;

import java.nio.file.Path;
import java.io.InputStream;
import java.util.HashMap;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRXmlDataSource;

/** Формирует ведомость номеров и карточки проживания по XML гостиницы. */
public final class Reports {
    private Reports() {}

    public static void build(Path xml, Path dir, boolean includePdf) throws Exception {
        for (String format : includePdf ? new String[]{"pdf", "html"} : new String[]{"html"}) {
            try (InputStream template = Reports.class.getResourceAsStream("/" + format + ".jrxml")) {
                JasperReport layout = JasperCompileManager.compileReport(template);
                JRXmlDataSource rooms = new JRXmlDataSource(xml.toFile(), "/hotel/room");
                JasperPrint pages = JasperFillManager.fillReport(layout, new HashMap<>(), rooms);
                String output = dir.resolve("hotel." + format).toString();
                if (format.equals("pdf")) JasperExportManager.exportReportToPdfFile(pages, output);
                else JasperExportManager.exportReportToHtmlFile(pages, output);
            }
        }
    }

    /** Пакетный экспорт для проверки шаблонов без графического интерфейса. */
    public static void main(String[] args) throws Exception {
        build(Path.of(args[0]), Path.of(args[1]), true);
    }
}
