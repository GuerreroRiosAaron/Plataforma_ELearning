# Plataforma de Aprendizaje en Línea (E-Learning)

Proyecto final del curso **Diseño de Patrones** (Universidad Tecnológica del Perú - UTP), correspondiente a la **Opción 3: Plataforma de Aprendizaje en Línea (E-Learning)**.  
Desarrollado en **Java (Apache NetBeans IDE 19 + Ant + Swing + JDK 21)** aplicando principios **SOLID**, arquitectura por capas, persistencia local, pruebas unitarias con **JUnit 4** y **6 patrones de diseño**.

---

## Patrones de Diseño Implementados

| Categoría | Patrón | Clases Principales | Problema que Resuelve |
| :--- | :--- | :--- | :--- |
| **Creacional** | **Factory Method** | `CreadorContenido`, `CreadorCurso`, `CreadorLeccion`, `CreadorExamen` | Desacopla la creación y validación de cursos, lecciones y exámenes del código cliente. |
| **Creacional** | **Prototype** | `PrototipoCurso`, `Curso`, `Modulo`, `Leccion`, `Examen` | Permite duplicar un curso base completo para un nuevo ciclo académico mediante copia profunda, sin copiar alumnos ni notas previas. |
| **Estructural** | **Composite** | `ComponenteCurso`, `Curso`, `Modulo`, `Leccion`, `Examen` | Organiza el contenido jerárquicamente (`Curso → Módulo → Lección/Examen`) calculando duración total y cantidad de elementos de forma uniforme. |
| **Estructural** | **Facade** | `PortalEstudianteFacade` | Simplifica el acceso del portal del estudiante ocultando la complejidad entre cursos, observadores, progreso y persistencia. |
| **Comportamiento** | **Observer** | `SujetoNotificacion`, `Observador`, `Curso`, `Estudiante`, `Notificacion` | Notifica automáticamente en tiempo real a los estudiantes inscritos cuando se publica nuevo contenido o una calificación. |
| **Comportamiento** | **Memento** | `ProgresoCurso`, `ProgresoMemento`, `HistorialProgreso` | Guarda capturas encapsuladas del avance del estudiante y permite restaurar estados anteriores sin violar el encapsulamiento. |

---

## Arquitectura y Estructura del Proyecto
```text
ELearningUTP/
├── src/
│   └── com/utp/elearning/
│       ├── Main.java                    # Punto de entrada y carga de persistencia
│       ├── exception/                   # Excepciones personalizadas de negocio
│       ├── model/
│       │   ├── contenido/               # Composite, Factory Method y Prototype
│       │   ├── notificacion/            # Observer y Notificacion
│       │   ├── progreso/                # Memento (Originator, Memento, Caretaker)
│       │   └── usuario/                 # Usuario, Estudiante, Docente
│       ├── persistence/                 # Repositorio, DatosSemilla y archivo .dat
│       ├── service/                     # PortalEstudianteFacade y GestorDocenteService
│       └── ui/                          # Interfaz gráfica Java Swing
└── test/
    └── com/utp/elearning/patrones/      # 6 suites de pruebas unitarias (JUnit 4)
```


## Requisitos e Instalación

### Requisitos Previos
* **Java JDK 21** (compatible desde JDK 8+)
* **Apache NetBeans IDE 19** (proyecto **Java with Ant**)
* **JUnit 4** (librería integrada en NetBeans para pruebas)

### Pasos de Instalación
1. Clonar el repositorio:
   ```bash
   git clone https://github.com/TU-USUARIO/ELearningPatrones.git
   ```
2. Abrir **Apache NetBeans IDE 19**.
3. Ir a **File → Open Project...** y seleccionar la carpeta `ELearningPatrones`.
4. Verificar que la librería de pruebas **JUnit 4** esté vinculada:
   * Clic derecho en el proyecto → **Properties → Libraries → Test** → confirmar que figura `JUnit 4`.
5. Compilar el proyecto con **Clean and Build Project** (`Shift + F11`).

---

## Guía de Uso

### Ejecutar la Aplicación
* Presionar **Run Project (`F6`)** en NetBeans.
* En la primera ejecución, el sistema precarga datos semilla (2 cursos base, módulos, lecciones, exámenes, 2 estudiantes y 1 docente) y los guarda localmente en `datos_elearning.dat` para mantener el estado entre ejecuciones.

### Flujos Principales
1. **Panel Docente:**
   * Seleccionar un docente desde la ventana principal.
   * Crear cursos, módulos, lecciones o exámenes (*Factory Method* + *Composite*).
   * Duplicar un curso base hacia un nuevo ciclo académico (ej. `2026-II`) con el botón **Clonar Curso** (*Prototype*).
   * Publicar nuevo contenido o calificaciones finales para notificar a los alumnos inscritos (*Observer*).
2. **Portal del Estudiante:**
   * Seleccionar un estudiante (puede mantenerse abierto en paralelo junto al Panel Docente para ver las notificaciones *Observer* en tiempo real).
   * Inscribirse en cursos desde el catálogo (*Facade*).
   * Navegar el árbol `Curso → Módulo → Lección/Examen` (*Composite*), completar lecciones y rendir evaluaciones.
   * Guardar puntos de avance y restaurar un estado anterior (*Memento*).
3. **Reiniciar Datos:** Usar el botón **"Reiniciar Datos de Fábrica"** en la ventana principal para restablecer los datos iniciales limpios.

---

## Pruebas Unitarias

Para ejecutar las pruebas en NetBeans: clic derecho sobre el proyecto → **Test** (`Alt + F6`).  
Incluye **6 casos de prueba automatizados (JUnit 4)** que validan el comportamiento de cada patrón:
* `FactoryMethodTest.java` — Creación polimórfica y validación de contenido inválido.
* `PrototypeTest.java` — Clonación profunda de cursos para nuevo ciclo sin copiar inscritos.
* `CompositeTest.java` — Cálculo recursivo de duración y conteo de elementos.
* `FacadeTest.java` — Inscripción, avance y control de inscripción duplicada.
* `ObserverTest.java` — Notificaciones solo a estudiantes suscritos.
* `MementoTest.java` — Guardado, restauración de progreso y manejo de historial vacío.
