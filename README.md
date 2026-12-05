# Sistema de envíos - TP 4: Estructuras de datos

Trabajo práctico de Programación Orientada a Objetos en Java.
Alumna: Daniela Albera

Sistema que registra envíos de paquetes y su recorrido por distintas sucursales, guardando el historial de movimientos de cada envío.

## Cómo ejecutarlo

Abrir la carpeta del proyecto en VS Code y ejecutar `src/app/App.java`.
El programa muestra el registro de clientes, sucursales y envíos, la búsqueda por código y por DNI, la cola de despacho con capacidad limitada, el recorrido completo de un envío con su historial y los casos inválidos, cada uno con su mensaje de error.

## Cambios del TP 4

- **`RegistroCentral` reemplaza a `Sistema`.** `Sistema` ya guardaba y buscaba los envíos; ahora la clase se llama `RegistroCentral` y también guarda clientes y sucursales. Solo registra, busca y lista. Las acciones del negocio (recibir, despachar, entregar) siguen en `Sucursal` y `Envio`. Hay una sola instancia, creada en el `main`.
- **Envíos en un `HashMap<Integer, Envio>`.** La clave es el código de seguimiento. `registrarEnvio` rechaza un código repetido y `buscarEnvio` avisa si el código no existe, en los dos casos con una excepción. El envío pasó de tener un id de texto (`"ENV001"`) a un código numérico.
- **Sucursales en un `HashMap<Integer, Sucursal>`** (parte opcional), con su código como clave y el mismo control de duplicados.
- **Cola de despacho en cada `Sucursal`.** `recibirEnvio` agrega el envío al final de una `Queue<Envio>` y `despachar(int cantidad)` hace salir como máximo esa cantidad, respetando el orden de llegada. Si la cola está vacía o la cantidad no es válida, lanza una excepción. Reemplaza al antiguo `despacharEnvio(envio)`: como solo salen los envíos que están en la cola de esa sucursal, ya no puede pasar que una sucursal despache un envío que recibió otra.
- **Búsqueda secuencial de clientes.** Los clientes se guardan en una `ArrayList<Cliente>` y `buscarClienteSecuencial(int dni)` la recorre desde el principio. El cliente ahora se identifica por su DNI y responde `tieneDni(dni)`, así el registro no necesita pedirle el dato con un getter.
- **El registro guarda los mismos objetos, no copias.** Si se busca un envío y se le registra un movimiento, el cambio queda en todo el sistema sin volver a guardarlo.

## Diagramas

Los diagramas corresponden al TP 2.1 (el TP 4 no pide diagramas).

### Diagrama de clases

![Diagrama de clases](diagramas/diagrama_clases_tp2_1.png)

### Secuencia: recibir un envío

![Secuencia recibir envío](diagramas/secuencia_recibir_envio.png)

### Secuencia: consultar el último movimiento

![Secuencia último movimiento](diagramas/secuencia_ultimo_movimiento.png)

## Mejoras realizadas

### Correcciones del TP2

- **Excepciones en lugar de booleanos.** Los métodos `recibir`, `despachar` y `entregar` de `Envio` ya no devuelven `true` o `false` para avisar si la operación salió bien. Ahora son `void` y lanzan una excepción cuando la operación no es válida. Los booleanos quedaron solo en métodos informativos, como `todosEntregados()`.
- **Se eliminó `avanzarEstado()` de `Paquete`.** Ese método concentraba todas las transiciones en una cadena de `if`. Lo reemplacé por tres acciones concretas: `recibir()`, `despachar()` y `entregar()`. Cada una valida su propia regla y lanza una excepción si la transición no corresponde.
- **Se agregó la acción `entregar`.** Antes la entrega ocurría sola dentro de `recibir`, según la cantidad de veces que se recibía el envío. Ahora es una operación explícita de `Sucursal`, `Envio` y `Paquete`.

### Requisitos del TP 2.1

- **Consultas del historial.** `Envio` tiene `obtenerHistorial()`, `obtenerSucursalesRecorridas()` y `obtenerUltimoMovimiento()`. Devuelven los objetos y es `App` la que los muestra. Ninguna clase del modelo imprime por pantalla.
- **Excepciones para los casos inválidos.** Entregar un envío no despachado, despachar un envío ya entregado, registrar un envío sin paquetes, registrar un movimiento incoherente, recibir un envío que está en otra etapa y operar sobre un envío inexistente.
- **Validaciones como métodos privados.** Las reglas de negocio tienen nombre propio y se reutilizan: `estaFinalizado()`, `estaEnSucursal()`, `estaEnViaje()` y `estaEn(sucursal)` en `Envio`; `puedeRecibirse()`, `estaEnPreparacion()` y `fueDespachado()` en `Paquete`.
- **Cambio de estado sin cadenas de `if` ni `switch`.** Cada objeto es dueño de su estado y decide si la operación es válida.
- **Colaboración por mensajes.** `App` le pide a `Sucursal`, `Sucursal` le pide a `Envio` y `Envio` le pide a `Paquete`. `App` nunca modifica el estado de un paquete, y `Envio` le pregunta al paquete `estaEntregado()` en lugar de pedirle el estado para compararlo.
- **Las excepciones se lanzan en el modelo y se atrapan en `App`.** La clase que conoce la regla es la que lanza la excepción, y `App` es la única que muestra el mensaje al usuario.

## Mejoras posibles a futuro

- **Excepciones propias del dominio.** Hoy uso las excepciones estándar de Java (`IllegalStateException`, `IllegalArgumentException`, `NoSuchElementException`). Se podrían crear excepciones propias, como `EnvioNoEncontradoException`, para que `App` distinga mejor cada tipo de error.
- **Reutilizar el cálculo del costo.** Los tres tipos de envío repiten el mismo recorrido de paquetes y solo cambia el recargo. Se podría dejar el cálculo base en `Envio` y que cada subclase indique solamente su recargo.
- **Validar los paquetes al crear el envío.** Varios métodos de `Envio` revisan que cada paquete no sea `null`. Se podría validar una sola vez en el constructor, o usar una lista en lugar de un arreglo.
- **Estados más expresivos.** Para distinguir mejor "en una sucursal" de "en viaje" se podrían agregar estados propios al enum `EstadoPaquete`.
- **Pruebas automáticas.** Los casos inválidos hoy se prueban a mano desde `App`. Se podrían pasar a pruebas unitarias para verificarlos cada vez que cambie el código.