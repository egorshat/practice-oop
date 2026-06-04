// Класс Расписание Работы
public class Schedule {
    // ПЕРЕМЕННЫЕ
    private double weekdayHours;     // часы в будние дни (11 часов)
    private double saturdayHours;    // часы в субботу (9 часов)
    private double sundayHours;      // часы в воскресенье (7 часов)
    private boolean isRoundTheClock; // круглосуточно ли
    
    // КОНСТРУКТОР (ДЛЯ МАГАЗИНА)
    public Schedule() {
        this.weekdayHours = 11.0;
        this.saturdayHours = 9.0;
        this.sundayHours = 7.0;
        this.isRoundTheClock = false;
    }
    
    // КОНСТРУКТОР (ДЛЯ СУПЕРМАРКЕТА)
    public Schedule(boolean isRoundTheClock) {
        this.weekdayHours = 24.0;
        this.saturdayHours = 24.0;
        this.sundayHours = 24.0;
        this.isRoundTheClock = isRoundTheClock;
    }
    
    // ГЕТТЕРЫ
    public double getWeekdayHours() { return weekdayHours; }
    public double getSaturdayHours() { return saturdayHours; }
    public double getSundayHours() { return sundayHours; }
    public boolean isRoundTheClock() { return isRoundTheClock; }
    
    // СЕТТЕРЫ
    public void setWeekdayHours(double hours) { this.weekdayHours = hours; }
    public void setSaturdayHours(double hours) { this.saturdayHours = hours; }
    public void setSundayHours(double hours) { this.sundayHours = hours; }
    
    // ПОЛУЧИТЬ ЧАСЫ РАБОТЫ В ЗАВИСИМОСТИ ОТ ДНЯ
    public double getTodayHours(int dayOfWeek) {
        if (isRoundTheClock) {
            return 24.0;
        }
        
        if (dayOfWeek >= 1 && dayOfWeek <= 5) {
            return weekdayHours;
        } else if (dayOfWeek == 6) {
            return saturdayHours;
        } else {
            return sundayHours;
        }
    }
    
    // ПОЛУЧИТЬ ТИП ДНЯ
    public String getDayType(int dayOfWeek) {
        if (dayOfWeek >= 1 && dayOfWeek <= 5) {
            return "Будний день";
        } else if (dayOfWeek == 6) {
            return "Суббота";
        } else {
            return "Воскресенье";
        }
    }
    
    // ОТКРЫТ ЛИ МАГАЗИН?
    public boolean isOpen(double currentTime, int dayOfWeek) {
        if (isRoundTheClock) {
            return true;
        }
        
        double todayHours = getTodayHours(dayOfWeek);
        return currentTime < todayHours;
    }
    
    // ВЫВОД ИНФОРМАЦИИ
    public void printInfo() {
        System.out.println("=== РАСПИСАНИЕ РАБОТЫ ===");
        if (isRoundTheClock) {
            System.out.println("Режим: Круглосуточно");
        } else {
            System.out.println("Будние дни: " + weekdayHours + " часов");
            System.out.println("Суббота: " + saturdayHours + " часов");
            System.out.println("Воскресенье: " + sundayHours + " часов");
        }
    }
}