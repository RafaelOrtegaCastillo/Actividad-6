package actividad6;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RepositorioContactos {

    private final Path archivo;

    public RepositorioContactos(Path archivo) {
        this.archivo = archivo;
    }

    public Path getArchivo() {
        return archivo;
    }

    public void crear(Contacto nuevo) throws IOException {
        List<Contacto> lista = leerTodos();
        for (Contacto c : lista) {
            if (c.getNombre().equalsIgnoreCase(nuevo.getNombre())) {
                throw new IllegalArgumentException("Ya existe un contacto con el nombre " + c.getNombre() + ".");
            }
            if (c.getNumero().equals(nuevo.getNumero())) {
                throw new IllegalArgumentException("El número " + nuevo.getNumero()
                        + " ya pertenece a " + c.getNombre() + ".");
            }
        }
        lista.add(nuevo);
        guardarTodos(lista);
    }

    public List<Contacto> leerTodos() throws IOException {
        List<Contacto> lista = new ArrayList<>();
        if (!Files.exists(archivo)) {
            return lista;
        }
        try (BufferedReader r = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = r.readLine()) != null) {
                if (!linea.isBlank()) {
                    lista.add(Contacto.desdeLinea(linea));
                }
            }
        }
        return lista;
    }

    public Optional<Contacto> buscar(String nombre) throws IOException {
        for (Contacto c : leerTodos()) {
            if (c.getNombre().equalsIgnoreCase(nombre.trim())) {
                return Optional.of(c);
            }
        }
        return Optional.empty();
    }

    public void actualizarNumero(String nombre, String nuevoNumero) throws IOException {
        String numeroValido = Contacto.validarNumero(nuevoNumero);
        List<Contacto> lista = leerTodos();
        int idx = indiceDe(lista, nombre);
        if (idx < 0) {
            throw new IllegalArgumentException("No existe un contacto con el nombre " + nombre.trim() + ".");
        }
        Contacto actual = lista.get(idx);
        for (int i = 0; i < lista.size(); i++) {
            if (i != idx && lista.get(i).getNumero().equals(numeroValido)) {
                throw new IllegalArgumentException("El número " + numeroValido
                        + " ya pertenece a " + lista.get(i).getNombre() + ".");
            }
        }
        lista.set(idx, new Contacto(actual.getNombre(), numeroValido));
        guardarTodos(lista);
    }

    public void eliminar(String nombre) throws IOException {
        List<Contacto> lista = leerTodos();
        int idx = indiceDe(lista, nombre);
        if (idx < 0) {
            throw new IllegalArgumentException("No existe un contacto con el nombre " + nombre.trim() + ".");
        }
        lista.remove(idx);
        guardarTodos(lista);
    }

    private static int indiceDe(List<Contacto> lista, String nombre) {
        String buscado = nombre == null ? "" : nombre.trim();
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getNombre().equalsIgnoreCase(buscado)) {
                return i;
            }
        }
        return -1;
    }

    private void guardarTodos(List<Contacto> lista) throws IOException {
        Path temporal = archivo.resolveSibling(archivo.getFileName() + ".tmp");
        StringBuilder sb = new StringBuilder();
        for (Contacto c : lista) {
            sb.append(c.aLinea()).append(System.lineSeparator());
        }
        Files.writeString(temporal, sb.toString(), StandardCharsets.UTF_8);
        Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING);
    }
}
