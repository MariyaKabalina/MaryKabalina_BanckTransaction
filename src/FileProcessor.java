import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Date;

public class FileProcessor {
    private String inputDir;
    private String archiveDir;
    private StringBuilder repBuilder;

    public FileProcessor(String inputDir, String archiveDir, StringBuilder repBuilder) {
        this.inputDir = inputDir;
        this.archiveDir = archiveDir;
        this.repBuilder = repBuilder;
    }

    public void parseFiles(AccountManager accountManager) throws IOException {
        File inputFolder = new File(inputDir);
        File[] files = inputFolder.listFiles();
        if (files == null) return;

        Files.createDirectories(Paths.get(archiveDir));

        for (File file : files) {
            try (BufferedReader bfr = new BufferedReader(new FileReader(file))) {
                String fromAccount;
                String toAccount;
                String valueStr;

                while ((fromAccount = bfr.readLine()) != null) {
                    toAccount = bfr.readLine();
                    valueStr = bfr.readLine();

                    if (toAccount == null || valueStr == null) {
                        System.out.println("Некорректные данные в файле: " + file.getName());
                        break;
                    }

                    double value;
                    try {
                        value = Double.parseDouble(valueStr);
                    } catch (NumberFormatException e) {
                        System.out.println("Некорректное значение: " + valueStr + "в файле: " + file.getName());
                        continue;
                    }

                    accountManager.processTransfer(fromAccount, toAccount, value);

                    String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
                    repBuilder.append(timestamp)
                            .append(" Перевод: ").append(value)
                            .append(" со счета: ").append(fromAccount)
                            .append(" на счет: ").append(toAccount).append("\n");
                }
            } catch (IOException e) {
                System.out.println("Ошибка при чтении файла: " + file.getName());
            }

            Files.move(file.toPath(), Paths.get(archiveDir, file.getName()), StandardCopyOption.REPLACE_EXISTING);
        }
    }
}

