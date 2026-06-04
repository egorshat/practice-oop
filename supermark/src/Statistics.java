import java.util.ArrayList;
import java.util.List;

// Класс Сбор и Хранение Статистики
public class Statistics {
    // ПЕРЕМЕННЫЕ
    private List<Integer> hourlyServed;      // обслуженные по часам
    private List<Integer> hourlyLost;        // потерянные по часам
    private List<Double> hourlyProfit;       // прибыль по часам
    private List<Double> hourlyQueueLength;  // длина очереди по часам
    
    private int totalServed;
    private int totalLost;
    private double totalProfit;
    private double totalWaitTime;
    private int waitTimeCount;
    private double totalQueueLength;
    private int queueLengthCount;
    
    // КОНСТРУКТОР
    public Statistics() {
        this.hourlyServed = new ArrayList<Integer>();
        this.hourlyLost = new ArrayList<Integer>();
        this.hourlyProfit = new ArrayList<Double>();
        this.hourlyQueueLength = new ArrayList<Double>();
        this.totalServed = 0;
        this.totalLost = 0;
        this.totalProfit = 0.0;
        this.totalWaitTime = 0.0;
        this.waitTimeCount = 0;
        this.totalQueueLength = 0.0;
        this.queueLengthCount = 0;
    }
    
    // ГЕТТЕРЫ
    public int getTotalServed() { return totalServed; }
    public int getTotalLost() { return totalLost; }
    public double getTotalProfit() { return totalProfit; }
    
    // ДОБАВИТЬ ОБСЛУЖЕННЫХ
    public void addServed(int count, double profit) {
        totalServed = totalServed + count;
        totalProfit = totalProfit + profit;
    }
    
    // ДОБАВИТЬ ПОТЕРЯННЫХ
    public void addLost(int count) {
        totalLost = totalLost + count;
    }
    
    // ДОБАВИТЬ ВРЕМЯ ОЖИДАНИЯ
    public void addWaitTime(double waitTime) {
        totalWaitTime = totalWaitTime + waitTime;
        waitTimeCount = waitTimeCount + 1;
    }
    
    // ДОБАВИТЬ ДЛИНУ ОЧЕРЕДИ
    public void addQueueLength(double length) {
        totalQueueLength = totalQueueLength + length;
        queueLengthCount = queueLengthCount + 1;
    }
    
    // СРЕДНЕЕ ВРЕМЯ ОЖИДАНИЯ
    public double getAverageWaitTime() {
        if (waitTimeCount == 0) return 0.0;
        return totalWaitTime / waitTimeCount;
    }
    
    // СРЕДНЯЯ ДЛИНА ОЧЕРЕДИ
    public double getAverageQueueLength() {
        if (queueLengthCount == 0) return 0.0;
        return totalQueueLength / queueLengthCount;
    }
    
    // ДОБАВИТЬ ПОЧАСОВЫЕ ДАННЫЕ
    public void addHourlyData(int served, int lost, double profit, double queueLength) {
        hourlyServed.add(served);
        hourlyLost.add(lost);
        hourlyProfit.add(profit);
        hourlyQueueLength.add(queueLength);
    }
    
    // ВЫВОД ОТЧЕТА
    public void printReport() {
        System.out.println("\n========================================");
        System.out.println("          СТАТИСТИКА МОДЕЛИРОВАНИЯ");
        System.out.println("========================================\n");
        
        System.out.println("--- ОБЩИЕ ПОКАЗАТЕЛИ ---");
        System.out.println("Обслужено покупателей: " + totalServed);
        System.out.println("Потеряно покупателей: " + totalLost);
        System.out.println("Процент потерь: " + String.format("%.2f", (double)totalLost / Math.max(totalServed + totalLost, 1) * 100) + "%");
        System.out.println("Общая прибыль: " + String.format("%.2f", totalProfit) + " руб.");
        
        System.out.println("\n--- ОЧЕРЕДИ ---");
        System.out.println("Средняя длина очереди: " + String.format("%.2f", getAverageQueueLength()));
        System.out.println("Среднее время ожидания: " + String.format("%.2f", getAverageWaitTime()) + " мин.");
        
        System.out.println("\n--- ПОКАЗАТЕЛИ ПОЧАСОВО ---");
        for (int i = 0; i < hourlyServed.size(); i++) {
            System.out.println("Час " + (i+1) + ": обслужено=" + hourlyServed.get(i) + 
                               ", потеряно=" + hourlyLost.get(i) + 
                               ", прибыль=" + String.format("%.2f", hourlyProfit.get(i)) + " руб.");
        }
        
        System.out.println("\n========================================\n");
    }
    
    // СБРОС СТАТИСТИКИ
    public void reset() {
        hourlyServed.clear();
        hourlyLost.clear();
        hourlyProfit.clear();
        hourlyQueueLength.clear();
        totalServed = 0;
        totalLost = 0;
        totalProfit = 0.0;
        totalWaitTime = 0.0;
        waitTimeCount = 0;
        totalQueueLength = 0.0;
        queueLengthCount = 0;
    }
}