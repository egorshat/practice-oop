// Абстрактный класс Человек (родитель для всех)
public abstract class Person {
    // ПЕРЕМЕННЫЕ
    protected int id;        // уникальный идентификатор
    protected String name;   // имя человека
    
    // КОНСТРУКТОР
    public Person(int id, String name) {
        this.id = id;
        this.name = name;
    }
    
    // ГЕТТЕРЫ
    public int getId() { return id; }
    public String getName() { return name; }
    
    // СЕТТЕРЫ
    public void setName(String name) { this.name = name; }
    
    // МЕТОД ВЫВОДА ИНФОРМАЦИИ
    public void printInfo() {
        System.out.println("ID: " + id + ", Имя: " + name);
    }
}