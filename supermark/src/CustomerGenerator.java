import java.util.Random;

// Класс Генератор Покупателей
public class CustomerGenerator {
    // ПЕРЕМЕННЫЕ
    private double minArrivalInterval;      // минимальный интервал между приходом
    private double maxArrivalInterval;      // максимальный интервал между приходом
    private double minServiceTime;          // минимальное время обслуживания
    private double maxServiceTime;          // максимальное время обслуживания
    private double minPurchaseAmount;       // минимальная сумма покупки
    private double maxPurchaseAmount;       // максимальная сумма покупки
    private int dayOfWeek;                  // день недели (1-7)
    private double timeOfDay;               // время дня (часы)
    private double queueDensity;            // влияние очередей на поток
    private boolean hasAdvertising;         // есть ли реклама
    private double discountPercent;         // процент скидки
    private Random random;
    private int nextCustomerId;
    
    // КОНСТРУКТОР
    public CustomerGenerator(double minArrival, double maxArrival, 
                             double minService, double maxService,
                             double minAmount, double maxAmount) {
        this.minArrivalInterval = minArrival;
        this.maxArrivalInterval = maxArrival;
        this.minServiceTime = minService;
        this.maxServiceTime = maxService;
        this.minPurchaseAmount = minAmount;
        this.maxPurchaseAmount = maxAmount;
        this.dayOfWeek = 1;
        this.timeOfDay = 0.0;
        this.queueDensity = 1.0;
        this.hasAdvertising = false;
        this.discountPercent = 0.0;
        this.random = new Random();
        this.nextCustomerId = 1;
    }
    
    // СЕТТЕРЫ
    public void setDayOfWeek(int day) { this.dayOfWeek = day; }
    public void setTimeOfDay(double time) { this.timeOfDay = time; }
    public void setQueueDensity(double density) { this.queueDensity = density; }
    public void setHasAdvertising(boolean advertising) { this.hasAdvertising = advertising; }
    public void setDiscountPercent(double percent) { this.discountPercent = percent; }
    
    // ВЕРОЯТНОСТЬ ПРИХОДА ПОКУПАТЕЛЯ (ЗАВИСИТ ОТ ПАРАМЕТРОВ)
    public double getArrivalProbability() {
        double probability = 1.0;
        
        // Зависимость от дня недели (в выходные чаще)
        if (dayOfWeek == 6 || dayOfWeek == 7) {
            probability = probability * 1.3;
        }
        
        // Зависимость от времени дня (к вечеру чаще)
        if (timeOfDay > 16 && timeOfDay < 21) {
            probability = probability * 1.2;
        }
        
        // Зависимость от очередей (чем больше очередь, тем меньше покупателей)
        probability = probability * queueDensity;
        
        // Влияние рекламы (+10%)
        if (hasAdvertising) {
            probability = probability * 1.1;
        }
        
        // Влияние скидок (1% скидки = +0.5% к потоку)
        probability = probability * (1 + discountPercent * 0.005);
        
        if (probability < 0.1) probability = 0.1;
        if (probability > 0.9) probability = 0.9;
        
        return probability;
    }
    
    // ПОЛУЧИТЬ СЛЕДУЮЩИЙ ИНТЕРВАЛ ПРИХОДА
    public double getNextArrivalTime() {
        double range = maxArrivalInterval - minArrivalInterval;
        return minArrivalInterval + random.nextDouble() * range;
    }
    
    // СОЗДАТЬ НОВОГО ПОКУПАТЕЛЯ
    public Customer generateCustomer(double currentTime) {
        double serviceTime = minServiceTime + random.nextDouble() * (maxServiceTime - minServiceTime);
        double purchaseAmount = minPurchaseAmount + random.nextDouble() * (maxPurchaseAmount - minPurchaseAmount);
        
        // Если есть скидка, уменьшаем сумму
        if (discountPercent > 0) {
            purchaseAmount = purchaseAmount * (1 - discountPercent / 100.0);
        }
        
        String name = "Покупатель_" + nextCustomerId;
        Customer customer = new Customer(nextCustomerId, name, serviceTime, purchaseAmount, currentTime);
        nextCustomerId++;
        
        return customer;
    }
    
    // НУЖНО ЛИ СОЗДАТЬ ПОКУПАТЕЛЯ?
    public boolean shouldGenerateCustomer() {
        double probability = getArrivalProbability();
        return random.nextDouble() < probability;
    }
    
    // ВЫВОД ИНФОРМАЦИИ
    public void printInfo() {
        System.out.println("=== ГЕНЕРАТОР ПОКУПАТЕЛЕЙ ===");
        System.out.println("Интервал прихода: " + minArrivalInterval + "-" + maxArrivalInterval + " мин");
        System.out.println("Время обслуживания: " + minServiceTime + "-" + maxServiceTime + " мин");
        System.out.println("Сумма покупки: " + minPurchaseAmount + "-" + maxPurchaseAmount + " руб.");
        System.out.println("Реклама: " + (hasAdvertising ? "да" : "нет"));
        System.out.println("Скидка: " + discountPercent + "%");
        System.out.println("Вероятность прихода: " + String.format("%.2f", getArrivalProbability() * 100) + "%");
    }
}