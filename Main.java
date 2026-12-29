import java.io.*;
import java.net.*;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Ссылка на изображение: ");
        String address = scanner.nextLine().trim();
        System.out.print("Путь сохранения: ");
        String name = scanner.nextLine().trim();

        Thread pictureThread = new Thread(() -> {
            long start = System.currentTimeMillis();
            try {
                savePicture(address, name);
                System.out.println("Изображение сохранено: " + name);
                System.out.println("Время загрузки: " + (System.currentTimeMillis() - start) + " мс");
            } catch (IOException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        });

        pictureThread.start();
        pictureThread.join();
        System.out.println("Поток завершён.");
    }

    static void savePicture(String address, String name) throws IOException {
        URL url = new URL(address);
        if (!url.getProtocol().equals("http") && !url.getProtocol().equals("https")) {
            throw new IOException("Нужна HTTP или HTTPS ссылка");
        }
        URLConnection connection = url.openConnection();
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(30000);
        File file = new File(name);
        file.getAbsoluteFile().getParentFile().mkdirs();

        try (InputStream input = connection.getInputStream();
             FileOutputStream output = new FileOutputStream(file)) {
            byte[] data = new byte[8192];
            int bytesRead;
            while ((bytesRead = input.read(data)) != -1) {
                output.write(data, 0, bytesRead);
            }
        }
    }
}
