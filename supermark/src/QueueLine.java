import java.util.ArrayList;
import java.util.List;

// Класс Очередь к кассе
public class QueueLine {
    // ПЕРЕМЕННЫЕ
    private List<Customer> customers;   // список покупателей в очереди
    private int maxLength;              // максимальная длина очереди (N)
    private int cashierId;              // ID кассира
    
    // КОНСТРУКТОР
    public QueueLine(int maxLength, int cashierId) {
        this.customers = new ArrayList<Customer>();
        this.maxLength = maxLength;
        this.cashierId = cashierId;
    }
    
    // ГЕТТЕРЫ
    public List<Customer> getCustomers() { return customers; }
    public int getMaxLength() { return maxLength; }
    public int getCashierId() { return cashierId; }
    public int getLength() { return customers.size(); }
    public boolean isFull() { return customers.size() >= maxLength; }
    public boolean isEmpty() { return customers.isEmpty(); }
    
    // ДОБАВИТЬ ПОКУПАТЕЛЯ В ОЧЕРЕДЬ
    public boolean addCustomer(Customer customer) {
        if (isFull()) {
            return false;
        }
        customers.add(customer);
        return true;
    }
    
    // УДАЛИТЬ ПОКУПАТЕЛЯ ИЗ ОЧЕРЕДИ
    public Customer removeCustomer() {
        if (isEmpty()) {
            return null;
        }
        return customers.remove(0);
    }
    
    // ПОСМОТРЕТЬ ПЕРВОГО В ОЧЕРЕДИ (НЕ УДАЛЯЯ)
    public Customer peekCustomer() {
        if (isEmpty()) {
            return null;
        }
        return customers.get(0);
    }
    
    // СРЕДНЕЕ ВРЕМЯ ОЖИДАНИЯ В ОЧЕРЕДИ
    public double getAverageWaitTime() {
        if (customers.isEmpty()) {
            return 0.0;
        }
        double total = 0.0;
        for (int i = 0; i < customers.size(); i++) {
            total = total + customers.get(i).getWaitingTime();
        }
        return total / customers.size();
    }
    
    // ОБНОВИТЬ ВРЕМЯ ОЖИДАНИЯ ВСЕХ В ОЧЕРЕДИ
    public void updateWaitingTimes(double timeStep) {
        for (int i = 0; i < customers.size(); i++) {
            customers.get(i).addWaitingTime(timeStep);
        }
    }
    
    // ОЧИСТИТЬ ОЧЕРЕДЬ
    public void clear() {
        customers.clear();
    }
    
    // ВЫВОД ИНФОРМАЦИИ
    public void printInfo() {
        System.out.println("  Очередь к кассе #" + cashierId + ": " + customers.size() + "/" + maxLength + " человек");
    }
}