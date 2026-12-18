package id.ac.upb.asetpinjam.api;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/** DISEDIAKAN dosen. Jalankan: mvn -pl api spring-boot:run. Swagger UI: http://localhost:8080/swagger-ui.html */
@SpringBootApplication
public class AsetPinjamApplication {

    public static void main(String[] args) {
        SpringApplication.run(AsetPinjamApplication.class, args);
    }

    @Bean
    public JadwalPeminjaman jadwalPeminjaman() {
        return new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
    }
}
