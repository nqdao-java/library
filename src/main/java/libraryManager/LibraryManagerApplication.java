package libraryManager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Điểm khởi chạy chính (Entry Point) của ứng dụng Quản lý Thư viện (Library Manager).
 * <p>
 * Kích hoạt Spring Boot Auto-Configuration, quét toàn bộ các component trong package {@code libraryManager}
 * bao gồm Controller, Service, Repository, Entity và cấu hình bảo mật.
 */
@SpringBootApplication
public class LibraryManagerApplication {

    /**
     * Phương thức main khởi động Spring Boot embedded web server (Tomcat).
     *
     * @param args tham số dòng lệnh truyền vào khi khởi chạy ứng dụng
     */
    public static void main(String[] args) {
        SpringApplication.run(LibraryManagerApplication.class, args);
    }

}
