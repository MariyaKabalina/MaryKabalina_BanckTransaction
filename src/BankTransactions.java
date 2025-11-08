import java.io.*;
import java.util.*;

public class BankTransactions {
    public static void main(String[] args) {
        new BankTransactions().run();
    }

    private void run() {
        try {
            ConfigLoader config = new ConfigLoader();
            config.loadConfig();

            AccountManager accountManager = new AccountManager();
            accountManager.loadAccounts(config.getAccountFile());

            StringBuilder repBuilder = new StringBuilder();

            FileProcessor proc = new FileProcessor(config.getInputDir(), config.getArchiveDir(), repBuilder);

            Scanner scanner = new Scanner(System.in);
            while (true) {
                System.out.println("Введите 1 для пасинга, 2 для просмотра отчета, 0 для выхода");
                String input = scanner.nextLine();
                if (input.equals("1")) {
                    proc.parseFiles(accountManager);
                } else if (input.equals("2")) {
                    try (java.io.BufferedWriter writer = new java.io.BufferedWriter(new java.io.FileWriter(config.getReportFile()))) {
                        writer.write("Отчет об остатках на балансах:\n");
                        for (var entry : accountManager.getAccounts().entrySet()) {
                            writer.write("счет: " + entry.getKey() + " Баланс: " + entry.getValue() + "\n");
                        }
                        System.out.println("Отчет сохранен");
                    }
                } else if (input.equals("0")) {
                    accountManager.saveAccounts();
                    System.out.println("Выход из программы");
                    break;
                } else {
                    System.out.println("Неверное значение, попробуйте снова");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}





