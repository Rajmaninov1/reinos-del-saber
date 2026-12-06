# Uso de inteligencia artificial

Este archivo registra cómo usa el equipo las herramientas de IA. La entrega final incluye un informe sobre IA que responde tres preguntas: qué herramientas se usaron y cómo, qué inconvenientes hubo y qué resultados dieron. Este registro es la base de ese informe.

Cada uso se anota cuando ocurre, con una fila nueva al final de la tabla. Hay que anotar también lo que salió mal o hubo que corregir, porque el informe pide los inconvenientes.

| Fecha | Herramienta | Para qué se usó | Inconvenientes | Resultado |
| --- | --- | --- | --- | --- |
| 2026-11-08 | Claude Code | Redactar la propuesta del juego y la guía técnica del equipo | | La propuesta de la entrega 1 y la guía técnica con el diseño y el plan por entregas |
| 2026-11-08 | Claude Code | Generar el prototipo de la pantalla de partida para la entrega 1 | | Las imágenes de la propuesta: pantalla de partida y estados del panel lateral |
| 2026-12-06 | Claude Code | Comparar las indicaciones del tutor con la guía técnica | El primer plan se basó en el documento general del módulo y no incluía el informe sobre IA, el video ni las instrucciones para Windows; solo se corrigió al darle las indicaciones del tutor | La guía técnica quedó con los requisitos y puntajes reales de la entrega final |
| 2026-12-06 | Claude Code | Crear el documento de la entrega final a partir del de la entrega 2 | No se pudo revisar visualmente el documento, porque no había un programa para convertirlo en imagen; se comprobó con el validador de Word y el equipo debe revisarlo en Word | Borrador de `EntregaFinal_GrupoB01_Equipo14.docx`, con las partes pendientes marcadas |
| 2026-12-06 | Claude Code | Generar el diagrama de clases UML del modelo desde el código con PlantUML | Faltaba Graphviz y se usó el motor de PlantUML que funciona solo con Java; en la primera versión había etiquetas superpuestas que hubo que corregir | `documentos/proyecto/diagramas/modelo.puml` y `modelo.png`, que coinciden con el código |
| 2026-12-06 | Claude Code | Revisar el estado del proyecto y actualizar las listas de la guía técnica | | Listas de cada entrega actualizadas, con 66 pruebas pasando y el Javadoc completo |
| 2026-12-06 | Claude Code | Programar la interfaz JavaFX: configuración, mapa, panel de estado, panel de retos, turno de la CPU y pantalla final | Una primera versión dibujaba las ondas del agua fuera de su casilla en algunos turnos; las pruebas JUnit no lo detectaron porque solo cubren el modelo, y se encontró revisando capturas de pantalla automáticas | Interfaz completa; una partida contra la CPU llega a la pantalla final sin errores |
| 2026-12-06 | Claude Code | Configurar el jar para Windows y el archivo `jugar.bat` | Solo se pudo probar en Linux; falta la prueba en un Windows que solo tenga Java 21 | `mvn -P windows package` genera `juego/reinos-del-saber.jar` |
| 2026-12-06 | Claude Code | Redactar 144 preguntas para llegar a 20 por país y nivel | Las respuestas de Números se calcularon con un programa para evitar errores; el equipo debe revisar al jugar que el nivel de cada pregunta sea adecuado | Banco de 180 preguntas que pasa la validación de `mvn test` |
