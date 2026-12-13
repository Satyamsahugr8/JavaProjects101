/** A doctor row: who they are, what they treat, and what they charge. */
public class Doctor {
    private int id;
    private String name;
    private String specialty;
    private double fee;
    private String phone;

    public Doctor() { }

    public Doctor(int id, String name, String specialty, double fee, String phone) {
        this.id = id;
        this.name = name;
        this.specialty = specialty;
        this.fee = fee;
        this.phone = phone;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
    public double getFee() { return fee; }
    public void setFee(double fee) { this.fee = fee; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    @Override
    public String toString() { return name + " - " + specialty; }
}
