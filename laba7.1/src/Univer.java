import java.io.*;
import java.net.URL;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.util.*;

public class Univer {

    public static void main(String[] args) throws Exception {
        System.out.println("=== УНИВЕРСАЛЬНЫЙ ЗАГРУЗЧИК ===\n");

        // 1. Откуда брать URL?
        List<String> urls = new ArrayList<>();

        System.out.println("Откуда брать ссылки?");
        System.out.println("1. Ввести сейчас");
        System.out.println("2. Из файла links.txt");
        System.out.print("Выберите: ");

        Scanner scanner = new Scanner(System.in);
        int choice = scanner.nextInt();
        scanner.nextLine();

        if (choice == 1) {
            System.out.println("\nВведите ссылки (каждая с новой строки, пустая - конец):");
            while (true) {
                System.out.print("> ");
                String url = scanner.nextLine().trim();
                if (url.isEmpty()) break;
                urls.add(url);
            }
        } else {
            // Читаем из файла
            try (BufferedReader reader = new BufferedReader(new FileReader("links.txt"))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (!line.isEmpty() && line.startsWith("http")) {
                        urls.add(line);
                    }
                }
            }
            System.out.println("Прочитано " + urls.size() + "ссылок из файла");
        }

        // 2. Куда сохранять?
        System.out.print("\nКуда сохранять файлы? (папка): ");
        String folder = scanner.nextLine();

        new File(folder).mkdirs(); // Создаем папку если нет

        // 3. Загружаем!
        System.out.println("\nЗагружаю " + urls.size() + " файлов...\n");

        int success = 0;
        for (int i = 0; i < urls.size(); i++) {
            String url = urls.get(i);
            String fileName = getFileName(url, i + 1);
            String path = folder + "/" + fileName;

            System.out.print((i + 1) + ". " + fileName + " ... ");

            if (download(url, path)) {
                System.out.println("OK");
                success++;
            } else {
                System.out.println("FAIL");
            }
        }

        // 4. Итоги
        System.out.println("\n=== ГОТОВО! ===");
        System.out.println("Успешно: " + success + " из " + urls.size());

        scanner.close();
    }

    // Простая загрузка файла
    static boolean download(String urlStr, String outputPath) {
        try {
            URL url = new URL(urlStr);
            ReadableByteChannel channel = Channels.newChannel(url.openStream());
            FileOutputStream stream = new FileOutputStream(outputPath);
            stream.getChannel().transferFrom(channel, 0, Long.MAX_VALUE);
            stream.close();
            channel.close();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // Генерация имени файла
    static String getFileName(String url, int num) {
        try {
            // Пробуем взять имя из URL
            String path = new URL(url).getPath();
            int lastSlash = path.lastIndexOf('/');
            if (lastSlash != -1 && lastSlash < path.length() - 1) {
                String name = path.substring(lastSlash + 1);
                if (!name.isEmpty()) return name;
            }
        } catch (Exception e) {
            // если не вышло
        }

        // Определяем расширение
        String ext = ".download";
        if (url.toLowerCase().contains(".mp3")) ext = ".mp3";
        else if (url.toLowerCase().contains(".jpg") || url.toLowerCase().contains(".jpeg")) ext = ".jpg";
        else if (url.toLowerCase().contains(".png")) ext = ".png";
        else if (url.toLowerCase().contains(".gif")) ext = ".gif";

        return "file_" + num + ext;
    }
}