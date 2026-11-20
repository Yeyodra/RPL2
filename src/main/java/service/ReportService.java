package service;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.HashMap;

/**
 * SERVICE - pembuatan laporan JasperReports dari database SQLite.
 */
@Service
public class ReportService {

    private static final String REPORT_PATH = "/reports/Report_yeyodra.jrxml";

    private final SessionFactory sessionFactory;

    public ReportService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    /** Compile template .jrxml dan isi dengan data dari koneksi Hibernate/SQLite. */
    public JasperPrint buildGameReport() throws Exception {
        try (InputStream stream = getClass().getResourceAsStream(REPORT_PATH)) {
            if (stream == null) {
                throw new IllegalStateException("File template laporan tidak ditemukan: " + REPORT_PATH);
            }
            JasperReport report = JasperCompileManager.compileReport(stream);
            try (Session session = sessionFactory.openSession()) {
                return session.doReturningWork(conn -> {
                    try {
                        return JasperFillManager.fillReport(report, new HashMap<>(), conn);
                    } catch (JRException e) {
                        throw new RuntimeException(e);
                    }
                });
            }
        }
    }
}
