# Problemas y soluciones

Este archivo registra los problemas importantes del proyecto y cómo se resolvieron. Sirve para el video de sustentación, que explica la implementación, y para el informe sobre IA de la entrega final.

Cada problema se anota cuando ocurre, con una fila nueva al final de la tabla. El estado es Resuelto o Pendiente.

| Fecha | Problema | Solución | Estado |
| --- | --- | --- | --- |
| 2026-11-08 | Al ejecutar el juego sin `module-info.java`, una clase principal que extiende `Application` falla con el error `JavaFX runtime components are missing` | `Launcher`, que no extiende `Application`, es la clase principal y llama a `JuegoApp` | Resuelto |
| 2026-12-06 | Los archivos con las indicaciones del tutor tenían el contenido cruzado: el de la entrega 1 tenía el texto de la entrega 2, y el de la entrega 2 el de la entrega 3 | Se reemplazaron por `documentos/curso/indicaciones_del_tutor/entrega1.md`, `documentos/curso/indicaciones_del_tutor/entrega2.md` y `documentos/curso/indicaciones_del_tutor/entrega3.md`, cada uno con el texto de su entrega | Resuelto |
| 2026-12-06 | El plan de la entrega final seguía el documento general del módulo, que pedía una presentación y diagramas de clases. Las indicaciones del tutor piden además un informe sobre IA, un video de 2 minutos e instrucciones para Windows | Se actualizó el plan de la entrega 3 en la guía técnica con los requisitos y puntajes del tutor | Resuelto |
| 2026-12-06 | Un usuario de Windows que solo tiene Java no puede ejecutar el juego con `mvn javafx:run`, porque no tiene Maven | El perfil `windows` del `pom.xml` genera `juego/reinos-del-saber.jar` con JavaFX para Windows, y `juego/jugar.bat` lo inicia con `java -jar`. Falta probarlo en un Windows real | Pendiente |
| 2026-12-06 | El diagrama UML necesitaba Graphviz, que no estaba instalado | El archivo del diagrama usa `!pragma layout smetana`, y así PlantUML lo dibuja solo con Java | Resuelto |
| 2026-12-06 | En la primera versión del diagrama UML, las multiplicidades de `jugadores` y `ganador` quedaban una encima de otra | `ganador` se muestra como atributo de `Partida`, con multiplicidad `[0..1]` | Resuelto |
| 2026-12-06 | En el mapa, las ondas del agua aparecían en la parte superior en uno de cada dos refrescos. `getLayoutBounds()` de un `Text` incluye su posición actual, así que centrarlo con esos límites daba un resultado distinto cada vez | Los textos del mapa usan `setTextOrigin(VPos.CENTER)`, y solo el ancho se toma de los límites | Resuelto |
| 2026-12-06 | Al generar el jar, `maven-shade-plugin` creaba un archivo `dependency-reduced-pom.xml` en la raíz del proyecto | Se desactivó con `createDependencyReducedPom` en `false` | Resuelto |
