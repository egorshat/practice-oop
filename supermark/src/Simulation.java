// Класс Моделирование (главный)
public class Simulation {
    // ПЕРЕМЕННЫЕ
    private Store store;                    // магазин
    private CustomerGenerator generator;    // генератор покупателей
    private Schedule schedule;              // расписание
    private Statistics statistics;          // статистика
    private double currentTime;             // текущее время (часы)
    private double step;                    // шаг моделирования (часы)
    private int currentDay;                 // текущий день (1-7)
    private boolean isRunning;              // флаг работы
    
    // ПАРАМЕТРЫ
    private int totalDays;                  // 7 дней
    private double[] dailyHours;            // отработанные часы по дням
    
    // КОНСТРУКТОР
    public Simulation(int numCashiers, int maxQueueLength, double stepMinutes,
                      double minArrival, double maxArrival,
                      double minService, double maxService,
                      double minAmount, double maxAmount,
                      boolean isSupermarket) {
        
        this.step = stepMinutes / 60.0;  // перевод в часы
        this.totalDays = 7;
        this.currentDay = 1;
        this.currentTime = 0.0;
        this.isRunning = true;
        this.dailyHours = new double[8];
        
        // Создание магазина
        this.store = new Store(isSupermarket);
        
        // Добавление кассиров
        double salary = 1500.0;  // 1.5 тыс. руб
        for (int i = 1; i <= numCashiers; i++) {
            Cashier cashier = new Cashier(i, "Кассир_" + i, salary);
            store.addCashier(cashier, maxQueueLength);
        }
        
        // Создание менеджера очередей
        int maxDiff = isSupermarket ? 3 : 2;
        QueueManager queueManager = new QueueManager(maxDiff);
        for (int i = 0; i < store.getQueues().size(); i++) {
            queueManager.addQueue(store.getQueues().get(i));
        }
        store.setQueueManager(queueManager);
        
        // Создание генератора покупателей
        this.generator = new CustomerGenerator(minArrival, maxArrival, minService, maxService, minAmount, maxAmount);
        
        // Создание расписания
        this.schedule = new Schedule(isSupermarket);
        
        // Создание статистики
        this.statistics = new Statistics();
    }
    
    // ГЕТТЕРЫ
    public Store getStore() { return store; }
    public Statistics getStatistics() { return statistics; }
    
    // СЕТТЕРЫ
    public void setAdvertising(boolean hasAdvertising) {
        generator.setHasAdvertising(hasAdvertising);
    }
    
    public void setDiscount(double discountPercent) {
        generator.setDiscountPercent(discountPercent);
    }
    
    // ЗАПУСК МОДЕЛИРОВАНИЯ
    public void run() {
        System.out.println("\n========================================");
        System.out.println("ЗАПУСК МОДЕЛИРОВАНИЯ МАГАЗИНА");
        System.out.println("========================================\n");
        
        schedule.printInfo();
        generator.printInfo();
        System.out.println();
        
        for (currentDay = 1; currentDay <= totalDays; currentDay++) {
            runOneDay();
        }
        
        showResults();
    }
    
    // ЗАПУСК ОДНОГО ДНЯ (внутренний метод)
    private void runOneDay() {
        double dayHours = schedule.getTodayHours(currentDay);
        String dayType = schedule.getDayType(currentDay);
        
        System.out.println("\n--- ДЕНЬ " + currentDay + " (" + dayType + ") ---");
        System.out.println("Часов работы: " + dayHours);
        
        generator.setDayOfWeek(currentDay);
        dailyHours[currentDay] = dayHours;
        
        double dayStartTime = 0.0;
        double dayEndTime = dayHours;
        
        // Очистка очередей в начале дня
        for (int i = 0; i < store.getQueues().size(); i++) {
            store.getQueues().get(i).clear();
        }
        
        double lastArrivalTime = dayStartTime;
        int hourlyServed = 0;
        int hourlyLost = 0;
        double hourlyProfit = 0.0;
        double lastHourMark = 0.0;
        
        for (currentTime = dayStartTime; currentTime < dayEndTime; currentTime = currentTime + step) {
            
            // 1. Генерация новых покупателей
            if (currentTime >= lastArrivalTime) {
                if (generator.shouldGenerateCustomer()) {
                    Customer newCustomer = generator.generateCustomer(currentTime);
                    
                    // Проверка очередей
                    if (store.allQueuesFull()) {
                        store.addLostCustomer();
                        hourlyLost++;
                        generator.setQueueDensity(0.5);
                    } else {
                        if (store.addCustomerToQueue(newCustomer)) {
                            System.out.println("  Новый покупатель пришёл в " + String.format("%.2f", currentTime) + " ч.");
                        } else {
                            store.addLostCustomer();
                            hourlyLost++;
                        }
                    }
                    
                    double nextInterval = generator.getNextArrivalTime() / 60.0;
                    lastArrivalTime = currentTime + nextInterval;
                }
            }
            
            // 2. Работа магазина
            store.processStep(step);
            
            // 3. Сбор статистики почасово
            if (currentTime - lastHourMark >= 1.0 || currentTime + step >= dayEndTime) {
                if (hourlyServed > 0 || hourlyLost > 0 || hourlyProfit > 0) {
                    double avgQueue = store.getAverageQueueLength();
                    statistics.addHourlyData(hourlyServed, hourlyLost, hourlyProfit, avgQueue);
                }
                hourlyServed = 0;
                hourlyLost = 0;
                hourlyProfit = 0.0;
                lastHourMark = currentTime;
            }
            
            // 4. Сбор общей статистики
            int currentServed = store.getServedCustomers();
            int lastServed = statistics.getTotalServed();
            hourlyServed = hourlyServed + (currentServed - lastServed);
            
            double currentProfit = store.getTotalProfit();
            double lastProfit = statistics.getTotalProfit();
            hourlyProfit = hourlyProfit + (currentProfit - lastProfit);
        }
        
        // Добавление итогов дня в статистику
        statistics.addServed(store.getServedCustomers(), store.getTotalProfit());
        statistics.addLost(store.getLostCustomers());
        statistics.addQueueLength(store.getAverageQueueLength());
        
        store.printInfo();
    }
    
    // ЗАПУСК ОДНОГО ДНЯ ПО НОМЕРУ (ДЛЯ GUI)
    public void simulateDay(int day) {
        currentDay = day;
        runOneDay();
    }
    
    // ВЫВОД РЕЗУЛЬТАТОВ
    private void showResults() {
        System.out.println("\n========================================");
        System.out.println("        РЕЗУЛЬТАТЫ МОДЕЛИРОВАНИЯ");
        System.out.println("========================================\n");
        
        double totalSalary = store.getTotalSalaryCost() * totalDays;
        double netProfit = store.getTotalProfit() - totalSalary;
        
        System.out.println("--- ИТОГОВАЯ ПРИБЫЛЬ ---");
        System.out.println("Валовая прибыль: " + String.format("%.2f", store.getTotalProfit()) + " руб.");
        System.out.println("Затраты на зарплату: " + String.format("%.2f", totalSalary) + " руб.");
        System.out.println("ЧИСТАЯ ПРИБЫЛЬ: " + String.format("%.2f", netProfit) + " руб.");
        
        System.out.println("\n--- ЗАГРУЗКА КАССИРОВ ---");
        double totalTime = 0;
        for (int i = 1; i <= totalDays; i++) {
            totalTime = totalTime + dailyHours[i];
        }
        double avgLoad = store.getAverageCashierLoad(totalTime);
        System.out.println("Средняя загрузка кассиров: " + String.format("%.1f", avgLoad) + "%");
        
        System.out.println("\n--- ОПТИМАЛЬНЫЕ ПАРАМЕТРЫ ---");
        
        if (avgLoad > 90) {
            System.out.println("Рекомендуется увеличить количество кассиров");
        } else if (avgLoad < 50) {
            System.out.println("Рекомендуется уменьшить количество кассиров");
        } else {
            System.out.println("Количество кассиров оптимально");
        }
        
        if (store.getLostCustomers() > store.getServedCustomers() * 0.1) {
            System.out.println("Рекомендуется включить рекламу или увеличить скидки");
        }
        
        statistics.printReport();
    }
    
    // ГЛАВНЫЙ МЕТОД (ТОЧКА ВХОДА)
    public static void main(String[] args) {
        int numCashiers = 3;
        int maxQueueLength = 8;
        double stepMinutes = 30;
        double minArrival = 0;
        double maxArrival = 7;
        double minService = 1;
        double maxService = 7;
        double minAmount = 30;
        double maxAmount = 9000;
        boolean isSupermarket = true;
        
        Simulation sim = new Simulation(numCashiers, maxQueueLength, stepMinutes,
                                        minArrival, maxArrival, minService, maxService,
                                        minAmount, maxAmount, isSupermarket);
        
        sim.setAdvertising(false);
        sim.setDiscount(0);
        
        sim.run();
    }
}