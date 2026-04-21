# Skill: Generador de Entidades JPA
---
description: Crea entidades Hibernate completas con validaciones y Lombok.---

Cuando el usuario pida crear una entidad:1. Crea la clase en el paquete `model` o `entity`.2. Añade las anotaciones `@Entity`, `@Table` y las de Lombok mencionadas en .cursorrules.3. Genera el ID con `@Id` y `@GeneratedValue(strategy = GenerationType.IDENTITY)`.4. Si hay relaciones, pregunta al usuario si deben ser `LAZY` o `EAGER`.5. Crea automáticamente un `Repository` (interfaz) para esta entidad.