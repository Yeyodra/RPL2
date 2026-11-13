package appcontext;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import view.MainFrame;

/**
 * APPCONTEXT - bootstrap Spring.
 * Membuat ApplicationContext dari AppConfig, lalu mengambil bean MainFrame.
 */
public class AppContext {

    private final AnnotationConfigApplicationContext context;

    public AppContext() {
        this.context = new AnnotationConfigApplicationContext(AppConfig.class);
    }

    public void start() {
        context.getBean(MainFrame.class).setVisible(true);
    }

    public void close() {
        context.close();
    }
}
