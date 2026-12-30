package software.ulpgc.katas;

public record Participant(String name) {
    public Participant {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Usuario no identificado");
    }
}
