import java.util.ArrayList;
import java.util.List;

// Класс Магазин / Супермаркет
public class Store {
    // ПЕРЕМЕННЫЕ
    private List<Cashier> cashiers;           // список кассиров
    private List<QueueLine> queues;           // список очередей
    private QueueManager queueManager;        // менеджер очередей
    private double totalProfit;               // общая прибыль
    private int servedCustomers;              // обслуженные покупатели
    private int lostCustomers;                // потерянные покупатели
    private boolean isSupermarket;            // супермаркет или магазин
    
    // КОНСТРУКТОР
    public Store(boolean isSupermarket) {
        this.cashiers = new ArrayList<Cashier>();
        this.queues = new ArrayList<QueueLine>();
        this.isSupermarket = isSupermarket;
        this.totalProfit = 0.0;
        this.servedCustomers = 0;
        this.lostCustomers = 0;
        this.queueManager = null;
    }
    
    // ГЕТТЕРЫ
    public List<Cashier> getCashiers() { return cashiers; }
    public List<QueueLine> getQueues() { return queues; }
    public double getTotalProfit() { return totalProfit; }
    public int getServedCustomers() { return servedCustomers; }
    public int getLostCustomers() { return lostCustomers; }
    public boolean isSupermarket() { return isSupermarket; }
    
    // ДОБАВИТЬ КАССИРА И ОЧЕРЕДЬ
    public void addCashier(Cashier cashier, int maxQueueLength) {
        cashiers.add(cashier);
        QueueLine queue = new QueueLine(maxQueueLength, cashier.getId());
        queues.add(queue);
    }
    
    // УСТАНОВИТЬ МЕНЕДЖЕРА ОЧЕРЕДЕЙ
    public void setQueueManager(QueueManager manager) {
        this.queueManager = manager;
    }
    
    // ДОБАВИТЬ ПОКУПАТЕЛЯ В ОЧЕРЕДЬ
    public boolean addCustomerToQueue(Customer customer) {
        if (queueManager != null) {
            QueueLine shortest = queueManager.getShortestQueue();
            if (shortest != null && shortest.addCustomer(customer)) {
                return true;
            }
        } else if (!queues.isEmpty()) {
            if (queues.get(0).addCustomer(customer)) {
                return true;
            }
        }
        return false;
    }
    
    // ОБРАБОТАТЬ ШАГ МОДЕЛИРОВАНИЯ
    public void processStep(double timeStep) {
        // 1. Работа кассиров
        for (int i = 0; i < cashiers.size(); i++) {
            Cashier cashier = cashiers.get(i);
            cashier.work(timeStep);
            
            // Если кассир свободен и есть очередь
            if (!cashier.isBusy() && !queues.get(i).isEmpty()) {
                Customer nextCustomer = queues.get(i).removeCustomer();
                if (nextCustomer != null) {
                    cashier.assignCustomer(nextCustomer);
                    totalProfit = totalProfit + nextCustomer.getProfit();
                    servedCustomers = servedCustomers + 1;
                }
            }
        }
        
        // 2. Обновление времени ожидания в очередях
        for (int i = 0; i < queues.size(); i++) {
            queues.get(i).updateWaitingTimes(timeStep);
        }
        
        // 3. Выравнивание очередей
        if (queueManager != null) {
            queueManager.balanceQueues();
            queueManager.updateWaitingTimes(timeStep);
        }
    }
    
    // ПРОВЕРИТЬ, ЗАПОЛНЕНЫ ЛИ ВСЕ ОЧЕРЕДИ
    public boolean allQueuesFull() {
        for (int i = 0; i < queues.size(); i++) {
            if (!queues.get(i).isFull()) {
                return false;
            }
        }
        return true;
    }
    
    // ДОБАВИТЬ ПОТЕРЯННОГО ПОКУПАТЕЛЯ
    public void addLostCustomer() {
        lostCustomers = lostCustomers + 1;
    }
    
    // ОБЩАЯ ЗАРПЛАТА ВСЕХ КАССИРОВ
    public double getTotalSalaryCost() {
        double total = 0.0;
        for (int i = 0; i < cashiers.size(); i++) {
            total = total + cashiers.get(i).getSalary();
        }
        return total;
    }
    
    // СРЕДНЯЯ ЗАГРУЗКА КАССИРОВ
    public double getAverageCashierLoad(double totalTime) {
        if (cashiers.isEmpty()) {
            return 0.0;
        }
        double total = 0.0;
        for (int i = 0; i < cashiers.size(); i++) {
            total = total + cashiers.get(i).getLoadPercent(totalTime);
        }
        return total / cashiers.size();
    }
    
    // СРЕДНЯЯ ДЛИНА ОЧЕРЕДИ
    public double getAverageQueueLength() {
        if (queueManager != null) {
            return queueManager.getAverageQueueLength();
        }
        if (queues.isEmpty()) {
            return 0.0;
        }
        int total = 0;
        for (int i = 0; i < queues.size(); i++) {
            total = total + queues.get(i).getLength();
        }
        return (double) total / queues.size();
    }
    
    // СРЕДНЕЕ ВРЕМЯ ОЖИДАНИЯ
    public double getAverageWaitTime() {
        double total = 0.0;
        int count = 0;
        for (int i = 0; i < queues.size(); i++) {
            total = total + queues.get(i).getAverageWaitTime();
            count = count + 1;
        }
        if (count == 0) return 0.0;
        return total / count;
    }
    
    // ВЫВОД ИНФОРМАЦИИ
    public void printInfo() {
        System.out.println("=== МАГАЗИН ===");
        System.out.println("Тип: " + (isSupermarket ? "Супермаркет" : "Магазин"));
        System.out.println("Кассиров: " + cashiers.size());
        System.out.println("Обслужено покупателей: " + servedCustomers);
        System.out.println("Потеряно покупателей: " + lostCustomers);
        System.out.println("Общая прибыль: " + totalProfit + " руб.");
        System.out.println("Затраты на зарплату: " + getTotalSalaryCost() + " руб.");
        System.out.println("Чистая прибыль: " + (totalProfit - getTotalSalaryCost()) + " руб.");
    }
}