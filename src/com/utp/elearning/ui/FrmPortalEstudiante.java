package com.utp.elearning.ui;

import com.utp.elearning.exception.ContenidoInvalidoException;
import com.utp.elearning.exception.CursoNoEncontradoException;
import com.utp.elearning.exception.InscripcionDuplicadaException;
import com.utp.elearning.exception.PersistenciaException;
import com.utp.elearning.exception.ProgresoNoDisponibleException;
import com.utp.elearning.model.contenido.ComponenteCurso;
import com.utp.elearning.model.contenido.Curso;
import com.utp.elearning.model.contenido.Examen;
import com.utp.elearning.model.contenido.Leccion;
import com.utp.elearning.model.contenido.Modulo;
import com.utp.elearning.model.notificacion.Notificacion;
import com.utp.elearning.model.progreso.ProgresoCurso;
import com.utp.elearning.model.progreso.ProgresoMemento;
import com.utp.elearning.model.usuario.Estudiante;
import com.utp.elearning.service.PortalEstudianteFacade;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JTree;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;

/**
 * Vista del Estudiante: interactúa únicamente con PortalEstudianteFacade (Patrón Facade).
 */
public class FrmPortalEstudiante extends JFrame {

    private final PortalEstudianteFacade facade;
    private final String idEstudiante;

    private JLabel lblBienvenida;
    private JLabel lblNotificacionesBadge;

    // Tab Catálogo
    private JTable tblCatalogo;
    private DefaultTableModel modeloCatalogo;

    // Tab Mis Cursos (Composite + Memento)
    private JComboBox<Curso> cboMisCursos;
    private JTree arbolCurso;
    private JPanel panelContenidoDinamico;
    private CardLayout cardContenido;

    // Subpaneles de contenido
    private JLabel lblTituloLeccion;
    private JLabel lblMetaLeccion;
    private JTextArea txtContenidoLeccion;
    private JButton btnCompletarLeccion;

    private JLabel lblTituloExamen;
    private JLabel lblPreguntaExamen;
    private JPanel panelOpcionesExamen;
    private ButtonGroup grupoOpciones;
    private JButton btnEnviarExamen;

    // Panel Memento / Progreso
    private JProgressBar barraProgreso;
    private JLabel lblEstadoProgreso;
    private JTextField txtEtiquetaMemento;
    private DefaultListModel<ProgresoMemento> modeloHistorialMemento;

    // Panel Observer (Notificaciones)
    private DefaultListModel<Notificacion> modeloNotificaciones;

    private ComponenteCurso elementoSeleccionado;

    public FrmPortalEstudiante(PortalEstudianteFacade facade, String idEstudiante) {
        this.facade = facade;
        this.idEstudiante = idEstudiante;
        inicializarComponentes();
        registrarReceptorEnVivo();
        refrescarTodo();
    }

    private void registrarReceptorEnVivo() {
        Estudiante est = facade.buscarEstudiante(idEstudiante);
        if (est != null) {
            est.setReceptorUI(() -> SwingUtilities.invokeLater(this::refrescarTodo));
        }
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                Estudiante actual = facade.buscarEstudiante(idEstudiante);
                if (actual != null) {
                    actual.setReceptorUI(null);
                }
            }
        });
    }

    private void inicializarComponentes() {
        Estudiante est = facade.buscarEstudiante(idEstudiante);
        String nombre = est != null ? est.getNombre() : "Estudiante";
        setTitle("Portal del Estudiante - " + nombre);
        setSize(1060, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel raiz = new JPanel(new BorderLayout(10, 10));
        raiz.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Barra superior
        JPanel barraSuperior = new JPanel(new BorderLayout());
        lblBienvenida = new JLabel("Bienvenido(a), " + nombre);
        lblBienvenida.setFont(new Font("SansSerif", Font.BOLD, 16));

        JPanel panelDerSup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        lblNotificacionesBadge = new JLabel("Notificaciones: 0");
        lblNotificacionesBadge.setForeground(new Color(180, 30, 30));
        lblNotificacionesBadge.setFont(new Font("SansSerif", Font.BOLD, 13));
        JButton btnRefrescar = new JButton("Actualizar Vista");
        btnRefrescar.addActionListener(e -> refrescarTodo());
        panelDerSup.add(lblNotificacionesBadge);
        panelDerSup.add(btnRefrescar);

        barraSuperior.add(lblBienvenida, BorderLayout.WEST);
        barraSuperior.add(panelDerSup, BorderLayout.EAST);
        raiz.add(barraSuperior, BorderLayout.NORTH);

        // Split principal: izquierda pestañas, derecha notificaciones Observer en vivo
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("1. Catálogo e Inscripción", crearPanelCatalogo());
        pestanas.addTab("2. Mis Cursos y Progreso (Composite + Memento)", crearPanelAprendizaje());

        JPanel panelObserver = crearPanelNotificaciones();
        panelObserver.setPreferredSize(new Dimension(310, 0));

        JSplitPane splitPrincipal = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, pestanas, panelObserver);
        splitPrincipal.setResizeWeight(0.72);
        raiz.add(splitPrincipal, BorderLayout.CENTER);

        setContentPane(raiz);
    }

    private JPanel crearPanelCatalogo() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modeloCatalogo = new DefaultTableModel(
                new Object[]{"ID", "Código", "Curso", "Ciclo", "Docente", "Duración", "Estado"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblCatalogo = new JTable(modeloCatalogo);
        tblCatalogo.getColumnModel().getColumn(0).setMinWidth(0);
        tblCatalogo.getColumnModel().getColumn(0).setMaxWidth(0);

        JButton btnInscribirse = new JButton("Inscribirse en el Curso Seleccionado");
        btnInscribirse.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnInscribirse.addActionListener(e -> inscribirCursoSeleccionado());

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pie.add(btnInscribirse);

        panel.add(new JScrollPane(tblCatalogo), BorderLayout.CENTER);
        panel.add(pie, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPanelAprendizaje() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Selector de curso inscrito
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        top.add(new JLabel("Curso inscrito:"));
        cboMisCursos = new JComboBox<>();
        cboMisCursos.setPreferredSize(new Dimension(380, 28));
        cboMisCursos.addActionListener(e -> cargarCursoSeleccionado());
        top.add(cboMisCursos);
        panel.add(top, BorderLayout.NORTH);

        // Árbol Composite a la izquierda
        arbolCurso = new JTree(new DefaultMutableTreeNode("Seleccione un curso"));
        arbolCurso.addTreeSelectionListener(e -> manejarSeleccionArbol());
        JScrollPane scrollArbol = new JScrollPane(arbolCurso);
        scrollArbol.setPreferredSize(new Dimension(280, 0));
        scrollArbol.setBorder(BorderFactory.createTitledBorder("Estructura (Composite)"));

        // Panel derecho: visor de lección/examen + panel Memento abajo
        cardContenido = new CardLayout();
        panelContenidoDinamico = new JPanel(cardContenido);

        JPanel panelVacio = new JPanel(new BorderLayout());
        panelVacio.add(new JLabel("Selecciona una Lección o Examen del árbol.", JLabel.CENTER), BorderLayout.CENTER);

        panelContenidoDinamico.add(panelVacio, "VACIO");
        panelContenidoDinamico.add(crearSubpanelLeccion(), "LECCION");
        panelContenidoDinamico.add(crearSubpanelExamen(), "EXAMEN");

        JPanel panelMemento = crearPanelMemento();

        JSplitPane splitDerecho = new JSplitPane(JSplitPane.VERTICAL_SPLIT, panelContenidoDinamico, panelMemento);
        splitDerecho.setResizeWeight(0.58);

        JSplitPane splitAprendizaje = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollArbol, splitDerecho);
        splitAprendizaje.setResizeWeight(0.38);

        panel.add(splitAprendizaje, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearSubpanelLeccion() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createTitledBorder("Visor de Lección"));

        JPanel header = new JPanel(new GridLayout(2, 1));
        lblTituloLeccion = new JLabel("-");
        lblTituloLeccion.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblMetaLeccion = new JLabel("-");
        header.add(lblTituloLeccion);
        header.add(lblMetaLeccion);

        txtContenidoLeccion = new JTextArea();
        txtContenidoLeccion.setLineWrap(true);
        txtContenidoLeccion.setWrapStyleWord(true);
        txtContenidoLeccion.setEditable(false);

        btnCompletarLeccion = new JButton("Marcar Lección como Completada");
        btnCompletarLeccion.addActionListener(e -> completarLeccionActual());

        p.add(header, BorderLayout.NORTH);
        p.add(new JScrollPane(txtContenidoLeccion), BorderLayout.CENTER);
        p.add(btnCompletarLeccion, BorderLayout.SOUTH);
        return p;
    }

    private JPanel crearSubpanelExamen() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createTitledBorder("Evaluación en Línea"));

        JPanel header = new JPanel(new GridLayout(2, 1, 4, 4));
        lblTituloExamen = new JLabel("-");
        lblTituloExamen.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblPreguntaExamen = new JLabel("-");
        header.add(lblTituloExamen);
        header.add(lblPreguntaExamen);

        panelOpcionesExamen = new JPanel(new GridLayout(0, 1, 5, 5));
        grupoOpciones = new ButtonGroup();

        btnEnviarExamen = new JButton("Enviar Respuesta");
        btnEnviarExamen.addActionListener(e -> enviarExamenActual());

        p.add(header, BorderLayout.NORTH);
        p.add(new JScrollPane(panelOpcionesExamen), BorderLayout.CENTER);
        p.add(btnEnviarExamen, BorderLayout.SOUTH);
        return p;
    }

    private JPanel crearPanelMemento() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createTitledBorder("Progreso y Puntos de Restauración (Patrón Memento)"));

        JPanel sup = new JPanel(new GridLayout(2, 1, 4, 4));
        barraProgreso = new JProgressBar(0, 100);
        barraProgreso.setStringPainted(true);
        lblEstadoProgreso = new JLabel("Avance: 0% | Último elemento: Sin iniciar");
        sup.add(barraProgreso);
        sup.add(lblEstadoProgreso);

        modeloHistorialMemento = new DefaultListModel<>();
        JList<ProgresoMemento> lstMementos = new JList<>(modeloHistorialMemento);

        JPanel controles = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        txtEtiquetaMemento = new JTextField(12);
        txtEtiquetaMemento.setToolTipText("Etiqueta del punto guardado");
        JButton btnGuardar = new JButton("Guardar Punto");
        btnGuardar.addActionListener(e -> guardarMementoActual());

        JButton btnRestaurar = new JButton("Restaurar Último Punto");
        btnRestaurar.addActionListener(e -> restaurarUltimoMemento());

        controles.add(new JLabel("Etiqueta:"));
        controles.add(txtEtiquetaMemento);
        controles.add(btnGuardar);
        controles.add(btnRestaurar);

        p.add(sup, BorderLayout.NORTH);
        p.add(new JScrollPane(lstMementos), BorderLayout.CENTER);
        p.add(controles, BorderLayout.SOUTH);
        return p;
    }

    private JPanel crearPanelNotificaciones() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createTitledBorder("Notificaciones en Vivo (Patrón Observer)"));

        modeloNotificaciones = new DefaultListModel<>();
        JList<Notificacion> lstNotificaciones = new JList<>(modeloNotificaciones);

        JButton btnMarcarLeidas = new JButton("Marcar todas como leídas");
        btnMarcarLeidas.addActionListener(e -> {
            try {
                facade.marcarNotificacionesLeidas(idEstudiante);
                refrescarNotificaciones();
            } catch (PersistenciaException ex) {
                mostrarError(ex.getMessage());
            }
        });

        p.add(new JScrollPane(lstNotificaciones), BorderLayout.CENTER);
        p.add(btnMarcarLeidas, BorderLayout.SOUTH);
        return p;
    }

    private void refrescarTodo() {
        refrescarCatalogo();
        refrescarMisCursos();
        refrescarNotificaciones();
    }

    private void refrescarCatalogo() {
        modeloCatalogo.setRowCount(0);
        for (Curso c : facade.listarCursosDisponibles()) {
            String estado = facade.estaInscrito(idEstudiante, c.getId()) ? "Inscrito" : "Disponible";
            modeloCatalogo.addRow(new Object[]{
                c.getId(),
                c.getCodigo(),
                c.getTitulo(),
                c.getCiclo(),
                c.getNombreDocente(),
                c.getDuracionMinutos() + " min",
                estado
            });
        }
    }

    private void refrescarMisCursos() {
        Curso previamenteSeleccionado = (Curso) cboMisCursos.getSelectedItem();
        cboMisCursos.removeAllItems();
        List<Curso> inscritos = facade.listarCursosInscritos(idEstudiante);
        for (Curso c : inscritos) {
            cboMisCursos.addItem(c);
        }
        if (previamenteSeleccionado != null) {
            for (int i = 0; i < cboMisCursos.getItemCount(); i++) {
                if (cboMisCursos.getItemAt(i).getId().equals(previamenteSeleccionado.getId())) {
                    cboMisCursos.setSelectedIndex(i);
                    break;
                }
            }
        }
        cargarCursoSeleccionado();
    }

    private void refrescarNotificaciones() {
        modeloNotificaciones.clear();
        for (Notificacion n : facade.obtenerNotificaciones(idEstudiante)) {
            modeloNotificaciones.addElement(n);
        }
        Estudiante est = facade.buscarEstudiante(idEstudiante);
        int noLeidas = est != null ? est.contarNotificacionesNoLeidas() : 0;
        lblNotificacionesBadge.setText("Notificaciones sin leer: " + noLeidas);
    }

    private void inscribirCursoSeleccionado() {
        int fila = tblCatalogo.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un curso de la tabla.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String idCurso = (String) modeloCatalogo.getValueAt(fila, 0);
        try {
            facade.inscribirEstudiante(idEstudiante, idCurso);
            JOptionPane.showMessageDialog(this, "Inscripción exitosa. Ya estás suscrito a notificaciones del curso.");
            refrescarTodo();
        } catch (InscripcionDuplicadaException | CursoNoEncontradoException | PersistenciaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void cargarCursoSeleccionado() {
        Curso curso = (Curso) cboMisCursos.getSelectedItem();
        elementoSeleccionado = null;
        cardContenido.show(panelContenidoDinamico, "VACIO");

        if (curso == null) {
            arbolCurso.setModel(new DefaultTreeModel(new DefaultMutableTreeNode("Sin cursos inscritos")));
            barraProgreso.setValue(0);
            lblEstadoProgreso.setText("Avance: 0%");
            modeloHistorialMemento.clear();
            return;
        }

        try {
            ProgresoCurso progreso = facade.obtenerProgreso(idEstudiante, curso.getId());
            DefaultMutableTreeNode raiz = new DefaultMutableTreeNode(new NodoArbol(curso, false));
            for (Modulo m : curso.getModulos()) {
                DefaultMutableTreeNode nodoMod = new DefaultMutableTreeNode(new NodoArbol(m, false));
                for (ComponenteCurso hijo : m.obtenerHijos()) {
                    boolean completado = progreso.estaCompletado(hijo.getId());
                    nodoMod.add(new DefaultMutableTreeNode(new NodoArbol(hijo, completado)));
                }
                raiz.add(nodoMod);
            }
            arbolCurso.setModel(new DefaultTreeModel(raiz));
            for (int i = 0; i < arbolCurso.getRowCount(); i++) {
                arbolCurso.expandRow(i);
            }
            actualizarVistaProgreso(curso, progreso);
        } catch (CursoNoEncontradoException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void actualizarVistaProgreso(Curso curso, ProgresoCurso progreso) {
        int pct = (int) Math.round(progreso.getPorcentajeAvance());
        barraProgreso.setValue(pct);
        Double notaFinalCurso = curso.getCalificacionFinal(idEstudiante);
        String textoNota = notaFinalCurso != null
                ? String.format(" | Nota Final Docente: %.2f/20", notaFinalCurso)
                : (progreso.getNotaObtenida() != null
                ? String.format(" | Último Examen: %.2f/20", progreso.getNotaObtenida())
                : "");

        lblEstadoProgreso.setText(String.format(
                "Avance: %d%% | Último: %s%s",
                pct,
                progreso.getUltimoElementoTitulo(),
                textoNota
        ));

        modeloHistorialMemento.clear();
        for (ProgresoMemento m : facade.listarPuntosGuardados(idEstudiante, curso.getId())) {
            modeloHistorialMemento.addElement(m);
        }
    }

    private void manejarSeleccionArbol() {
        DefaultMutableTreeNode nodo = (DefaultMutableTreeNode) arbolCurso.getLastSelectedPathComponent();
        if (nodo == null || !(nodo.getUserObject() instanceof NodoArbol)) {
            return;
        }
        ComponenteCurso comp = ((NodoArbol) nodo.getUserObject()).componente;
        elementoSeleccionado = comp;

        if (comp instanceof Leccion) {
            Leccion l = (Leccion) comp;
            lblTituloLeccion.setText(l.getTitulo());
            lblMetaLeccion.setText("Tipo: " + l.getTipoMultimedia() + " | Duración: " + l.getDuracionMinutos() + " min");
            txtContenidoLeccion.setText(l.getContenido());
            cardContenido.show(panelContenidoDinamico, "LECCION");
        } else if (comp instanceof Examen) {
            Examen ex = (Examen) comp;
            lblTituloExamen.setText(ex.getTitulo() + " (Máx: " + ex.getPuntajeMaximo() + " pts)");
            lblPreguntaExamen.setText("<html>" + ex.getPregunta() + "</html>");
            panelOpcionesExamen.removeAll();
            grupoOpciones = new ButtonGroup();
            List<String> opciones = ex.getOpciones();
            for (int i = 0; i < opciones.size(); i++) {
                JRadioButton rb = new JRadioButton(opciones.get(i));
                rb.setActionCommand(String.valueOf(i));
                grupoOpciones.add(rb);
                panelOpcionesExamen.add(rb);
            }
            panelOpcionesExamen.revalidate();
            panelOpcionesExamen.repaint();
            cardContenido.show(panelContenidoDinamico, "EXAMEN");
        } else {
            cardContenido.show(panelContenidoDinamico, "VACIO");
        }
    }

    private void completarLeccionActual() {
        Curso curso = (Curso) cboMisCursos.getSelectedItem();
        if (curso == null || !(elementoSeleccionado instanceof Leccion)) {
            return;
        }
        try {
            facade.completarLeccion(idEstudiante, curso.getId(), elementoSeleccionado.getId());
            cargarCursoSeleccionado();
            JOptionPane.showMessageDialog(this, "Lección completada.");
        } catch (CursoNoEncontradoException | ContenidoInvalidoException | PersistenciaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void enviarExamenActual() {
        Curso curso = (Curso) cboMisCursos.getSelectedItem();
        if (curso == null || !(elementoSeleccionado instanceof Examen)) {
            return;
        }
        if (grupoOpciones.getSelection() == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una respuesta antes de enviar.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int indice = Integer.parseInt(grupoOpciones.getSelection().getActionCommand());
        try {
            double puntaje = facade.rendirExamen(idEstudiante, curso.getId(), elementoSeleccionado.getId(), indice);
            cargarCursoSeleccionado();
            JOptionPane.showMessageDialog(this, String.format("Examen evaluado. Nota obtenida: %.2f", puntaje));
        } catch (CursoNoEncontradoException | ContenidoInvalidoException | PersistenciaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void guardarMementoActual() {
        Curso curso = (Curso) cboMisCursos.getSelectedItem();
        if (curso == null) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar un curso inscrito.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            String etiqueta = txtEtiquetaMemento.getText().trim();
            if (etiqueta.isEmpty()) {
                etiqueta = "Checkpoint manual";
            }
            facade.guardarPuntoProgreso(idEstudiante, curso.getId(), etiqueta);
            txtEtiquetaMemento.setText("");
            cargarCursoSeleccionado();
            JOptionPane.showMessageDialog(this, "Punto de progreso guardado con patrón Memento.");
        } catch (CursoNoEncontradoException | PersistenciaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void restaurarUltimoMemento() {
        Curso curso = (Curso) cboMisCursos.getSelectedItem();
        if (curso == null) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar un curso inscrito.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            facade.restaurarUltimoProgreso(idEstudiante, curso.getId());
            cargarCursoSeleccionado();
            JOptionPane.showMessageDialog(this, "Progreso restaurado al último punto guardado.");
        } catch (ProgresoNoDisponibleException | CursoNoEncontradoException | PersistenciaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Validación / Error", JOptionPane.ERROR_MESSAGE);
    }

    private static class NodoArbol {

        private final ComponenteCurso componente;
        private final boolean completado;

        NodoArbol(ComponenteCurso componente, boolean completado) {
            this.componente = componente;
            this.completado = completado;
        }

        @Override
        public String toString() {
            String prefijo = completado ? "[✓] " : "";
            return prefijo + componente.obtenerResumen();
        }
    }
}
