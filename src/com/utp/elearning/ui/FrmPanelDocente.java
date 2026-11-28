package com.utp.elearning.ui;

import com.utp.elearning.exception.ContenidoInvalidoException;
import com.utp.elearning.exception.CursoNoEncontradoException;
import com.utp.elearning.exception.PersistenciaException;
import com.utp.elearning.model.contenido.ComponenteCurso;
import com.utp.elearning.model.contenido.Curso;
import com.utp.elearning.model.contenido.Modulo;
import com.utp.elearning.model.progreso.ProgresoCurso;
import com.utp.elearning.model.usuario.Docente;
import com.utp.elearning.model.usuario.Estudiante;
import com.utp.elearning.service.GestorDocenteService;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Arrays;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JTree;
import javax.swing.table.DefaultTableModel;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;

public class FrmPanelDocente extends JFrame {

    private final GestorDocenteService docenteService;
    private final Docente docente;

    private DefaultListModel<Curso> modeloCursos;
    private JList<Curso> lstCursos;
    private JTree arbolEstructura;
    private JLabel lblResumenCurso;

    // Tab Crear/Clonar Curso
    private JTextField txtCodigoCurso;
    private JTextField txtTituloCurso;
    private JTextField txtCicloCurso;
    private JTextField txtDescCurso;
    private JTextField txtNuevoCicloClon;

    // Tab Módulos y Contenido
    private JTextField txtTituloModulo;
    private JComboBox<Modulo> cboModulosCurso;
    private JTextField txtTituloLeccion;
    private JComboBox<String> cboTipoMultimedia;
    private JTextField txtDuracionLeccion;
    private JTextArea txtContenidoLeccion;

    private JTextField txtTituloExamen;
    private JTextField txtDuracionExamen;
    private JTextField txtPreguntaExamen;
    private JTextField txtOpc1;
    private JTextField txtOpc2;
    private JTextField txtOpc3;
    private JComboBox<String> cboRespuestaCorrecta;

    // Tab Rendimiento
    private DefaultTableModel modeloRendimiento;
    private JTable tblRendimiento;
    private JTextField txtNotaFinal;

    public FrmPanelDocente(GestorDocenteService docenteService, Docente docente) {
        this.docenteService = docenteService;
        this.docente = docente;
        inicializarComponentes();
        refrescarListaCursos();
    }

    private void inicializarComponentes() {
        setTitle("Panel Docente - " + docente.getNombre());
        setSize(1080, 680);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel raiz = new JPanel(new BorderLayout(10, 10));
        raiz.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel lblHeader = new JLabel("Gestión Académica Docente: " + docente.getNombre() + " (" + docente.getEspecialidad() + ")");
        lblHeader.setFont(new Font("SansSerif", Font.BOLD, 16));
        raiz.add(lblHeader, BorderLayout.NORTH);

        // Panel izquierdo: Cursos + Árbol Composite
        JPanel panelIzq = new JPanel(new BorderLayout(8, 8));
        panelIzq.setPreferredSize(new Dimension(360, 0));

        modeloCursos = new DefaultListModel<>();
        lstCursos = new JList<>(modeloCursos);
        lstCursos.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarDetallesCursoSeleccionado();
            }
        });

        JScrollPane scrollLista = new JScrollPane(lstCursos);
        scrollLista.setBorder(BorderFactory.createTitledBorder("Cursos Registrados"));

        arbolEstructura = new JTree(new DefaultMutableTreeNode("Seleccione un curso"));
        JScrollPane scrollArbol = new JScrollPane(arbolEstructura);
        scrollArbol.setBorder(BorderFactory.createTitledBorder("Estructura Jerárquica (Composite)"));

        lblResumenCurso = new JLabel("Seleccione un curso para ver el detalle.");
        lblResumenCurso.setFont(new Font("SansSerif", Font.PLAIN, 11));

        JSplitPane splitIzq = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scrollLista, scrollArbol);
        splitIzq.setResizeWeight(0.45);
        panelIzq.add(splitIzq, BorderLayout.CENTER);
        panelIzq.add(lblResumenCurso, BorderLayout.SOUTH);

        // Panel derecho: Pestañas de gestión
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("1. Crear / Clonar Curso (Factory + Prototype)", crearTabCursos());
        pestanas.addTab("2. Módulos y Contenidos (Composite + Observer)", crearTabContenido());
        pestanas.addTab("3. Rendimiento y Notas (Observer)", crearTabRendimiento());

        JSplitPane splitPrincipal = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelIzq, pestanas);
        splitPrincipal.setResizeWeight(0.35);
        raiz.add(splitPrincipal, BorderLayout.CENTER);

        setContentPane(raiz);
    }

    private JPanel crearTabCursos() {
        JPanel contenedor = new JPanel(new GridLayout(2, 1, 12, 12));
        contenedor.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Crear curso (Factory Method)
        JPanel pCrear = new JPanel(new BorderLayout(8, 8));
        pCrear.setBorder(BorderFactory.createTitledBorder("Crear Nuevo Curso (Factory Method)"));

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        txtCodigoCurso = new JTextField();
        txtTituloCurso = new JTextField();
        txtCicloCurso = new JTextField("2026-I");
        txtDescCurso = new JTextField();

        form.add(new JLabel("Código (ej. ARQ-201):"));
        form.add(txtCodigoCurso);
        form.add(new JLabel("Título del Curso:"));
        form.add(txtTituloCurso);
        form.add(new JLabel("Ciclo Académico:"));
        form.add(txtCicloCurso);
        form.add(new JLabel("Descripción:"));
        form.add(txtDescCurso);

        JButton btnCrearCurso = new JButton("Crear Curso con Factory Method");
        btnCrearCurso.addActionListener(e -> accionCrearCurso());

        pCrear.add(form, BorderLayout.CENTER);
        pCrear.add(btnCrearCurso, BorderLayout.SOUTH);

        // Clonar curso (Prototype)
        JPanel pClonar = new JPanel(new BorderLayout(8, 8));
        pClonar.setBorder(BorderFactory.createTitledBorder("Duplicar Curso Base para Nuevo Ciclo (Prototype)"));

        JPanel formClon = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 15));
        formClon.add(new JLabel("Nuevo Ciclo para el curso seleccionado a la izquierda:"));
        txtNuevoCicloClon = new JTextField("2026-II", 12);
        formClon.add(txtNuevoCicloClon);

        JTextArea infoPrototype = new JTextArea(
                "El patrón Prototype realiza una copia profunda de todos los módulos, lecciones y exámenes\n"
                + "del curso seleccionado hacia el nuevo ciclo académico, iniciando sin estudiantes inscritos."
        );
        infoPrototype.setEditable(false);
        infoPrototype.setOpaque(false);

        JButton btnClonar = new JButton("Clonar Curso Seleccionado (Prototype)");
        btnClonar.addActionListener(e -> accionClonarCurso());

        pClonar.add(formClon, BorderLayout.NORTH);
        pClonar.add(infoPrototype, BorderLayout.CENTER);
        pClonar.add(btnClonar, BorderLayout.SOUTH);

        contenedor.add(pCrear);
        contenedor.add(pClonar);
        return contenedor;
    }

    private JPanel crearTabContenido() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Agregar módulo
        JPanel pModulo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        pModulo.setBorder(BorderFactory.createTitledBorder("Paso 1: Agregar Módulo al Curso Seleccionado"));
        txtTituloModulo = new JTextField(22);
        JButton btnAgregarMod = new JButton("Agregar Módulo");
        btnAgregarMod.addActionListener(e -> accionAgregarModulo());
        pModulo.add(new JLabel("Título Módulo:"));
        pModulo.add(txtTituloModulo);
        pModulo.add(btnAgregarMod);

        // Selector de módulo destino + subtabs Lección / Examen
        JPanel pDestino = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        pDestino.add(new JLabel("Paso 2: Seleccione Módulo destino:"));
        cboModulosCurso = new JComboBox<>();
        cboModulosCurso.setPreferredSize(new Dimension(320, 26));
        pDestino.add(cboModulosCurso);

        JTabbedPane tabsElemento = new JTabbedPane();

        // Lección
        JPanel pLeccion = new JPanel(new BorderLayout(8, 8));
        JPanel formLec = new JPanel(new GridLayout(3, 2, 6, 6));
        txtTituloLeccion = new JTextField();
        cboTipoMultimedia = new JComboBox<>(new String[]{"Video HD", "PDF Interactivo", "Lectura"});
        txtDuracionLeccion = new JTextField("15");
        formLec.add(new JLabel("Título Lección:"));
        formLec.add(txtTituloLeccion);
        formLec.add(new JLabel("Tipo Multimedia:"));
        formLec.add(cboTipoMultimedia);
        formLec.add(new JLabel("Duración (min):"));
        formLec.add(txtDuracionLeccion);

        txtContenidoLeccion = new JTextArea(4, 30);
        txtContenidoLeccion.setLineWrap(true);
        txtContenidoLeccion.setWrapStyleWord(true);
        JScrollPane scrollLec = new JScrollPane(txtContenidoLeccion);
        scrollLec.setBorder(BorderFactory.createTitledBorder("Contenido de la Lección"));

        JButton btnPublicarLeccion = new JButton("Publicar Lección (Factory + Observer)");
        btnPublicarLeccion.addActionListener(e -> accionPublicarLeccion());

        pLeccion.add(formLec, BorderLayout.NORTH);
        pLeccion.add(scrollLec, BorderLayout.CENTER);
        pLeccion.add(btnPublicarLeccion, BorderLayout.SOUTH);

        // Examen
        JPanel pExamen = new JPanel(new BorderLayout(8, 8));
        JPanel formExa = new JPanel(new GridLayout(7, 2, 6, 6));
        txtTituloExamen = new JTextField();
        txtDuracionExamen = new JTextField("15");
        txtPreguntaExamen = new JTextField();
        txtOpc1 = new JTextField();
        txtOpc2 = new JTextField();
        txtOpc3 = new JTextField();
        cboRespuestaCorrecta = new JComboBox<>(new String[]{"Opción 1", "Opción 2", "Opción 3"});

        formExa.add(new JLabel("Título Examen:"));
        formExa.add(txtTituloExamen);
        formExa.add(new JLabel("Duración (min):"));
        formExa.add(txtDuracionExamen);
        formExa.add(new JLabel("Pregunta:"));
        formExa.add(txtPreguntaExamen);
        formExa.add(new JLabel("Opción 1:"));
        formExa.add(txtOpc1);
        formExa.add(new JLabel("Opción 2:"));
        formExa.add(txtOpc2);
        formExa.add(new JLabel("Opción 3:"));
        formExa.add(txtOpc3);
        formExa.add(new JLabel("Respuesta Correcta:"));
        formExa.add(cboRespuestaCorrecta);

        JButton btnPublicarExamen = new JButton("Publicar Examen (Factory + Observer)");
        btnPublicarExamen.addActionListener(e -> accionPublicarExamen());

        pExamen.add(formExa, BorderLayout.CENTER);
        pExamen.add(btnPublicarExamen, BorderLayout.SOUTH);

        tabsElemento.addTab("Nueva Lección", pLeccion);
        tabsElemento.addTab("Nuevo Examen", pExamen);

        JPanel pCentro = new JPanel(new BorderLayout(8, 8));
        pCentro.add(pDestino, BorderLayout.NORTH);
        pCentro.add(tabsElemento, BorderLayout.CENTER);

        panel.add(pModulo, BorderLayout.NORTH);
        panel.add(pCentro, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearTabRendimiento() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modeloRendimiento = new DefaultTableModel(
                new Object[]{"ID Estudiante", "Estudiante", "Avance %", "Nota Autoevaluación", "Nota Final Docente"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblRendimiento = new JTable(modeloRendimiento);

        JPanel pCalificar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 5));
        pCalificar.add(new JLabel("Nota Final (0 - 20):"));
        txtNotaFinal = new JTextField(6);
        JButton btnCalificar = new JButton("Publicar Calificación (Notifica por Observer)");
        btnCalificar.addActionListener(e -> accionCalificarEstudiante());
        JButton btnRefrescarTabla = new JButton("Refrescar");
        btnRefrescarTabla.addActionListener(e -> cargarDetallesCursoSeleccionado());
        pCalificar.add(txtNotaFinal);
        pCalificar.add(btnCalificar);
        pCalificar.add(btnRefrescarTabla);

        panel.add(new JScrollPane(tblRendimiento), BorderLayout.CENTER);
        panel.add(pCalificar, BorderLayout.SOUTH);
        return panel;
    }

    private void refrescarListaCursos() {
        Curso seleccionado = lstCursos.getSelectedValue();
        modeloCursos.clear();
        for (Curso c : docenteService.listarTodosLosCursos()) {
            modeloCursos.addElement(c);
        }
        if (seleccionado != null) {
            for (int i = 0; i < modeloCursos.size(); i++) {
                if (modeloCursos.get(i).getId().equals(seleccionado.getId())) {
                    lstCursos.setSelectedIndex(i);
                    break;
                }
            }
        } else if (!modeloCursos.isEmpty()) {
            lstCursos.setSelectedIndex(0);
        }
        cargarDetallesCursoSeleccionado();
    }

    private void cargarDetallesCursoSeleccionado() {
        Curso curso = lstCursos.getSelectedValue();
        cboModulosCurso.removeAllItems();
        modeloRendimiento.setRowCount(0);

        if (curso == null) {
            arbolEstructura.setModel(new DefaultTreeModel(new DefaultMutableTreeNode("Sin cursos")));
            lblResumenCurso.setText("Seleccione un curso.");
            return;
        }

        lblResumenCurso.setText(curso.obtenerResumen() + " | Inscritos: " + curso.getCantidadObservadores());

        DefaultMutableTreeNode raiz = new DefaultMutableTreeNode(curso.toString());
        for (Modulo m : curso.getModulos()) {
            cboModulosCurso.addItem(m);
            DefaultMutableTreeNode nodoMod = new DefaultMutableTreeNode(m.obtenerResumen());
            for (ComponenteCurso hijo : m.obtenerHijos()) {
                nodoMod.add(new DefaultMutableTreeNode(hijo.obtenerResumen()));
            }
            raiz.add(nodoMod);
        }
        arbolEstructura.setModel(new DefaultTreeModel(raiz));
        for (int i = 0; i < arbolEstructura.getRowCount(); i++) {
            arbolEstructura.expandRow(i);
        }

        try {
            List<Estudiante> inscritos = docenteService.listarEstudiantesInscritos(curso.getId());
            for (Estudiante est : inscritos) {
                ProgresoCurso prog = docenteService.obtenerProgresoEstudiante(est.getId(), curso.getId());
                String avance = prog != null ? String.format("%.0f%%", prog.getPorcentajeAvance()) : "0%";
                String notaAuto = (prog != null && prog.getNotaObtenida() != null)
                        ? String.format("%.2f", prog.getNotaObtenida())
                        : "-";
                Double notaFinal = curso.getCalificacionFinal(est.getId());
                String notaFinalTxt = notaFinal != null ? String.format("%.2f", notaFinal) : "Pendiente";

                modeloRendimiento.addRow(new Object[]{
                    est.getId(), est.getNombre(), avance, notaAuto, notaFinalTxt
                });
            }
        } catch (CursoNoEncontradoException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void accionCrearCurso() {
        try {
            Curso creado = docenteService.crearCurso(
                    txtCodigoCurso.getText(),
                    txtTituloCurso.getText(),
                    txtDescCurso.getText(),
                    txtCicloCurso.getText(),
                    docente.getNombre()
            );
            txtCodigoCurso.setText("");
            txtTituloCurso.setText("");
            txtDescCurso.setText("");
            refrescarListaCursos();
            lstCursos.setSelectedValue(creado, true);
            JOptionPane.showMessageDialog(this, "Curso creado correctamente mediante Factory Method.");
        } catch (ContenidoInvalidoException | PersistenciaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void accionClonarCurso() {
        Curso curso = lstCursos.getSelectedValue();
        if (curso == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un curso base de la lista izquierda.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Curso clon = docenteService.clonarCursoParaNuevoCiclo(curso.getId(), txtNuevoCicloClon.getText());
            refrescarListaCursos();
            lstCursos.setSelectedValue(clon, true);
            JOptionPane.showMessageDialog(this, "Curso clonado para el ciclo " + clon.getCiclo() + " usando Prototype.");
        } catch (CursoNoEncontradoException | ContenidoInvalidoException | PersistenciaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void accionAgregarModulo() {
        Curso curso = lstCursos.getSelectedValue();
        if (curso == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un curso primero.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            docenteService.agregarModuloACurso(curso.getId(), txtTituloModulo.getText());
            txtTituloModulo.setText("");
            cargarDetallesCursoSeleccionado();
            JOptionPane.showMessageDialog(this, "Módulo agregado.");
        } catch (CursoNoEncontradoException | ContenidoInvalidoException | PersistenciaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void accionPublicarLeccion() {
        Curso curso = lstCursos.getSelectedValue();
        Modulo modulo = (Modulo) cboModulosCurso.getSelectedItem();
        if (curso == null || modulo == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un curso y un módulo destino.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int duracion = Integer.parseInt(txtDuracionLeccion.getText().trim());
            docenteService.agregarLeccionAModulo(
                    curso.getId(),
                    modulo.getId(),
                    txtTituloLeccion.getText(),
                    (String) cboTipoMultimedia.getSelectedItem(),
                    duracion,
                    txtContenidoLeccion.getText()
            );
            txtTituloLeccion.setText("");
            txtContenidoLeccion.setText("");
            cargarDetallesCursoSeleccionado();
            JOptionPane.showMessageDialog(this, "Lección publicada y estudiantes notificados vía Observer.");
        } catch (NumberFormatException ex) {
            mostrarError("La duración debe ser un número entero válido.");
        } catch (CursoNoEncontradoException | ContenidoInvalidoException | PersistenciaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void accionPublicarExamen() {
        Curso curso = lstCursos.getSelectedValue();
        Modulo modulo = (Modulo) cboModulosCurso.getSelectedItem();
        if (curso == null || modulo == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un curso y un módulo destino.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int duracion = Integer.parseInt(txtDuracionExamen.getText().trim());
            List<String> opciones = Arrays.asList(
                    txtOpc1.getText().trim(),
                    txtOpc2.getText().trim(),
                    txtOpc3.getText().trim()
            );
            for (String op : opciones) {
                if (op.isEmpty()) {
                    throw new ContenidoInvalidoException("Complete las 3 opciones de respuesta del examen.");
                }
            }
            docenteService.agregarExamenAModulo(
                    curso.getId(),
                    modulo.getId(),
                    txtTituloExamen.getText(),
                    duracion,
                    20.0,
                    txtPreguntaExamen.getText(),
                    opciones,
                    cboRespuestaCorrecta.getSelectedIndex()
            );
            txtTituloExamen.setText("");
            txtPreguntaExamen.setText("");
            txtOpc1.setText("");
            txtOpc2.setText("");
            txtOpc3.setText("");
            cargarDetallesCursoSeleccionado();
            JOptionPane.showMessageDialog(this, "Examen publicado y estudiantes notificados vía Observer.");
        } catch (NumberFormatException ex) {
            mostrarError("La duración debe ser un número entero válido.");
        } catch (CursoNoEncontradoException | ContenidoInvalidoException | PersistenciaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void accionCalificarEstudiante() {
        Curso curso = lstCursos.getSelectedValue();
        int fila = tblRendimiento.getSelectedRow();
        if (curso == null || fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un estudiante de la tabla.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String idEstudiante = (String) modeloRendimiento.getValueAt(fila, 0);
        try {
            double nota = Double.parseDouble(txtNotaFinal.getText().trim());
            docenteService.calificarEstudianteEnCurso(curso.getId(), idEstudiante, nota);
            txtNotaFinal.setText("");
            cargarDetallesCursoSeleccionado();
            JOptionPane.showMessageDialog(this, "Calificación publicada. El estudiante fue notificado vía Observer.");
        } catch (NumberFormatException ex) {
            mostrarError("Ingrese una nota numérica válida entre 0 y 20.");
        } catch (CursoNoEncontradoException | ContenidoInvalidoException | PersistenciaException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Validación / Error", JOptionPane.ERROR_MESSAGE);
    }
}
