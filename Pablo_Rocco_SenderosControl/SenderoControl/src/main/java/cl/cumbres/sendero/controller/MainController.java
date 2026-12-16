package cl.cumbres.sendero.controller;

import cl.cumbres.sendero.dao.PersistenciaException;
import cl.cumbres.sendero.model.EstadoPermiso;
import cl.cumbres.sendero.model.Permiso;
import cl.cumbres.sendero.model.ReglaNegocioException;
import cl.cumbres.sendero.model.RevisionEquipo;
import cl.cumbres.sendero.model.ValidacionException;
import cl.cumbres.sendero.repository.PermisoRepository;
import cl.cumbres.sendero.repository.VisitanteRepository;
import cl.cumbres.sendero.util.Alertas;
import cl.cumbres.sendero.util.FormatoUtil;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;

public class MainController {
    private static final String RUTA_VISTAS = "/cl/cumbres/sendero/view/";

    @FXML
    private TextField txtBuscar;
    @FXML
    private TableView<Permiso> tablaPermisos;
    @FXML
    private TableColumn<Permiso, String> colCodigo;
    @FXML
    private TableColumn<Permiso, String> colZona;
    @FXML
    private TableColumn<Permiso, String> colVisitante;
    @FXML
    private TableColumn<Permiso, LocalDate> colFecha;
    @FXML
    private TableColumn<Permiso, Integer> colPersonas;
    @FXML
    private TableColumn<Permiso, String> colTurno;
    @FXML
    private TableColumn<Permiso, String> colGuardaparque;
    @FXML
    private TableColumn<Permiso, String> colDetalle;
    @FXML
    private TableColumn<Permiso, EstadoPermiso> colEstado;
    @FXML
    private TableColumn<Permiso, Long> colValor;
    @FXML
    private Button btnEditar;
    @FXML
    private Button btnEliminar;
    @FXML
    private Button btnAvanzar;
    @FXML
    private Label lblTotalPermisos;
    @FXML
    private Label lblValorTotal;

    private final ObservableList<Permiso> permisos = FXCollections.observableArrayList();
    private FilteredList<Permiso> permisosFiltrados;
    private long valorEliminados;
    private PermisoRepository permisoRepository;
    private VisitanteRepository visitanteRepository;

    @FXML
    private void initialize() {
        permisoRepository = new PermisoRepository();
        visitanteRepository = new VisitanteRepository();

        configurarColumnas();
        configurarFilas();
        configurarBusqueda();

        tablaPermisos.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, nuevo) -> actualizarBotones());
        actualizarBotones();

        Platform.runLater(() -> recargar(null));
    }

    private void actualizarBotones() {
        Permiso permiso = seleccionado();
        boolean desactivar = permiso == null || permiso.getEstado().esUltimo();
        btnEditar.setDisable(desactivar);
        btnAvanzar.setDisable(desactivar);
        btnEliminar.setDisable(permiso == null || permiso.getEstado() != EstadoPermiso.REGISTRADO);
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCodigo()));
        colZona.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getZona().getNombre()));
        colVisitante.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().getVisitante().getNombreCompleto() + " · " + c.getValue().getVisitante().getRut()));
        colFecha.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getFechaIngreso()));
        colFecha.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate fecha, boolean vacia) {
                super.updateItem(fecha, vacia);
                setText(vacia || fecha == null ? null : FormatoUtil.fecha(fecha));
            }
        });
        colFecha.getStyleClass().add("celda-centrada");
        colPersonas.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getCantidadPersonas()));
        colPersonas.getStyleClass().add("celda-centrada");
        colTurno.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getTurno().getNombre()));
        colGuardaparque.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getGuardaparque()));
        colDetalle.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getDetalle()));
        colEstado.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getEstado()));
        colEstado.getStyleClass().add("celda-centrada");
        colEstado.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(EstadoPermiso estado, boolean vacia) {
                super.updateItem(estado, vacia);
                getStyleClass().removeAll("estado-registrado", "estado-en-sendero", "estado-retornado");
                if (vacia || estado == null) {
                    setText(null);
                } else {
                    setText(estado.getNombre());
                    getStyleClass().add("estado-" + estado.name().toLowerCase().replace('_', '-'));
                }
            }
        });
        colValor.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().calcularValor()));
        colValor.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(Long valor, boolean vacia) {
                super.updateItem(valor, vacia);
                setText(vacia || valor == null ? null : FormatoUtil.moneda(valor));
            }
        });
        colValor.getStyleClass().add("celda-numerica");
    }

    private void configurarFilas() {
        tablaPermisos.setRowFactory(tabla -> {
            TableRow<Permiso> fila = new TableRow<>();
            fila.setOnMouseClicked(evento -> {
                if (evento.getClickCount() == 2 && !fila.isEmpty()) {
                    editarPermiso();
                }
            });
            return fila;
        });
    }

    private void configurarBusqueda() {
        permisosFiltrados = new FilteredList<>(permisos, p -> true);
        SortedList<Permiso> permisosOrdenados = new SortedList<>(permisosFiltrados);
        permisosOrdenados.comparatorProperty().bind(tablaPermisos.comparatorProperty());
        tablaPermisos.setItems(permisosOrdenados);

        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarBusqueda());
    }

    private void aplicarBusqueda() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        permisosFiltrados.setPredicate(permiso -> coincideTexto(permiso, texto));
    }

    private boolean coincideTexto(Permiso permiso, String texto) {
        if (texto.isEmpty()) {
            return true;
        }
        String textoRut = texto.replace(".", "");
        return permiso.getCodigo().toLowerCase().contains(texto)
                || permiso.getVisitante().getRut().toLowerCase().contains(textoRut)
                || permiso.getVisitante().getNombreCompleto().toLowerCase().contains(texto);
    }

    private void recargar(String codigoSeleccionado) {
        try {
            permisos.setAll(permisoRepository.listar());
            valorEliminados = permisoRepository.valorEliminados();
        } catch (PersistenciaException e) {
            permisos.clear();
            Alertas.error("Error de conexión con la base de datos", e.getDetalle());
        }
        aplicarBusqueda();
        actualizarIndicadores();
        tablaPermisos.refresh();
        if (codigoSeleccionado != null) {
            for (Permiso permiso : tablaPermisos.getItems()) {
                if (permiso.getCodigo().equals(codigoSeleccionado)) {
                    tablaPermisos.getSelectionModel().select(permiso);
                    tablaPermisos.scrollTo(permiso);
                    break;
                }
            }
        }
        actualizarBotones();
    }

    private void actualizarIndicadores() {
        long valorTotal = valorEliminados;
        for (Permiso permiso : permisos) {
            valorTotal += permiso.calcularValor();
        }
        lblTotalPermisos.setText(String.valueOf(permisos.size()));
        lblValorTotal.setText(FormatoUtil.moneda(valorTotal));
    }

    private Permiso seleccionado() {
        return tablaPermisos.getSelectionModel().getSelectedItem();
    }

    @FXML
    private void nuevoPermiso() {
        abrirFormulario(null);
    }

    @FXML
    private void editarPermiso() {
        Permiso permiso = seleccionado();
        if (permiso == null) {
            return;
        }
        if (permiso.getEstado().esUltimo()) {
            Alertas.advertencia("Permiso finalizado", "El permiso " + permiso.getCodigo() + " ya está "
                    + permiso.getEstado().getNombre().toLowerCase() + " y no puede editarse ni eliminarse.");
            return;
        }
        abrirFormulario(permiso);
    }

    private void abrirFormulario(Permiso permiso) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(RUTA_VISTAS + "permiso-form-view.fxml"));
            Parent raiz = loader.load();
            PermisoFormController controlador = loader.getController();
            controlador.inicializar(permisoRepository, visitanteRepository, permiso);
            String titulo = permiso == null ? "Nuevo permiso de excursión" : "Editar permiso " + permiso.getCodigo();
            crearVentanaModal(raiz, titulo).showAndWait();
            if (controlador.getCodigoGuardado() != null) {
                recargar(controlador.getCodigoGuardado());
            }
        } catch (IOException e) {
            Alertas.error("No se pudo abrir el formulario", e.getMessage());
        } catch (PersistenciaException e) {
            Alertas.error("Error de conexión con la base de datos", e.getDetalle());
        }
    }

    @FXML
    private void eliminarPermiso() {
        Permiso permiso = seleccionado();
        if (permiso == null) {
            return;
        }
        boolean confirmado = Alertas.confirmar("Eliminar permiso " + permiso.getCodigo(),
                "¿Desea eliminar el permiso " + permiso.getCodigo() + " (zona " + permiso.getZona().getNombre().toLowerCase()
                        + ") de " + permiso.getVisitante().getNombreCompleto() + "?\nEsta acción no se puede deshacer.");
        if (!confirmado) {
            return;
        }
        try {
            permisoRepository.eliminar(permiso.getCodigo());
            recargar(null);
            Alertas.informacion("Permiso eliminado", "El permiso " + permiso.getCodigo() + " fue eliminado correctamente.");
        } catch (ReglaNegocioException e) {
            Alertas.advertencia("No se pudo eliminar", e.getMessage());
            recargar(null);
        } catch (PersistenciaException e) {
            Alertas.error("Error de base de datos", e.getDetalle());
        }
    }

    @FXML
    private void avanzarEstado() {
        Permiso permiso = seleccionado();
        if (permiso == null) {
            return;
        }
        if (permiso.getEstado().esUltimo()) {
            Alertas.advertencia("Estado final", "El permiso " + permiso.getCodigo() + " ya se encuentra "
                    + permiso.getEstado().getNombre().toLowerCase() + " y no puede avanzar a otro estado.");
            return;
        }
        EstadoPermiso siguiente = permiso.getEstado().siguiente();
        boolean equipoConfirmado = false;
        if (siguiente == EstadoPermiso.EN_SENDERO && permiso instanceof RevisionEquipo
                && !((RevisionEquipo) permiso).isEquipoRevisado()) {
            RevisionEquipo revision = (RevisionEquipo) permiso;
            equipoConfirmado = Alertas.confirmar("Revisión del equipo obligatorio",
                    "Antes de que el grupo entre al sendero confirme que porta:\n\n• "
                            + String.join("\n• ", revision.getEquipoObligatorio())
                            + "\n\n¿El guardaparque revisó el equipo completo?");
            if (!equipoConfirmado) {
                return;
            }
        } else if (!Alertas.confirmar("Avanzar estado", "¿Cambiar el estado del permiso " + permiso.getCodigo()
                + " de " + permiso.getEstado() + " a " + siguiente + "?")) {
            return;
        }
        try {
            EstadoPermiso nuevoEstado = permisoRepository.avanzarEstado(permiso.getCodigo(), equipoConfirmado);
            recargar(permiso.getCodigo());
            Alertas.informacion("Estado actualizado", "El permiso " + permiso.getCodigo() + " ahora está " + nuevoEstado + ".");
        } catch (ReglaNegocioException | ValidacionException e) {
            Alertas.advertencia("No se pudo avanzar el estado", e.getMessage());
        } catch (PersistenciaException e) {
            Alertas.error("Error de base de datos", e.getDetalle());
        }
    }

    private Stage crearVentanaModal(Parent raiz, String titulo) {
        Stage ventana = new Stage();
        ventana.initOwner(tablaPermisos.getScene().getWindow());
        ventana.initModality(Modality.WINDOW_MODAL);
        ventana.setTitle(titulo);
        ventana.setScene(new Scene(raiz));
        return ventana;
    }
}
