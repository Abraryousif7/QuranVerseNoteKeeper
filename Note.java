
public abstract class Note {
    private int id;
    private String reflection;

    protected Note(int id, String reflection) {
        this.id = id;
        this.reflection = reflection;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getReflection() { return reflection; }
    public void setReflection(String reflection) { this.reflection = reflection; }

    public abstract String displayDetails();
}
