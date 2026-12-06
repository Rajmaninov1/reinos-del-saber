# Uso de inteligencia artificial

Este archivo registra cómo usa el equipo las herramientas de IA. La entrega final incluye un informe sobre IA que responde tres preguntas: qué herramientas se usaron y cómo, qué inconvenientes hubo y qué resultados dieron. Este registro es la base de ese informe.

Cada uso se anota cuando ocurre, con una fila nueva al final de la tabla. Hay que anotar también lo que salió mal o hubo que corregir, porque el informe pide los inconvenientes. Cada integrante agrega los usos que haga con su propia herramienta.

## Resumen para el informe

**Herramientas y uso.** La herramienta principal fue Claude Code, un asistente de programación que trabaja en la terminal y en IntelliJ IDEA. Se usó en todas las entregas:

- **Entrega 1:** redactar y revisar la propuesta, diseñar el juego de forma sencilla y preparar el entorno de desarrollo.
- **Entrega 2:** programar el modelo con sus pruebas y su Javadoc, y revisar que el código coincidiera con la documentación.
- **Entrega final:** programar la interfaz JavaFX, el ejecutable para Windows, las preguntas, el diagrama UML y el documento de la entrega.

El equipo decidió qué construir, revisó cada resultado y confirmó los cambios en Git.

**Inconvenientes.** Los más frecuentes fueron estos:

- **Propuestas que agregaban trabajo:** la IA sugirió pasos y controles de más para un proyecto de un mes, y el equipo aplicó solo los que simplificaban.
- **Información incompleta:** cuando no tenía las indicaciones del tutor, la IA planeó con el documento general del módulo y dejó por fuera requisitos.
- **Lo que no puede ver:** errores de dibujo que las pruebas no detectan y el documento de Word, que el equipo revisó a mano.
- **Lo que no puede hacer sola:** algunas configuraciones del computador y del IDE las tuvo que hacer el equipo siguiendo sus instrucciones.
- **Revisión pendiente:** las preguntas y el ejecutable para Windows requieren que el equipo los pruebe jugando.

**Resultados.** Los resultados principales fueron estos:

- La propuesta y la guía técnica.
- El modelo con 66 pruebas que pasan.
- La interfaz completa.
- Un banco de 270 preguntas.
- El diagrama de clases.
- El ejecutable para Windows.
- El borrador del documento de la entrega final.

## Registro

| Fecha | Herramienta | Para qué se usó | Inconvenientes | Resultado |
| --- | --- | --- | --- | --- |
| 2026-11-08 | Claude Code | Redactar la propuesta del juego y la guía técnica del equipo | | La propuesta de la entrega 1 y la guía técnica con el diseño y el plan por entregas |
| 2026-11-08 | Claude Code | Generar el prototipo de la pantalla de partida para la entrega 1 | | Las imágenes de la propuesta: pantalla de partida y estados del panel lateral |
| 2026-11-08 | Claude Code | Simplificar el diseño: un solo formato de preguntas en un CSV para los 3 países y menos clases, sin cambiar las reglas | | Guía técnica con un diseño más fácil de implementar y de ampliar con preguntas nuevas |
| 2026-11-08 | Claude Code | Escribir el README con la instalación del entorno y crear el repositorio en GitHub | La primera versión explicaba cómo implementar el juego en lugar de cómo usar el proyecto, y mencionaba configuraciones de un solo IDE; se pidió escribirlo para todos los integrantes, con cualquier sistema operativo | README con la instalación para Linux, macOS y Windows, y el repositorio compartido con el equipo |
| 2026-11-08 | Claude Code | Auditar los documentos de planificación | Varias recomendaciones agregaban pasos, controles y evidencias que no hacían falta en un proyecto de un mes, y señaló la palabra “arcade” como un problema aunque solo indica un juego sencillo; se aplicaron solo las correcciones que simplificaban | Documentos más consistentes y la imagen del prototipo actualizada |
| 2026-11-08 | Claude Code | Revisar la redacción de la propuesta para personas sin experiencia en programación o videojuegos y comparar la propuesta con lo que pide la entrega 1 | Faltaba entregar el documento en el formato pedido; el contenido sí cumplía | Propuesta más clara, sin términos como “Hot Seat”, y la lista de requisitos de la entrega 1 revisada |
| 2026-11-08 | Claude Code | Preparar el entorno para la entrega 2: JDK 21, Maven, `pom.xml`, `Launcher` y `JuegoApp` | No pudo instalar SDKMAN ni cambiar la configuración de la terminal, y no pudo registrar el JDK en IntelliJ IDEA; dio los pasos para hacerlo a mano y comprobó el resultado | El proyecto compila con Maven y en IntelliJ IDEA, y la guía y el README siguen el procedimiento usado |
| 2026-11-23 | Claude Code | Programar el modelo de la entrega 2 con sus pruebas JUnit y su Javadoc | Las primeras preguntas eran solo 4 por país y nivel; las 180 quedaron para la entrega final | 20 clases del modelo sin JavaFX, `mapa.txt` y 36 preguntas iniciales |
| 2026-11-23 | Claude Code | Revisar el proyecto en busca de errores y diferencias entre el código y la documentación | Encontró que editar `preguntas.csv` en Excel sin elegir “CSV UTF-8” daña las tildes sin que falle ninguna prueba, y que la interfaz podía cambiar la partida sin pasar por `Partida` | Guía corregida y el modelo protegido para que la partida solo cambie a través de `Partida`, con 66 pruebas pasando |
| 2026-11-23 | Claude Code | Ajustar el estilo del código del modelo al nivel del curso: bucles `for` en lugar de streams y `switch` clásico | El código pierde algunas formas más modernas de Java, a cambio de ser más fácil de explicar en la sustentación | El juego se comporta igual y las 66 pruebas siguen pasando |
| 2026-11-23 | Claude Code | Ampliar el README con la instalación de Git e IntelliJ IDEA, la descarga del repositorio y la configuración del IDE | No se probaron los pasos en un computador nuevo | README con todo lo necesario para jugar y para desarrollar |
| 2026-11-23 | Claude Code | Resolver por qué no aparecía el Javadoc generado | | Se aclaró que queda en `target/reports/apidocs/index.html`, como dicen el README y la guía |
| 2026-11-30 | Claude Code | Revisar si las indicaciones del tutor sobre contenedores de datos y MVC cambiaban el proyecto | | Se confirmó que el modelo ya usa listas, mapas y colas, y que el diseño de la guía sigue MVC aunque no lo nombre |
| 2026-12-06 | Claude Code | Comparar las indicaciones del tutor con la guía técnica | El primer plan se basó en el documento general del módulo y no incluía el informe sobre IA, el video ni las instrucciones para Windows; solo se corrigió al darle las indicaciones del tutor | La guía técnica quedó con los requisitos y puntajes reales de la entrega final |
| 2026-12-06 | Claude Code | Crear el documento de la entrega final a partir del de la entrega 2 | No se pudo revisar visualmente el documento, porque no había un programa para convertirlo en imagen; se comprobó con el validador de Word y el equipo debe revisarlo en Word | Borrador de `EntregaFinal_GrupoB01_Equipo14.docx`, con las partes pendientes marcadas |
| 2026-12-06 | Claude Code | Generar el diagrama de clases UML del modelo desde el código con PlantUML | Faltaba Graphviz y se usó el motor de PlantUML que funciona solo con Java; en la primera versión había etiquetas superpuestas que hubo que corregir | `documentos/proyecto/diagramas/modelo.puml` y `modelo.png`, que coinciden con el código |
| 2026-12-06 | Claude Code | Crear este registro y el de problemas, y ordenar los documentos en carpetas con nombres en español | | Carpetas `documentos/curso`, `documentos/proyecto` y `documentos/entregas` |
| 2026-12-06 | Claude Code | Revisar el estado del proyecto y actualizar las listas de la guía técnica | | Listas de cada entrega actualizadas, con 66 pruebas pasando y el Javadoc completo |
| 2026-12-06 | Claude Code | Programar la interfaz JavaFX: configuración, mapa, panel de estado, panel de retos, turno de la CPU y pantalla final | Una primera versión dibujaba las ondas del agua fuera de su casilla en algunos turnos; las pruebas JUnit no lo detectaron porque solo cubren el modelo, y se encontró revisando capturas de pantalla automáticas | Interfaz completa; una partida contra la CPU llega a la pantalla final sin errores |
| 2026-12-06 | Claude Code | Configurar el jar para Windows y el archivo `jugar.bat` | Solo se pudo probar en Linux; falta la prueba en un Windows que solo tenga Java 21 | `mvn -P windows package` genera `juego/reinos-del-saber.jar` |
| 2026-12-06 | Claude Code | Redactar 144 preguntas para llegar a 20 por país y nivel | Las respuestas de Números se calcularon con un programa para evitar errores; el equipo debe revisar al jugar que el nivel de cada pregunta sea adecuado | Banco de 180 preguntas que pasa la validación de `mvn test` |
| 2026-12-06 | Claude Code | Crear configuraciones de ejecución de IntelliJ IDEA para jugar, probar, generar el Javadoc y generar el jar | IntelliJ IDEA solo las carga al abrir el proyecto, así que no se probaron desde el IDE en la misma sesión | Carpeta `.run/` en Git, con las configuraciones **Jugar**, **Pruebas**, **Javadoc** y **Jar para Windows** |
| 2026-12-06 | Claude Code | Corregir los avisos de IntelliJ IDEA en las clases de la interfaz | | Sin imports ni campos sobrantes; el proyecto compila igual |
| 2026-12-06 | Claude Code | Redactar 90 preguntas más para llegar a 30 por país y nivel | Las respuestas de Números se comprobaron con un programa; el equipo debe revisar al jugar que el nivel de cada pregunta sea adecuado | Banco de 270 preguntas que pasa la validación de `mvn test` |
| 2026-12-06 | Claude Code | Agregar al README cómo jugar en Windows con solo Java y cómo configurar una partida, y completar este registro con el historial de commits | | README con instrucciones para quien solo juega y este registro completo desde la entrega 1 |
| 2026-12-06 | Claude Code | Actualizar el documento de la entrega final con la versión actual del proyecto | No se pudo revisar visualmente, porque no había un programa para convertirlo en imagen; se comprobó con el validador de Word | Informe sobre IA completado con el uso en el modelo y el entorno, el banco de 270 preguntas y el aviso actual de `jugar.bat` |
| 2026-12-06 | Claude Code | Aplicar las normas APA 7 al documento de la entrega final | Los saltos de página dejaban una línea en blanco al inicio de la página siguiente; se reemplazaron por la opción de salto de página antes del título | Doble espacio en todo el texto, sin líneas en blanco al inicio de las páginas y con el mismo espacio antes y después de cada tabla |
