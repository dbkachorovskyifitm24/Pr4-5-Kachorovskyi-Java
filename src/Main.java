import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/*
 * ========================================================================
 * ЗАВДАННЯ 1: ПРОЕКТУВАННЯ ІЄРАРХІЇ
 * ========================================================================
 */

/**
 * 1.а. Інтерфейс для ключової поведінки
 * Визначає, що об'єкт може виконувати платежі.
 */
interface Payable {
    void pay(double amount);
    double getBalance();

    /**
     * ЗАВДАННЯ 3: Дефолтний метод в інтерфейсі
     * Надає базову реалізацію, яку класи можуть перевизначити.
     */
    default String getTransactionInfo() {
        return "Standard Transaction: " + this.getClass().getSimpleName();
    }
}

/**
 * 1.б. Абстрактний базовий клас
 * Реалізує загальну логіку (стан) для всіх платіжних методів.
 */
abstract class PaymentMethod implements Payable {
    protected String ownerName;
    protected double balance;

    public PaymentMethod(String ownerName, double balance) {
        this.ownerName = ownerName;
        this.balance = balance;
    }

    @Override
    public double getBalance() {
        return balance;
    }

    // Абстрактний метод, який мають реалізувати підкласи
    public abstract String getPaymentType();

    @Override
    public String toString() {
        return String.format("%s (Owner: %s, Balance: %.2f)",
                getPaymentType(), ownerName, balance);
    }
}

/**
 * 1.в. Конкретний підклас 1: Кредитна картка
 */
class CreditCard extends PaymentMethod {
    private double creditLimit;

    public CreditCard(String ownerName, double balance, double creditLimit) {
        super(ownerName, balance); // balance тут може бути 0, основне - ліміт
        this.creditLimit = creditLimit;
    }

    @Override
    public void pay(double amount) {
        if (getBalance() + creditLimit >= amount) {
            this.balance -= amount; // Баланс може йти в мінус (кредит)
            System.out.printf("  [CreditCard] Оплата %.2f UAH. Новий баланс: %.2f UAH\n",
                    amount, this.balance);
        } else {
            System.out.printf("  [CreditCard] Недостатньо кредитного ліміту для оплати %.2f UAH\n", amount);
        }
    }

    @Override
    public String getPaymentType() {
        return "Credit Card";
    }

    /**
     * ЗАВДАННЯ 3 (Пояснення):
     * Перевизначаємо дефолтний метод, щоб додати специфічну інформацію.
     * Це показує, як можна розширити інтерфейс, не зламавши
     * інші класи (BankTransfer, EWallet), які задоволені
     * стандартною реалізацією.
     */
    @Override
    public String getTransactionInfo() {
        return "Secured Credit Card Transaction (with reward points)";
    }
}

/**
 * 1.г. Конкретний підклас 2: Банківський переказ
 */
class BankTransfer extends PaymentMethod {
    private double transactionFee;

    public BankTransfer(String ownerName, double balance, double transactionFee) {
        super(ownerName, balance);
        this.transactionFee = transactionFee;
    }

    @Override
    public void pay(double amount) {
        double totalCharge = amount + transactionFee;
        if (this.balance >= totalCharge) {
            this.balance -= totalCharge;
            System.out.printf("  [BankTransfer] Оплата %.2f UAH (вкл. комісію %.2f UAH). Новий баланс: %.2f UAH\n",
                    amount, transactionFee, this.balance);
        } else {
            System.out.printf("  [BankTransfer] Недостатньо коштів для оплати %.2f UAH (потрібно %.2f UAH)\n",
                    amount, totalCharge);
        }
    }

    @Override
    public String getPaymentType() {
        return "Bank Transfer";
    }
}

/**
 * 1.д. Конкретний підклас 3: Електронний гаманець
 */
class EWallet extends PaymentMethod {

    public EWallet(String ownerName, double balance) {
        super(ownerName, balance);
    }

    @Override
    public void pay(double amount) {
        if (this.balance >= amount) {
            this.balance -= amount;
            System.out.printf("  [EWallet] Оплата %.2f UAH. Новий баланс: %.2f UAH\n",
                    amount, this.balance);
        } else {
            System.out.printf("  [EWallet] Недостатньо коштів для оплати %.2f UAH\n", amount);
        }
    }

    @Override
    public String getPaymentType() {
        return "E-Wallet";
    }
}


/*
 * ========================================================================
 * ЗАВДАННЯ 4: РЕАЛІЗАЦІЯ ФАБРИКИ
 * ========================================================================
 */

class PaymentFactory {
    /**
     * Фабричний метод для створення екземплярів підкласів за параметрами.
     * Ми використовуємо String 'type' для визначення, який об'єкт створити.
     */
    public static PaymentMethod createPaymentMethod(String type, String owner, double balance, double... params) {
        if (type == null || type.isEmpty()) {
            throw new IllegalArgumentException("Тип платіжного методу не може бути порожнім");
        }

        return switch (type.toLowerCase()) {
            case "creditcard" -> {
                double creditLimit = (params.length > 0) ? params[0] : 10000.0; // Ліміт за замовч.
                yield new CreditCard(owner, balance, creditLimit);
            }
            case "banktransfer" -> {
                double fee = (params.length > 0) ? params[0] : 5.0; // Комісія за замовч.
                yield new BankTransfer(owner, balance, fee);
            }
            case "ewallet" -> new EWallet(owner, balance);
            default -> throw new IllegalArgumentException("Невідомий тип платіжного методу: " + type);
        };
    }
}


/*
 * ========================================================================
 * ГОЛОВНИЙ КЛАС ДЛЯ ДЕМОНСТРАЦІЇ ТА ТЕСТІВ
 * ========================================================================
 */

public class Main {
    public static void main(String[] args) {
        System.out.println("--- Завдання 2: Демонстрація поліморфізму ---");
        runTask2_Polymorphism();

        System.out.println("\n--- Завдання 3: Демонстрація дефолтного методу ---");
        runTask3_DefaultMethod();

        System.out.println("\n--- Завдання 4: Демонстрація фабрики ---");
        runTask4_FactoryDemo();

        System.out.println("\n--- Завдання 6: Модульні тести ---");
        runTask6_Tests();
    }

    /**
     * ЗАВДАННЯ 2: Демонстрація поліморфізму
     * Обробка колекції базового типу (PaymentMethod) та
     * виклик перевизначених методів (pay).
     */
    public static void runTask2_Polymorphism() {
        List<PaymentMethod> paymentOptions = new ArrayList<>();
        paymentOptions.add(new CreditCard("Anna S.", 0, 5000));
        paymentOptions.add(new BankTransfer("Ivan P.", 1000, 10));
        paymentOptions.add(new EWallet("Mykola B.", 500));

        double amountToPay = 450.0;
        System.out.println("Симуляція оплати " + amountToPay + " UAH різними методами:");

        for (PaymentMethod method : paymentOptions) {
            System.out.println("\nВикористання: " + method.toString());
            method.pay(amountToPay);
        }
    }

    /**
     * ЗАВДАННЯ 3: Демонстрація дефолтного методу
     */
    public static void runTask3_DefaultMethod() {
        PaymentMethod card = new CreditCard("Anna S.", 0, 5000);
        PaymentMethod wallet = new EWallet("Mykola B.", 500);

        // CreditCard має ПЕРЕВИЗНАЧЕНИЙ метод
        System.out.println("Інфо від CreditCard: " + card.getTransactionInfo());
        // EWallet використовує ДЕФОЛТНИЙ метод з інтерфейсу
        System.out.println("Інфо від EWallet:    " + wallet.getTransactionInfo());
    }

    /**
     * ЗАВДАННЯ 4: Демонстрація фабричного методу
     */
    public static void runTask4_FactoryDemo() {
        System.out.println("Створення об'єктів через фабрику:");

        PaymentMethod p1 = PaymentFactory.createPaymentMethod("ewallet", "Olena K.", 200);
        System.out.println("  Створено: " + p1);

        PaymentMethod p2 = PaymentFactory.createPaymentMethod("creditcard", "Petro V.", 100, 15000);
        System.out.println("  Створено: " + p2);
    }

    /**
     * ЗАВДАННЯ 6: Модульні тести (імітація без JUnit)
     */
    public static void runTask6_Tests() {
        int testsPassed = 0;
        int testCount = 0;

        // Тест 1: Фабрика коректно створює EWallet
        testCount++;
        PaymentMethod wallet = PaymentFactory.createPaymentMethod("ewallet", "Test W.", 100);
        boolean test1 = (wallet instanceof EWallet) && wallet.getBalance() == 100;
        System.out.println("  1. Тест 'Фабрика EWallet': " + (test1 ? "ПРОЙШОВ" : "ПРОВАЛ"));
        if (test1) testsPassed++;

        // Тест 2: Фабрика коректно створює CreditCard з параметром
        testCount++;
        PaymentMethod card = PaymentFactory.createPaymentMethod("creditcard", "Test C.", 0, 12345);
        boolean test2 = (card instanceof CreditCard) && card.getBalance() == 0;
        System.out.println("  2. Тест 'Фабрика CreditCard': " + (test2 ? "ПРОЙШОВ" : "ПРОВАЛ"));
        if (test2) testsPassed++;

        // Тест 3: Поліморфізм - логіка оплати EWallet (успішна)
        testCount++;
        wallet.pay(50); // Баланс 100
        boolean test3 = wallet.getBalance() == 50;
        System.out.println("  3. Тест 'Поліморфізм EWallet (Успіх)': " + (test3 ? "ПРОЙШОВ" : "ПРОВАЛ"));
        if (test3) testsPassed++;

        // Тест 4: Граничний випадок - логіка оплати EWallet (провал)
        testCount++;
        wallet.pay(100); // Баланс 50
        boolean test4 = wallet.getBalance() == 50; // Баланс не має змінитися
        System.out.println("  4. Тест 'Поліморфізм EWallet (Провал)': " + (test4 ? "ПРОЙШОВ" : "ПРОВАЛ"));
        if (test4) testsPassed++;

        // Тест 5: Поліморфізм - логіка оплати BankTransfer (комісія)
        testCount++;
        PaymentMethod bank = PaymentFactory.createPaymentMethod("banktransfer", "Test B.", 100, 10);
        bank.pay(80); // 80 + 10 = 90. Залишок 10
        boolean test5 = bank.getBalance() == 10;
        System.out.println("  5. Тест 'Поліморфізм BankTransfer (Комісія)': " + (test5 ? "ПРОЙШОВ" : "ПРОВАЛ"));
        if (test5) testsPassed++;

        // Тест 6: Фабрика - невірний тип
        testCount++;
        boolean test6 = false;
        try {
            PaymentFactory.createPaymentMethod("paypal", "Test P.", 100);
        } catch (IllegalArgumentException e) {
            test6 = Objects.equals(e.getMessage(), "Невідомий тип платіжного методу: paypal");
        }
        System.out.println("  6. Тест 'Фабрика (Невірний тип)': " + (test6 ? "ПРОЙШОВ" : "ПРОВАЛ"));
        if (test6) testsPassed++;

        System.out.println(String.format("\nВсього тестів: %d. Пройдено: %d.", testCount, testsPassed));
    }
}