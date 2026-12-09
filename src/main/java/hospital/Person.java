package hospital;

/** Abstract parent of Patient and Doctor (abstraction + inheritance). */
public abstract class Person implements Displayable {
    private int id;
    private String name;
    private String phone;

    protected Person(int id, String name, String phone) {
        this.id = id;
        this.name = name;
        this.phone = phone;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    /** Each subclass supplies its own role (polymorphism). */
    public abstract String getRole();

    @Override
    public String getSummary() {
        return getRole() + " #" + id + ": " + name;
    }
}
