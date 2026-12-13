import java.time.LocalDate;

/** A patient row, as an object the rest of the app can pass around. */
public class Patient {
    private int id;
    private String name;
    private int age;
    private String gender;
    private String phone;
    private String ailment;
    private LocalDate registeredOn;

    public Patient() { }

    public Patient(int id, String name, int age, String gender,
                   String phone, String ailment, LocalDate registeredOn) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.phone = phone;
        this.ailment = ailment;
        this.registeredOn = registeredOn;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAilment() { return ailment; }
    public void setAilment(String ailment) { this.ailment = ailment; }
    public LocalDate getRegisteredOn() { return registeredOn; }
    public void setRegisteredOn(LocalDate registeredOn) { this.registeredOn = registeredOn; }

    @Override
    public String toString() { return name + " (#" + id + ")"; }
}
