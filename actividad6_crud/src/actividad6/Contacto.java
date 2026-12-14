package actividad6;

import java.util.Objects;

public final class Contacto {

    static final char SEPARADOR = '!';
    static final int LONGITUD_MIN_NUMERO = 7;
    static final int LONGITUD_MAX_NUMERO = 15;
    static final int LONGITUD_MAX_NOMBRE = 50;

    private final String nombre;
    private final String numero;

    public Contacto(String nombre, String numero) {
        this.nombre = validarNombre(nombre);
        this.numero = validarNumero(numero);
    }

    public static Contacto desdeLinea(String linea) {
        int i = linea.indexOf(SEPARADOR);
        if (i < 0) {
            throw new IllegalArgumentException("Línea sin separador '!': " + linea);
        }
        return new Contacto(linea.substring(0, i), linea.substring(i + 1));
    }

    public String aLinea() {
        return nombre + SEPARADOR + numero;
    }

    public String getNombre() {
        return nombre;
    }

    public String getNumero() {
        return numero;
    }

    static String validarNombre(String valor) {
        String n = valor == null ? "" : valor.trim();
        if (n.isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        if (n.indexOf(SEPARADOR) >= 0) {
            throw new IllegalArgumentException("El nombre no puede contener el carácter '!'.");
        }
        if (n.length() > LONGITUD_MAX_NOMBRE) {
            throw new IllegalArgumentException("El nombre no puede tener más de " + LONGITUD_MAX_NOMBRE + " caracteres.");
        }
        return n;
    }

    static String validarNumero(String valor) {
        String n = valor == null ? "" : valor.trim();
        if (n.isEmpty()) {
            throw new IllegalArgumentException("El número es obligatorio.");
        }
        if (!n.matches("\\d+")) {
            throw new IllegalArgumentException("El número solo puede contener dígitos.");
        }
        if (n.length() < LONGITUD_MIN_NUMERO || n.length() > LONGITUD_MAX_NUMERO) {
            throw new IllegalArgumentException("El número debe tener entre " + LONGITUD_MIN_NUMERO
                    + " y " + LONGITUD_MAX_NUMERO + " dígitos.");
        }
        return n;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Contacto)) return false;
        Contacto c = (Contacto) o;
        return nombre.equalsIgnoreCase(c.nombre) && numero.equals(c.numero);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nombre.toLowerCase(), numero);
    }

    @Override
    public String toString() {
        return nombre + " - " + numero;
    }
}
