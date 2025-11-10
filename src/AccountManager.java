import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AccountManager {
    private Map<String, Double> accounts = new HashMap<>();
    private String accountsFilePath;

    public void loadAccounts(String accountFilePath) throws IOException {
        this.accountsFilePath = accountFilePath;
        Path path = Paths.get(accountFilePath);
        if (!Files.exists(path)) {
            System.out.println("Файл не найден " + accountFilePath);
            return;
        }
        List<String> lines = Files.readAllLines(path);
        System.out.println("Всего строк в файле: " + lines.size());
        for (int i = 0; i < lines.size(); i += 2) {
            if (i + 1 >= lines.size()) break;
            String accountNum = lines.get(i).trim();
            String balanceLine = lines.get(i + 1).trim();
            try {
                Double balance = Double.parseDouble(balanceLine);
                accounts.put(accountNum, balance);
            } catch (NumberFormatException e) {
                System.out.println("Некорректное значение баланса: " + balanceLine + "для счета: " + accountNum);
            }
        }
    }

    public void saveAccounts() throws IOException {
        List<String> lines = new ArrayList<>();
        for (Map.Entry<String, Double> entry : accounts.entrySet()) {
            lines.add(entry.getKey() + ":" + entry.getValue());
        }
        Files.write(Paths.get(accountsFilePath), lines);
    }

    public void processTransfer(String fromAccount, String toAccount, Double value) {
        Double fromBalance = accounts.get(fromAccount);
        Double toBalance = accounts.get(toAccount);

        if (fromBalance == null) {
            System.out.println("Счет отправитель не найден: " + fromAccount);
            return;
        }
        if (toBalance == null) {
            System.out.println("Счет получатель не найден: " + toAccount);
            return;
        }

        if (fromBalance < value) {
            //System.out.println("Недостаточно средств для перевода: " + fromAccount);
            return;
        }
        accounts.put(fromAccount,fromBalance - value);
        accounts.put(toAccount, toBalance + value);
    }

    public Map<String, Double> getAccounts() {
        return accounts;
    }
}
