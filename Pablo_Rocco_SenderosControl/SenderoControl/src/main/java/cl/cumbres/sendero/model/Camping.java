package cl.cumbres.sendero.model;

public enum Camping {
    A,
    B,
    C;

    @Override
    public String toString() {
        return "Camping " + name();
    }
}
