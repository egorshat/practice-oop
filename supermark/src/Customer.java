// Класс Покупатель (наследник Person)
public class Customer extends Person {
    // ПЕРЕМЕННЫЕ
    private double serviceTime;      // время обслуживания (минут)
    private double purchaseAmount;   // сумма покупки (руб)
    private double arrivalTime;      // время прихода
    private double waitingTime;      // время ожидания в очереди
    
    // КОНСТРУКТОР
    public Customer(int id, String name, double serviceTime, double purchaseAmount, double arrivalTime) {
        super(id, name);
        this.serviceTime = serviceTime;
        this.purchaseAmount = purchaseAmount;
        this.arrivalTime = arrivalTime;
        this.waitingTime = 0.0;
    }
    
    // ГЕТТЕРЫ
    public double getServiceTime() { return serviceTime; }
    public double getPurchaseAmount() { return purchaseAmount; }
    public double getArrivalTime() { return arrivalTime; }
    public double getWaitingTime() { return waitingTime; }
    
    // СЕТТЕРЫ
    public void setServiceTime(double serviceTime) { this.serviceTime = serviceTime; }
    public void setPurchaseAmount(double purchaseAmount) { this.purchaseAmount = purchaseAmount; }
    public void setWaitingTime(double waitingTime) { this.waitingTime = waitingTime; }
    public void addWaitingTime(double time) { this.waitingTime = this.waitingTime + time; }
    
    // ПОЛУЧИТЬ ПРИБЫЛЬ ОТ ПОКУПКИ (9% от суммы)
    public double getProfit() {
        return purchaseAmount * 0.09;
    }
    
    // ВЫВОД ИНФОРМАЦИИ
    public void printInfo() {
        super.printInfo();
        System.out.println("  Сумма покупки: " + purchaseAmount + " руб.");
        System.out.println("  Время обслуживания: " + serviceTime + " мин.");
    }
}