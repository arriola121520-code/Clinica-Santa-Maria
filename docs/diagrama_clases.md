# Diagrama de clases (entidades y relaciones)

Cambios respecto al diseño anterior:
- **Persona** concentra los datos personales (DNI, nombres, apellidos, teléfono, email).
  **Médico** y **Paciente** *son* una Persona (herencia), así una misma persona puede ser
  médico y paciente sin duplicar datos.
- **Paciente** se identifica solo por **DNI**; **Médico** por **CMP**.
- **Médico** tiene `capacidadDiaria` (máximo de citas por día).
- Regla: un médico no puede atenderse a sí mismo (misma Persona).

```mermaid
classDiagram
    class Persona {
        +int personaId
        +String dni  «único»
        +String nombres
        +String apellidos
        +String telefono
        +String email
        +getNombreCompleto()
    }
    class Medico {
        +int id
        +String cmp  «único»
        +int capacidadDiaria
        +boolean estado
    }
    class Paciente {
        +int id
        +LocalDate fechaNacimiento
        +String direccion
        +boolean estado
    }
    class Especialidad {
        +int id
        +String nombre
    }
    class Horario {
        +int id
        +int diaSemana
        +LocalTime horaInicio
        +LocalTime horaFin
    }
    class Cita {
        +int id
        +LocalDate fecha
        +LocalTime hora
        +String estado
        +String observaciones
    }
    class Usuario {
        +int id
        +String username
        +String password
        +String rol
        +boolean estado
    }

    Persona <|-- Medico
    Persona <|-- Paciente
    Especialidad "1" --> "0..*" Medico : clasifica
    Medico "1" --> "1..*" Horario : atiende en
    Paciente "1" --> "0..*" Cita : solicita
    Medico "1" --> "0..*" Cita : atiende
    Usuario ..> Cita : registra (sesión)
```

## Modelo relacional

```
persona (id PK, dni UNIQUE, nombres, apellidos, telefono, email)
medico (id PK, persona_id FK UNIQUE, cmp UNIQUE, especialidad_id FK, capacidad_diaria, estado)
paciente (id PK, persona_id FK UNIQUE, fecha_nacimiento, direccion, estado)
horario (id PK, medico_id FK, dia_semana, hora_inicio, hora_fin)
cita (id PK, paciente_id FK, medico_id FK, fecha, hora, observaciones, estado)
```
