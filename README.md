# DS.4E1--Ejercicio-10-Sistema-Empresarial-de-Notificaci-n-de-Riesgos-y-Cumplimiento-Legal
## Explicacion y Razonamiento de la Solucion

Para resolver este ejercicio empresarial de notificacion de riesgos bancarios, aplique el patron Observer combinando aislamiento de errores por observador, seguridad multihilo y un registro inmutable de auditoria.

El razonamiento de la solucion fue el siguiente:

* La clase EventoRiesgo: Encapsula los datos del cambio de perfil de riesgo (ID de cliente, riesgo anterior, riesgo nuevo y motivo de la modificacion).
* La interfaz (ObservadorRegulatorio): Define el contrato comun mediante los metodos getNombreSistema y procesarEvaluacionRiesgo.
* La clase RegistroAuditoria: Representa una entrada inmutable de la bitacora de auditoria que documenta si la notificacion a un sistema regulatorio especifico fue exitosa o reporto alguna incidencia.
* El Sujeto Concreto (GestorRiesgoBancario): Utiliza una lista CopyOnWriteArrayList para garantizar la seguridad ante modificaciones o lecturas concurrentes en entornos multihilo. En el metodo actualizarPerfilRiesgo, recorre la lista de observadores envolviendo cada llamada individual en un bloque try-catch. Esto garantiza que si un sistema regulatorio falla (por ejemplo, por un error de conexion), no se interrumpa ni se bloquee la ejecucion de los demas observadores. Al finalizar, retorna una lista inmutable (unmodifiableList) con el resultado detallado de la auditoria.
* Los Observadores Concretos (SubsistemaCumplimientoLegal, SubsistemaPrevencionLavado y SubsistemaReportesRegulatorios): Implementan las reglas de negocio especificas de cada entidad gubernamental o interna.

Con esta arquitectura se logra un sistema notarial y bancario altamente seguro, trazable y resistente a fallos en cascada.

<img width="1320" height="612" alt="image" src="https://github.com/user-attachments/assets/fc3b9906-c715-49d9-9ad0-5026d5d052eb" />

<img width="1642" height="420" alt="image" src="https://github.com/user-attachments/assets/22f01f30-b236-4477-81d4-9dd48c7b1094" />

