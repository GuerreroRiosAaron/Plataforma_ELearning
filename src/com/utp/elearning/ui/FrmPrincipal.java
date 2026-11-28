package com.utp.elearning.ui;

import com.utp.elearning.exception.ContenidoInvalidoException;
import com.utp.elearning.exception.PersistenciaException;
import com.utp.elearning.model.usuario.Docente;
import com.utp.elearning.model.usuario.Estudiante;
import com.utp.elearning.persistence.DatosSemilla;
import com.utp.elearning.persistence.GestorPersistenciaArchivo;
import com.utp.elearning.persistence.RepositorioPlataforma;
import com.utp.elearning.service.GestorDocenteService;
import com.utp.elearning.service.PortalEstudianteFacade;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class FrmPrincipal extends JFrame {

    private final RepositorioPlataforma repositorio;
    private final GestorPersistenciaArchivo persistencia;
    private final PortalEstudianteFacade estudianteFacade;
    private final GestorDocenteService docenteService;

    private JComboBox<Estudiante> cboEstudiantes;
    private JComboBox<Docente> cboDocentes;
    private final List<JFrame> ventanasAbiertas = new ArrayList<>();

    public FrmPrincipal(RepositorioPlataforma repositorio,
                        GestorPersistenciaArchivo persistencia,
                        PortalEstudianteFacade estudianteFacade,
                        GestorDocenteService docenteService) {
        this.repositorio = repositorio;
        this.persistencia = persistencia;
        this.estudianteFacade = estudianteFacade;
        this.docenteService = docenteService;

        inicializarComponentes();
        cargarUsuariosEnCombos();
    }

    private void inicializarComponentes() {
        setTitle("UTP E-Learning | Sistema con Patrones de Diseño");
        setSize(580, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                guardarYSalir();
            }
        });

        JPanel panelRaiz = new JPanel(new BorderLayout(15, 15));
        panelRaiz.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Encabezado
        JPanel panelTitulo = new JPanel(new GridLayout(2, 1, 5, 5));
        JLabel lblTitulo = new JLabel("PLATAFORMA E-LEARNING (JAVA + PATRONES)", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitulo.setForeground(new Color(140, 20, 40));

        JLabel lblSubtitulo = new JLabel(
                "Factory Method | Prototype | Composite | Facade | Observer | Memento",
                SwingConstants.CENTER
        );
        lblSubtitulo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        panelTitulo.add(lblTitulo);
        panelTitulo.add(lblSubtitulo);
        panelRaiz.add(panelTitulo, BorderLayout.NORTH);

        // Panel central con tarjetas de acceso por rol
        JPanel panelRoles = new JPanel(new GridLayout(1, 2, 15, 15));

        // Tarjeta Estudiante
        JPanel panelEst = new JPanel(new BorderLayout(10, 10));
        panelEst.setBorder(BorderFactory.createTitledBorder("Portal del Estudiante (Facade)"));
        cboEstudiantes = new JComboBox<>();
        JButton btnEntrarEst = new JButton("Abrir Portal Estudiante");
        btnEntrarEst.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnEntrarEst.addActionListener(e -> abrirPortalEstudiante());
        panelEst.add(new JLabel("Seleccione un estudiante:"), BorderLayout.NORTH);
        panelEst.add(cboEstudiantes, BorderLayout.CENTER);
        panelEst.add(btnEntrarEst, BorderLayout.SOUTH);

        // Tarjeta Docente
        JPanel panelDoc = new JPanel(new BorderLayout(10, 10));
        panelDoc.setBorder(BorderFactory.createTitledBorder("Panel de Gestión Docente"));
        cboDocentes = new JComboBox<>();
        JButton btnEntrarDoc = new JButton("Abrir Panel Docente");
        btnEntrarDoc.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnEntrarDoc.addActionListener(e -> abrirPanelDocente());
        panelDoc.add(new JLabel("Seleccione un docente:"), BorderLayout.NORTH);
        panelDoc.add(cboDocentes, BorderLayout.CENTER);
        panelDoc.add(btnEntrarDoc, BorderLayout.SOUTH);

        panelRoles.add(panelEst);
        panelRoles.add(panelDoc);
        panelRaiz.add(panelRoles, BorderLayout.CENTER);

        // Pie de ventana
        JPanel panelInferior = new JPanel(new BorderLayout(10, 10));


        JButton btnReiniciar = new JButton("Reiniciar Datos de Fábrica");
        btnReiniciar.addActionListener(e -> reiniciarDatosDeFabrica());

        panelInferior.add(btnReiniciar, BorderLayout.EAST);
        panelRaiz.add(panelInferior, BorderLayout.SOUTH);

        setContentPane(panelRaiz);
    }

    private void cargarUsuariosEnCombos() {
        cboEstudiantes.removeAllItems();
        for (Estudiante e : estudianteFacade.listarEstudiantes()) {
            cboEstudiantes.addItem(e);
        }
        cboDocentes.removeAllItems();
        for (Docente d : docenteService.listarDocentes()) {
            cboDocentes.addItem(d);
        }
    }

    private void abrirPortalEstudiante() {
        Estudiante seleccionado = (Estudiante) cboEstudiantes.getSelectedItem();
        if (seleccionado == null) {
            JOptionPane.showMessageDialog(this, "No hay estudiantes disponibles.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        FrmPortalEstudiante frm = new FrmPortalEstudiante(estudianteFacade, seleccionado.getId());
        ventanasAbiertas.add(frm);
        frm.setVisible(true);
    }

    private void abrirPanelDocente() {
        Docente seleccionado = (Docente) cboDocentes.getSelectedItem();
        if (seleccionado == null) {
            JOptionPane.showMessageDialog(this, "No hay docentes disponibles.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        FrmPanelDocente frm = new FrmPanelDocente(docenteService, seleccionado);
        ventanasAbiertas.add(frm);
        frm.setVisible(true);
    }

    private void reiniciarDatosDeFabrica() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "¿Deseas restaurar los datos iniciales de fábrica? Se cerrarán las ventanas abiertas.",
                "Confirmar Reinicio",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            for (JFrame v : new ArrayList<>(ventanasAbiertas)) {
                if (v.isDisplayable()) {
                    v.dispose();
                }
            }
            ventanasAbiertas.clear();
            persistencia.eliminarArchivo();
            RepositorioPlataforma nuevoRepo = DatosSemilla.crearDatosIniciales();
            repositorio.reemplazarDesde(nuevoRepo);
            persistencia.guardar(repositorio);
            cargarUsuariosEnCombos();
            JOptionPane.showMessageDialog(this, "Datos restaurados correctamente.");
        } catch (PersistenciaException | ContenidoInvalidoException ex) {
            JOptionPane.showMessageDialog(this, "Error al reiniciar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void guardarYSalir() {
        try {
            persistencia.guardar(repositorio);
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo guardar al salir: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        System.exit(0);
    }
}
