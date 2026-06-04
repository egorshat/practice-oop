import java.util.ArrayList;
import java.util.List;

// Класс Управление очередями (выравнивание)
public class QueueManager {
    // ПЕРЕМЕННЫЕ
    private List<QueueLine> queues;      // список очередей
    private int maxDifference;            // максимальная разница между очередями
    
    // КОНСТРУКТОР
    public QueueManager(int maxDifference) {
        this.queues = new ArrayList<QueueLine>();
        this.maxDifference = maxDifference;
    }
    
    // ГЕТТЕРЫ
    public List<QueueLine> getQueues() { return queues; }
    public void addQueue(QueueLine queue) { queues.add(queue); }
    
    // ПОЛУЧИТЬ САМУЮ КОРОТКУЮ ОЧЕРЕДЬ
    public QueueLine getShortestQueue() {
        if (queues.isEmpty()) {
            return null;
        }
        QueueLine shortest = queues.get(0);
        for (int i = 1; i < queues.size(); i++) {
            if (queues.get(i).getLength() < shortest.getLength()) {
                shortest = queues.get(i);
            }
        }
        return shortest;
    }
    
    // ПОЛУЧИТЬ САМУЮ ДЛИННУЮ ОЧЕРЕДЬ
    public QueueLine getLongestQueue() {
        if (queues.isEmpty()) {
            return null;
        }
        QueueLine longest = queues.get(0);
        for (int i = 1; i < queues.size(); i++) {
            if (queues.get(i).getLength() > longest.getLength()) {
                longest = queues.get(i);
            }
        }
        return longest;
    }
    
    // ВЫРАВНИВАНИЕ ОЧЕРЕДЕЙ
    public void balanceQueues() {
        if (queues.size() < 2) {
            return;
        }
        
        boolean balanced = true;
        for (int i = 0; i < queues.size() - 1; i++) {
            for (int j = i + 1; j < queues.size(); j++) {
                int diff = Math.abs(queues.get(i).getLength() - queues.get(j).getLength());
                if (diff > maxDifference) {
                    balanced = false;
                    break;
                }
            }
        }
        
        if (!balanced) {
            QueueLine longest = getLongestQueue();
            QueueLine shortest = getShortestQueue();
            
            if (longest != null && shortest != null && longest.getLength() > shortest.getLength() + 1) {
                Customer customer = longest.removeCustomer();
                if (customer != null) {
                    shortest.addCustomer(customer);
                }
            }
        }
    }
    
    // ОБЩЕЕ КОЛИЧЕСТВО ПОКУПАТЕЛЕЙ ВО ВСЕХ ОЧЕРЕДЯХ
    public int getTotalCustomers() {
        int total = 0;
        for (int i = 0; i < queues.size(); i++) {
            total = total + queues.get(i).getLength();
        }
        return total;
    }
    
    // СРЕДНЯЯ ДЛИНА ОЧЕРЕДИ
    public double getAverageQueueLength() {
        if (queues.isEmpty()) {
            return 0.0;
        }
        int total = getTotalCustomers();
        return (double) total / queues.size();
    }
    
    // ОБНОВИТЬ ВРЕМЯ ОЖИДАНИЯ ВО ВСЕХ ОЧЕРЕДЯХ
    public void updateWaitingTimes(double timeStep) {
        for (int i = 0; i < queues.size(); i++) {
            queues.get(i).updateWaitingTimes(timeStep);
        }
    }
    
    // ВЫВОД ИНФОРМАЦИИ
    public void printInfo() {
        System.out.println("=== Управление очередями ===");
        for (int i = 0; i < queues.size(); i++) {
            queues.get(i).printInfo();
        }
        System.out.println("Средняя длина очереди: " + getAverageQueueLength());
    }
}