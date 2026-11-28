package com.utp.elearning;

import com.utp.elearning.exception.ContenidoInvalidoException;
import com.utp.elearning.exception.PersistenciaException;
import com.utp.elearning.persistence.DatosSemilla;
import com.utp.elearning.persistence.GestorPersistenciaArchivo;
import com.utp.elearning.persistence.RepositorioPlataforma;
import com.utp.elearning.service.GestorDocenteService;
import com.utp.elearning.service.PortalEstudianteFacade;
import com.utp.elearning.ui.FrmPrincipal;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {
        configurarApariencia();

        GestorPersistenciaArchivo persistencia = new GestorPersistenciaArchivo();
        RepositorioPlataforma repositorio = cargarOInicializarRepositorio(persistencia);

        PortalEstudianteFacade estudianteFacade = new PortalEstudianteFacade(repositorio, persistencia);
        GestorDocenteService docenteService = new GestorDocenteService(repositorio, persistencia);

        SwingUtilities.invokeLater(() -> {
            FrmPrincipal principal = new FrmPrincipal(repositorio, persistencia, estudianteFacade, docenteService);
            principal.setVisible(true);
        });
    }

    private static RepositorioPlataforma cargarOInicializarRepositorio(GestorPersistenciaArchivo persistencia) {
        try {
            if (persistencia.existeArchivo()) {
                return persistencia.cargar();
            }
            RepositorioPlataforma inicial = DatosSemilla.crearDatosIniciales();
            persistencia.guardar(inicial);
            return inicial;
        } catch (PersistenciaException | ContenidoInvalidoException ex) {
            JOptionPane.showMessageDialog(
                    null,
                    "No se pudo leer el archivo guardado. Se iniciará con datos de fábrica.\nDetalle: " + ex.getMessage(),
                    "Aviso de Inicio",
                    JOptionPane.WARNING_MESSAGE
            );
            try {
                return DatosSemilla.crearDatosIniciales();
            } catch (ContenidoInvalidoException e) {
                return new RepositorioPlataforma();
            }
        }
    }

    private static void configurarApariencia() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
        } catch (Exception ignored) {
            // Usa el LookAndFeel por defecto del sistema si Nimbus no está disponible
        }
    }
}
