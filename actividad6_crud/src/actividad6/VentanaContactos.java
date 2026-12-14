package actividad6;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

public class VentanaContactos extends JFrame {

    static final String ARCHIVO_POR_DEFECTO = "friendsContact.txt";

    private final RepositorioContactos repo;

    private final JTextField txtNombreCrear = new JTextField(20);
    private final JTextField txtNumeroCrear = new JTextField(20);

    private final JTextField txtBuscar = new JTextField(20);
    private final DefaultTableModel modeloTabla = new DefaultTableModel(
            new Object[]{"Nombre", "Número"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JLabel lblLectura = new JLabel(" ");

    private final JTextField txtNombreActualizar = new JTextField(20);
    private final JTextField txtNumeroActualizar = new JTextField(20);

    private final JTextField txtNombreEliminar = new JTextField(20);

    private final JLabel lblEstado = new JLabel(" ");
    private final JTabbedPane pestanas = new JTabbedPane();

    public VentanaContactos(Path archivo) {
        super("Agenda de contactos - Create, Read, Update, Delete");
        this.repo = new RepositorioContactos(archivo);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        pestanas.addTab("Create", crearPanelCreate());
        pestanas.addTab("Read", crearPanelRead());
        pestanas.addTab("Update", crearPanelUpdate());
        pestanas.addTab("Delete", crearPanelDelete());
        pestanas.addChangeListener(this::pestanaCambiada);

        JPanel raiz = new JPanel(new BorderLayout(8, 8));
        raiz.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        raiz.add(pestanas, BorderLayout.CENTER);
        raiz.add(lblEstado, BorderLayout.SOUTH);
        setContentPane(raiz);

        lblEstado.setFont(lblEstado.getFont().deriveFont(Font.PLAIN, 12f));
        pack();
        setMinimumSize(new Dimension(560, 420));
        setLocationRelativeTo(null);
        actualizarEstado();
    }

    private JPanel crearPanelCreate() {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = nuevasRestricciones();
        agregarCampo(form, c, 0, "Nombre:", txtNombreCrear);
        agregarCampo(form, c, 1, "Número:", txtNumeroCrear);

        JButton btn = new JButton("Crear contacto");
        btn.addActionListener(e -> crear());
        txtNumeroCrear.addActionListener(e -> crear());
        c.gridx = 0; c.gridy = 2; c.gridwidth = 2; c.anchor = GridBagConstraints.CENTER;
        form.add(btn, c);
        return envolver("Agregar un contacto nuevo", form);
    }

    private void crear() {
        try {
            repo.crear(new Contacto(txtNombreCrear.getText(), txtNumeroCrear.getText()));
            limpiar(txtNombreCrear, txtNumeroCrear);
            mensaje("Contacto creado correctamente.");
            actualizarEstado();
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage(), "Datos no válidos");
        } catch (IOException ex) {
            error("No se pudo escribir en el archivo:\n" + ex.getMessage(), "Error de archivo");
        }
    }

    private JPanel crearPanelRead() {
        JTable tabla = new JTable(modeloTabla);
        tabla.setRowHeight(22);
        tabla.setAutoCreateRowSorter(true);

        JButton btnBuscar = new JButton("Buscar");
        JButton btnTodos = new JButton("Mostrar todos");
        btnBuscar.addActionListener(e -> cargarTabla());
        btnTodos.addActionListener(e -> { txtBuscar.setText(""); cargarTabla(); });
        txtBuscar.addActionListener(e -> cargarTabla());

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        barra.add(new JLabel("Buscar por nombre o número:"));
        barra.add(txtBuscar);
        barra.add(btnBuscar);
        barra.add(btnTodos);

        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.add(barra, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        panel.add(lblLectura, BorderLayout.SOUTH);
        return envolver("Consultar contactos", panel);
    }

    private void cargarTabla() {
        try {
            List<Contacto> lista = repo.leerTodos();
            String filtro = txtBuscar.getText().trim().toLowerCase();
            modeloTabla.setRowCount(0);
            int mostrados = 0;
            for (Contacto c : lista) {
                if (filtro.isEmpty()
                        || c.getNombre().toLowerCase().contains(filtro)
                        || c.getNumero().contains(filtro)) {
                    modeloTabla.addRow(new Object[]{c.getNombre(), c.getNumero()});
                    mostrados++;
                }
            }
            lblLectura.setText("Contactos mostrados: " + mostrados + " de " + lista.size());
        } catch (IOException ex) {
            error("No se pudo leer el archivo:\n" + ex.getMessage(), "Error de archivo");
        }
    }

    private JPanel crearPanelUpdate() {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = nuevasRestricciones();
        agregarCampo(form, c, 0, "Nombre del contacto:", txtNombreActualizar);
        agregarCampo(form, c, 1, "Nuevo número:", txtNumeroActualizar);

        JButton btnCargar = new JButton("Cargar número actual");
        JButton btnActualizar = new JButton("Actualizar número");
        btnCargar.addActionListener(e -> cargarNumeroActual());
        btnActualizar.addActionListener(e -> actualizar());
        JPanel botones = new JPanel(new GridLayout(1, 2, 8, 0));
        botones.add(btnCargar);
        botones.add(btnActualizar);

        c.gridx = 0; c.gridy = 2; c.gridwidth = 2; c.anchor = GridBagConstraints.CENTER;
        form.add(botones, c);
        return envolver("Actualizar el número de un contacto", form);
    }

    private void cargarNumeroActual() {
        try {
            Optional<Contacto> c = repo.buscar(txtNombreActualizar.getText());
            if (c.isPresent()) {
                txtNumeroActualizar.setText(c.get().getNumero());
            } else {
                error("No existe un contacto con ese nombre.", "No encontrado");
            }
        } catch (IOException ex) {
            error("No se pudo leer el archivo:\n" + ex.getMessage(), "Error de archivo");
        }
    }

    private void actualizar() {
        try {
            repo.actualizarNumero(txtNombreActualizar.getText(), txtNumeroActualizar.getText());
            mensaje("Número actualizado correctamente.");
            limpiar(txtNombreActualizar, txtNumeroActualizar);
            actualizarEstado();
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage(), "No se pudo actualizar");
        } catch (IOException ex) {
            error("No se pudo escribir en el archivo:\n" + ex.getMessage(), "Error de archivo");
        }
    }

    private JPanel crearPanelDelete() {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = nuevasRestricciones();
        agregarCampo(form, c, 0, "Nombre del contacto:", txtNombreEliminar);

        JButton btn = new JButton("Eliminar contacto");
        btn.addActionListener(e -> eliminar());
        c.gridx = 0; c.gridy = 1; c.gridwidth = 2; c.anchor = GridBagConstraints.CENTER;
        form.add(btn, c);
        return envolver("Eliminar un contacto", form);
    }

    private void eliminar() {
        String nombre = txtNombreEliminar.getText().trim();
        if (nombre.isEmpty()) {
            error("Escriba el nombre del contacto a eliminar.", "Datos no válidos");
            return;
        }
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Eliminar el contacto \"" + nombre + "\"?", "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            repo.eliminar(nombre);
            mensaje("Contacto eliminado.");
            limpiar(txtNombreEliminar);
            actualizarEstado();
        } catch (IllegalArgumentException ex) {
            error(ex.getMessage(), "No se pudo eliminar");
        } catch (IOException ex) {
            error("No se pudo escribir en el archivo:\n" + ex.getMessage(), "Error de archivo");
        }
    }

    private void pestanaCambiada(ChangeEvent e) {
        if (pestanas.getSelectedIndex() == 1) {
            cargarTabla();
        }
    }

    private void actualizarEstado() {
        try {
            int total = repo.leerTodos().size();
            lblEstado.setText("Archivo: " + repo.getArchivo().toAbsolutePath()
                    + "   |   Contactos: " + total);
        } catch (IOException ex) {
            lblEstado.setText("No se pudo leer el archivo: " + ex.getMessage());
        }
        if (pestanas.getSelectedIndex() == 1) {
            cargarTabla();
        }
    }

    private static GridBagConstraints nuevasRestricciones() {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        return c;
    }

    private static void agregarCampo(JPanel p, GridBagConstraints c, int fila, String etiqueta, JTextField campo) {
        c.gridwidth = 1;
        c.gridx = 0; c.gridy = fila; c.weightx = 0; c.fill = GridBagConstraints.NONE;
        p.add(new JLabel(etiqueta), c);
        c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        p.add(campo, c);
    }

    private static JPanel envolver(String titulo, JPanel contenido) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(titulo),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        p.add(contenido, BorderLayout.CENTER);
        return p;
    }

    private static void limpiar(JTextField... campos) {
        for (JTextField f : campos) f.setText("");
    }

    private void mensaje(String texto) {
        JOptionPane.showMessageDialog(this, texto, "Operación exitosa", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String texto, String titulo) {
        JOptionPane.showMessageDialog(this, texto, titulo, JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        Path archivo = Paths.get(args.length > 0 ? args[0] : ARCHIVO_POR_DEFECTO);
        SwingUtilities.invokeLater(() -> new VentanaContactos(archivo).setVisible(true));
    }
}
