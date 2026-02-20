package cool.structures;

public class Symbol {
    protected String name;
    protected String type;
    protected boolean error = false;

    public Symbol(String name, String type) {
        this.name = name;
        this.type = type;
    }

    public void setError(boolean error) { this.error = error; }

    public boolean getError() { return error; }
    public String getName() {
        return name;
    }
    public void setType(String type) {
        this.type = type;
    }

    public String getType() { return type; }
    @Override
    public String toString() {
        return getName();
    }

}
