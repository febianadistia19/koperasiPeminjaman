package febi.koperasipeminjaman_febi;

import java.awt.EventQueue;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class KoperasiApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = new SpringApplicationBuilder(KoperasiApplication.class)
                .headless(false)
                .run(args);

        EventQueue.invokeLater(() -> {
            FormPeminjaman form = context.getBean(FormPeminjaman.class);
            form.setLocationRelativeTo(null);
            form.setVisible(true);
        });
    }
}   