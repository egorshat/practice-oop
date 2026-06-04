// Класс Кассир или Продавец (наследник Person)
public class Cashier extends Person {
    // ПЕРЕМЕННЫЕ
    private boolean isBusy;            // занят ли кассир
    private Customer currentCustomer;  // текущий покупатель
    private double workTimeLeft;       // оставшееся время обслуживания
    private double salary;             // зарплата в день (1.5 тыс. руб)
    private double totalWorkTime;      // общее время работы
    
    // КОНСТРУКТОР
    public Cashier(int id, String name, double salary) {
        super(id, name);
        this.isBusy = false;
        this.currentCustomer = null;
        this.workTimeLeft = 0.0;
        this.salary = salary;
        this.totalWorkTime = 0.0;
    }
    
    // ГЕТТЕРЫ
    public boolean isBusy() { return isBusy; }
    public Customer getCurrentCustomer() { return currentCustomer; }
    public double getWorkTimeLeft() { return workTimeLeft; }
    public double getSalary() { return salary; }
    public double getTotalWorkTime() { return totalWorkTime; }
    
    // СЕТТЕРЫ
    public void setBusy(boolean busy) { this.isBusy = busy; }
    
    // НАЗНАЧИТЬ ПОКУПАТЕЛЯ КАССИРУ
    public void assignCustomer(Customer customer) {
        this.currentCustomer = customer;
        this.isBusy = true;
        this.workTimeLeft = customer.getServiceTime();
    }
    
    // РАБОТА КАССИРА ЗА ОТРЕЗОК ВРЕМЕНИ
    public void work(double timeStep) {
        if (isBusy && workTimeLeft > 0) {
            double work = Math.min(workTimeLeft, timeStep);
            workTimeLeft = workTimeLeft - work;
            totalWorkTime = totalWorkTime + work;
            if (workTimeLeft <= 0.001) {
                isBusy = false;
                currentCustomer = null;
                workTimeLeft = 0.0;
            }
        }
    }
    
    // ЗАВЕРШИТЬ ОБСЛУЖИВАНИЕ
    public void finishCustomer() {
        this.isBusy = false;
        this.currentCustomer = null;
        this.workTimeLeft = 0.0;
    }
    
    // ПОЛУЧИТЬ ПРОЦЕНТ ЗАГРУЗКИ
    public double getLoadPercent(double totalTime) {
        if (totalTime <= 0) return 0.0;
        return (totalWorkTime / totalTime) * 100.0;
    }
    
    // ВЫВОД ИНФОРМАЦИИ
    public void printInfo() {
        super.printInfo();
        System.out.println("  Зарплата: " + salary + " руб./день");
        System.out.println("  Занят: " + (isBusy ? "да" : "нет"));
    }
}