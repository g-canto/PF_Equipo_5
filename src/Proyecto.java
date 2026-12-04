import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

public class Proyecto {

  static Scanner sc = new Scanner(System.in);

  // Archivo
  static final String ARCHIVO_CLIENTES = "clientes.txt";

  // Arreglos para simplificar
  static final String[] SERVICIOS = {
    "Lavado por Kilo (Ropa diaria)",
    "Lavado y planchado por docena",
    "Planchado Express por pieza",
    "Tintoreria / Ropa delicada",
    "Edredones / Cobijas Grandes",
  };
  static final String[] UNIDADES = { "kg", "dz", "pz", "pz", "pz" };
  static final double[] TARIFAS = { 18.00, 90.00, 10.00, 75.00, 85.00 };
  static final String[] FORMAS_PAGO = {
    "Efectivo",
    "Tarjeta",
    "Transferencia",
  };
  static final int[] DIAS_MES = {
    31,
    28,
    31,
    30,
    31,
    30,
    31,
    31,
    30,
    31,
    30,
    31,
  };

  // Impuestos y descuentos
  static final String CODIGO_DESCUENTO = "FINCUATRI";
  static final double TASA_DESCUENTO = 0.10;
  static final double TASA_IVA = 0.16;

  // Declaracion de los arreglos
  static final int MAX_CLIENTES = 50;
  static int[] folios = new int[MAX_CLIENTES];
  static String[] nombres = new String[MAX_CLIENTES];
  static String[] telefonos = new String[MAX_CLIENTES];
  static boolean[] tienePedido = new boolean[MAX_CLIENTES];
  static double[] totales = new double[MAX_CLIENTES];
  static String[] entregas = new String[MAX_CLIENTES];
  static String[] formasPago = new String[MAX_CLIENTES];
  static String[] fechasEntrega = new String[MAX_CLIENTES];

  // Contadores
  static int totalClientes = 0;
  static int siguienteFolio = 1001;

  static double costoKilo = 18.00;
  static double costoDocenas = 90.00;
  static double costoPlanchado = 10.00;
  static double costoPzDelicada = 75.00;
  static double costoEdredonesCobijas = 85.00;

  //Funciones auxiliares

  static void limpiarConsola() {
    System.out.print("\033[H\033[2J");
    System.out.flush();
  }

  static void pausar(int ms) {
    try {
      Thread.sleep(ms);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  // Archivos

  static void cargarClientes() {
    File archivo = new File(ARCHIVO_CLIENTES);
    try {
      if (!archivo.exists()) {
        archivo.createNewFile();
        System.out.println("Archivo creado: " + ARCHIVO_CLIENTES);
        return;
      }
      leerRegistrosArchivo(archivo);
      System.out.println("Clientes cargados desde archivo: " + totalClientes);
    } catch (IOException e) {
      System.out.println("Error al cargar el archivo: " + e.getMessage());
    }
  }

  static void leerRegistrosArchivo(File archivo) throws IOException {
    BufferedReader br = null;
    try {
      br = new BufferedReader(new FileReader(archivo));
      String linea;
      while (totalClientes < MAX_CLIENTES && (linea = br.readLine()) != null) {
        String limpia = linea.trim();
        if (!limpia.isEmpty()) {
          cargarLineaCliente(limpia);
        }
      }
    } finally {
      if (br != null) {
        br.close();
      }
    }
  }

  static void cargarLineaCliente(String linea) {
    String[] partes = linea.split(";");
    if (partes.length != 8) {
      return;
    }
    try {
      int folio = Integer.parseInt(partes[0].trim());
      folios[totalClientes] = folio;
      nombres[totalClientes] = partes[1].trim();
      telefonos[totalClientes] = partes[2].trim();
      tienePedido[totalClientes] = Boolean.parseBoolean(partes[3].trim());
      totales[totalClientes] = Double.parseDouble(partes[4].trim());
      entregas[totalClientes] = partes[5].trim();
      formasPago[totalClientes] = partes[6].trim();
      fechasEntrega[totalClientes] = partes[7].trim();
      totalClientes++;
      if (folio >= siguienteFolio) {
        siguienteFolio = folio + 1;
      }
    } catch (NumberFormatException e) {
      System.out.println("Se omitio una linea con formato invalido.");
    }
  }

  static void guardarClientes() {
    PrintWriter pw = null;
    try {
      pw = new PrintWriter(new FileWriter(ARCHIVO_CLIENTES));
      for (int i = 0; i < totalClientes; i++) {
        pw.println(
          folios[i] +
            ";" +
            nombres[i] +
            ";" +
            telefonos[i] +
            ";" +
            tienePedido[i] +
            ";" +
            totales[i] +
            ";" +
            entregas[i] +
            ";" +
            formasPago[i] +
            ";" +
            fechasEntrega[i]
        );
      }
    } catch (IOException e) {
      System.out.println("Error al guardar el archivo: " + e.getMessage());
    } finally {
      if (pw != null) {
        pw.close();
      }
    }
  }

  // Ordenamiento (Burbuja) y búsqueda secuencial en arreglos paralelos

  static void intercambiarTexto(String[] arreglo, int i, int j) {
    String temp = arreglo[i];
    arreglo[i] = arreglo[j];
    arreglo[j] = temp;
  }

  static void intercambiarClientes(int i, int j) {
    int tempFolio = folios[i];
    folios[i] = folios[j];
    folios[j] = tempFolio;

    boolean tempPedido = tienePedido[i];
    tienePedido[i] = tienePedido[j];
    tienePedido[j] = tempPedido;

    double tempTotal = totales[i];
    totales[i] = totales[j];
    totales[j] = tempTotal;

    intercambiarTexto(nombres, i, j);
    intercambiarTexto(telefonos, i, j);
    intercambiarTexto(entregas, i, j);
    intercambiarTexto(formasPago, i, j);
    intercambiarTexto(fechasEntrega, i, j);
  }

  static void ordenarPorNombre() {
    for (int i = 0; i < totalClientes - 1; i++) {
      for (int j = 0; j < totalClientes - 1 - i; j++) {
        if (nombres[j].compareToIgnoreCase(nombres[j + 1]) > 0) {
          intercambiarClientes(j, j + 1);
        }
      }
    }
  }

  static int buscarPorFolio(int folioBuscado) {
    for (int i = 0; i < totalClientes; i++) {
      if (folios[i] == folioBuscado) {
        return i;
      }
    }
    return -1;
  }

  static int buscarPorNombre(String nombreBuscado) {
    String buscado = nombreBuscado.trim().toLowerCase();
    for (int i = 0; i < totalClientes; i++) {
      if (nombres[i].toLowerCase().equals(buscado)) {
        return i;
      }
    }
    return -1;
  }

  static int buscarPorTelefono(String telBuscado) {
    String buscado = telBuscado.trim();
    for (int i = 0; i < totalClientes; i++) {
      if (telefonos[i].equals(buscado)) {
        return i;
      }
    }
    return -1;
  }

  // Validación y lectura de entradas

  static boolean esNombreValido(String texto) {
    if (texto.length() < 2) {
      return false;
    }
    boolean tieneLetra = false;
    for (char c : texto.toCharArray()) {
      if (Character.isLetter(c)) {
        tieneLetra = true;
      } else if (!Character.isWhitespace(c)) {
        return false;
      }
    }
    return tieneLetra;
  }

  static int leerFolio(String mensaje) {
    while (true) {
      System.out.print(mensaje);
      String entrada = sc.nextLine().trim();
      try {
        int folio = Integer.parseInt(entrada);
        if (folio >= 0) {
          return folio;
        }
        System.out.println("El folio no puede ser negativo.");
      } catch (NumberFormatException e) {
        System.out.println("Folio invalido. Escriba solo numeros.");
      }
    }
  }

  static String leerNombreCliente(String mensaje) {
    while (true) {
      System.out.print(mensaje);
      String entrada = sc.nextLine().trim();
      if (entrada.isEmpty()) {
        System.out.println("El nombre no puede estar vacio.");
      } else if (entrada.equalsIgnoreCase("x")) {
        return "x";
      } else if (esNombreValido(entrada)) {
        return entrada;
      } else {
        System.out.println("Use al menos 2 letras y solo letras o espacios.");
      }
    }
  }

  static String leerTelefonoCliente(String mensaje) {
    while (true) {
      System.out.print(mensaje);
      String entrada = sc.nextLine().trim();
      if (entrada.isEmpty()) {
        System.out.println("El telefono no puede estar vacio.");
      } else if (entrada.equals("0")) {
        return "0";
      } else if (entrada.matches("\\d{10}")) {
        return entrada;
      } else {
        System.out.println("Numero invalido (debe tener 10 digitos).");
      }
    }
  }

  static String leerTextoNoVacio(String mensaje) {
    while (true) {
      System.out.print(mensaje);
      String texto = sc.nextLine().trim().replace(";", "");
      if (!texto.isEmpty()) {
        return texto;
      }
      System.out.println("Este campo no puede estar vacio.");
    }
  }

  static boolean esFechaValida(String fecha) {
    if (!fecha.matches("\\d{2}/\\d{2}/\\d{4}")) {
      return false;
    }
    String[] partes = fecha.split("/");
    int dia = Integer.parseInt(partes[0]);
    int mes = Integer.parseInt(partes[1]);
    int anio = Integer.parseInt(partes[2]);
    if (mes < 1 || mes > 12 || anio < 2020) {
      return false;
    }
    return dia >= 1 && dia <= DIAS_MES[mes - 1];
  }

  static int leerEnteroEnRango(String mensaje, int minimo, int maximo) {
    while (true) {
      System.out.print(mensaje);
      String entrada = sc.nextLine().trim();
      try {
        int valor = Integer.parseInt(entrada);
        if (valor >= minimo && valor <= maximo) {
          return valor;
        }
        System.out.println(
          "Opcion fuera de rango (" + minimo + "-" + maximo + ")."
        );
      } catch (NumberFormatException e) {
        System.out.println("Entrada invalida. Escriba solo numeros enteros.");
      }
    }
  }

  static int leerEnteroPositivo(String mensaje) {
    while (true) {
      System.out.print(mensaje);
      String entrada = sc.nextLine().trim();
      try {
        int valor = Integer.parseInt(entrada);
        if (valor <= 0) {
          throw new IllegalArgumentException("debe ser mayor a 0.");
        }
        return valor;
      } catch (NumberFormatException e) {
        System.out.println("Entrada invalida. Escriba solo numeros enteros.");
      } catch (IllegalArgumentException e) {
        System.out.println("Cantidad invalida: " + e.getMessage());
      }
    }
  }

  static double leerDecimalPositivo(String mensaje) {
    while (true) {
      System.out.print(mensaje);
      String entrada = sc.nextLine().trim();
      try {
        double valor = Double.parseDouble(entrada);
        if (valor <= 0) {
          throw new IllegalArgumentException("debe ser mayor a 0.");
        }
        return valor;
      } catch (NumberFormatException e) {
        System.out.println("Entrada invalida. Escriba un numero valido.");
      } catch (IllegalArgumentException e) {
        System.out.println("Cantidad invalida: " + e.getMessage());
      }
    }
  }
   static String leerFecha(String mensaje) {
    while (true) {
      System.out.print(mensaje);
      String fecha = sc.nextLine().trim();
      if (esFechaValida(fecha)) {
        return fecha;
      }
      System.out.println(
        "Fecha invalida. Use el formato DD/MM/AAAA (ej. 19/10/2026)."
      );
    }
  }

  static boolean leerConfirmacion(String mensaje) {
    while (true) {
      System.out.print(mensaje);
      String respuesta = sc.nextLine().trim().toLowerCase();
      if (respuesta.equals("s")) {
        return true;
      }
      if (respuesta.equals("n")) {
        return false;
      }
      System.out.println("Responda 's' para si o 'n' para no.");
    }
  }
 static boolean validarCodigoDescuento() {
    while (true) {
      System.out.print("Ingrese el codigo de descuento (x para cancelar): ");
      String codigo = sc.nextLine().trim();
      if (codigo.isEmpty()) {
        System.out.println("El codigo no puede estar vacio.");
      } else if (codigo.equalsIgnoreCase("x")) {
        System.out.println("Continuando sin descuento.");
        return false;
      } else if (codigo.equalsIgnoreCase(CODIGO_DESCUENTO)) {
        System.out.println("Codigo valido. 10% de descuento aplicado.");
        return true;
      } else {
        System.out.println(
          "Codigo invalido. Intente de nuevo o escriba 'x' para cancelar."
        );
      }
    }
  }

  static String leerTipoEntrega() {
    System.out.println("Tipo de entrega: 1. Mostrador | 2. Domicilio");
    int tipo = leerEnteroEnRango("Seleccione tipo de entrega (1-2): ", 1, 2);
    if (tipo == 1) {
      return "Mostrador";
    }
    String direccion = leerTextoNoVacio("Ingrese direccion de entrega: ");
    return "Domicilio (" + direccion + ")";
  }

  static String leerFormaPago() {
    System.out.println(
      "Forma de pago: 1. Efectivo | 2. Tarjeta | 3. Transferencia"
    );
    int opcion = leerEnteroEnRango("Seleccione forma de pago (1-3): ", 1, 3);
    return FORMAS_PAGO[opcion - 1];
  }

  static boolean preguntarCupon() {
    if (leerConfirmacion("¿Cuenta con codigo de descuento? (s/n): ")) {
      return validarCodigoDescuento();
    }
    return false;
  }


  //Funciones del Menu

  static void mostrarMenuPrincipal(boolean hayCliente) {
    System.out.println(" - B U B B L E S O F T - ");
    if (hayCliente) {
      System.out.println(" *Cliente Registrado*");
    }
    System.out.println("1. Registrar Nuevo Cliente");
    System.out.println("2. Nuevo Pedido");
    System.out.println("3. Catalogo de Tarifas y Servicios");
    System.out.println("4. Consultar Estado de Pedido");
    System.out.println("5. Salir");
    System.out.print("Seleccione una opcion (1-5): ");
  }

  static void mostrarRegistroClientesNombre() {
    System.out.println("DATOS DEL CLIENTE");
    System.out.print("Ingrese Nombre (x para cancelar): ");
  }

  static void mostrarRegistroClienteTelefono() {
    System.out.print("Ingrese Numero Telefonico (0 para cancelar): ");
  }

  static void mostrarMenuNuevoPedido(String nombre, String telefono) {
    System.out.println("Registro de Nuevo Pedido");
    System.out.println("DATOS DEL CLIENTE");
    System.out.println("Nombre: " + nombre);
    System.out.println("Telefono: " + telefono);
    System.out.println("----------------------------------------");
    mostrarCatalogoServiciosyTarifas();
    System.out.println("6. Terminar pedido y generar ticket");
  }

  static void mostrarCatalogoServiciosyTarifas() {
    System.out.println("1. Lavado por Kilo (Ropa diaria).......$18.00/kg");
    System.out.println("2. Lavado y planchado por docena .......$90.00/dz");
    System.out.println("3. Planchado Express por pieza..........$10.00/pieza");
    System.out.println(
      "4. Tintoreria / Ropa delicada por pieza.......$75.00/pz"
    );
    System.out.println(
      "5. Endredones / Cobijas Grandes por pieza.......$85.00/pz"
    );
  }

  static void mostrarMenuConsulta() {
    System.out.println("\nCONSULTAR ESTADO DE PEDIDO");
    imprimirSeparador('-', 46);
    System.out.println("1. Por Folio de consulta");
    System.out.println("2. Por Nombre del Cliente");
    System.out.println("3. Por Numero de Telefono");
    System.out.println("4. Ver directorio de clientes (Ordenado A-Z)");
    System.out.println("5. Regresar al menu principal");
    imprimirSeparador('-', 46);
  }
   static void mostrarEncabezadoTicket(
    int indice,
    String prendas,
    String entrega,
    String pago,
    String fechaRec,
    String fechaEnt
  ) {
    System.out.println();
    imprimirSeparador('=', 50);
    System.out.println("            - B U B B L E S O F T -");
    System.out.println("                TICKET DE COMPRA");
    imprimirSeparador('=', 50);
    System.out.println("Folio:           " + folios[indice]);
    System.out.println("Cliente:         " + nombres[indice]);
    System.out.println("Telefono:        " + telefonos[indice]);
    System.out.println("Tipo de prendas: " + prendas);
    System.out.println("Tipo de entrega: " + entrega);
    System.out.println("Forma de pago:   " + pago);
    System.out.println("Fecha recepcion: " + fechaRec);
    System.out.println("Fecha entrega:   " + fechaEnt + " (24 hrs)");
    imprimirSeparador('-', 50);
    System.out.println("DETALLE DEL PEDIDO:");
  }

  static void mostrarDetalleServicios(double[] cantidades) {
    for (int i = 0; i < cantidades.length; i++) {
      if (cantidades[i] > 0) {
        double importe = cantidades[i] * TARIFAS[i];
        if (i == 0) {
          System.out.printf(
            "- %s (%.2f %s): $%.2f\n",
            SERVICIOS[i],
            cantidades[i],
            UNIDADES[i],
            importe
          );
        } else {
          System.out.printf(
            "- %s (%.0f %s): $%.2f\n",
            SERVICIOS[i],
            cantidades[i],
            UNIDADES[i],
            importe
          );
        }
      }
    }
  }

  static void mostrarTotalesTicket(
    double subtotal,
    double descuento,
    double iva,
    double totalPagar,
    boolean tieneCupon
  ) {
    imprimirSeparador('-', 50);
    System.out.printf("Subtotal:                    $%.2f\n", subtotal);
    if (tieneCupon) {
      System.out.printf(
        "Descuento (%s - 10%%): -$%.2f\n",
        CODIGO_DESCUENTO,
        descuento
      );
    } else {
      System.out.printf("Descuento (0%%):             -$%.2f\n", descuento);
    }
    System.out.printf("IVA (16%%):                   $%.2f\n", iva);
    System.out.printf("TOTAL A PAGAR:               $%.2f\n", totalPagar);
    imprimirSeparador('=', 50);
    System.out.println("           ¡GRACIAS POR SU COMPRA!");
    System.out.println("      Sus prendas estaran listas en 24 hrs");
    imprimirSeparador('=', 50);
  }

  static void mostrarDatosCliente(int indice) {
    System.out.println("\n--- CLIENTE ENCONTRADO ---");
    System.out.println("Folio:            " + folios[indice]);
    System.out.println("Nombre:           " + nombres[indice]);
    System.out.println("Telefono:         " + telefonos[indice]);
    if (tienePedido[indice]) {
      System.out.println("Estado:           En proceso");
      System.out.println("Tipo de entrega:  " + entregas[indice]);
      System.out.println("Forma de pago:    " + formasPago[indice]);
      System.out.println("Fecha de entrega: " + fechasEntrega[indice]);
      System.out.printf("Total acumulado:  $%.2f\n", totales[indice]);
    } else {
      System.out.println("Estado:           Sin pedidos registrados.");
    }
  }

  static void mostrarDirectorioOrdenado() {
    ordenarPorNombre();
    System.out.println("\nDIRECTORIO DE CLIENTES (ORDENADO A-Z)");
    imprimirSeparador('=', 74);
    for (int i = 0; i < totalClientes; i++) {
      String estado = "Sin pedido";
      if (tienePedido[i]) {
        estado = String.format(
          "En proceso ($%.2f | Entrega: %s)",
          totales[i],
          fechasEntrega[i]
        );
      }
      System.out.printf(
        "Folio: %d | Nombre: %-18s | Tel: %s | %s\n",
        folios[i],
        nombres[i],
        telefonos[i],
        estado
      );
    }
    imprimirSeparador('=', 74);
  }

  static void mostrarTicket(
    String nombre,
    String telefono,
    double peso,
    int numDocenas,
    int piezasPlanchado,
    int piezasDelicadas,
    int numEdredonesCobijas,
    double subtotal,
    double descuento,
    double iva,
    double total
  ) {
    System.out.println("========================================");
    System.out.println("       - B U B B L E S O F T -          ");
    System.out.println("            TICKET DE COMPRA            ");
    System.out.println("========================================");
    System.out.println("Cliente: " + nombre);
    System.out.println("Telefono: " + telefono);
    System.out.println("----------------------------------------");
    System.out.println("DETALLE DEL PEDIDO:");
    if (peso > 0) {
      System.out.println(
        "- Lavado por Kilo (" + peso + " kg): $" + (peso * costoKilo)
      );
    }
    if (numDocenas > 0) {
      System.out.println(
        "- Lavado por Docena (" +
          numDocenas +
          " dz): $" +
          (numDocenas * costoDocenas)
      );
    }
    if (piezasPlanchado > 0) {
      System.out.println(
        "- Planchado Express (" +
          piezasPlanchado +
          " pz): $" +
          (piezasPlanchado * costoPlanchado)
      );
    }
    if (piezasDelicadas > 0) {
      System.out.println(
        "- Ropa Delicada (" +
          piezasDelicadas +
          " pz): $" +
          (piezasDelicadas * costoPzDelicada)
      );
    }
    if (numEdredonesCobijas > 0) {
      System.out.println(
        "- Edredones/Cobijas (" +
          numEdredonesCobijas +
          " pz): $" +
          (numEdredonesCobijas * costoEdredonesCobijas)
      );
    }
    System.out.println("----------------------------------------");
    System.out.printf("Subtotal:          $%.2f\n", subtotal);
    System.out.printf("Descuento (10%%):  -$%.2f\n", descuento);
    System.out.printf("IVA (16%%):         $%.2f\n", iva);
    System.out.printf("TOTAL A PAGAR:     $%.2f\n", total);
    System.out.println("========================================");
  }

  // funciones de validacion

  static int leerOpcionMenuPrincipal() {
    int opcion = 0;
    do {
      opcion = sc.nextInt();
      if (opcion < 1 || opcion > 5) {
        System.out.print("Opcion invalida, intenta de nuevo: ");
      }
    } while (opcion < 1 || opcion > 5);
    return opcion;
  }

  static int leerOpcionPedido() {
    int opcion;
    do {
      opcion = sc.nextInt();
      if (opcion < 1 || opcion > 6) {
        System.out.println("Opcion invalida");
      }
    } while (opcion < 1 || opcion > 6);
    return opcion;
  }

  static int leerOpcionConsulta() {
    int opcion;
    do {
      opcion = sc.nextInt();
      if (opcion < 1 || opcion > 4) {
        System.out.print("Opcion invalida, intenta de nuevo: ");
      }
    } while (opcion < 1 || opcion > 4);
    return opcion;
  }

  static String leerNombreCliente() {
    String nombre = "";
    boolean nombreValido = false;
    do {
      nombre = sc.nextLine().trim();
      if (nombre.equalsIgnoreCase("x")) {
        return "x";
      } else if (
        nombre.length() >= 2 && nombre.matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+")
      ) {
        nombreValido = true;
      } else {
        System.out.println(
          "Error: El nombre debe tener al menos 2 letras y no contener numeros o simbolos."
        );
        System.out.print("Intente otra vez: ");
      }
    } while (!nombreValido);
    return nombre;
  }

  static String leerTelefonoCliente() {
    String telefono = "";
    do {
      telefono = sc.nextLine().trim();
      if (telefono.equals("0")) {
        return "0";
      }
      if (telefono.length() != 10) {
        System.out.println("Numero Invalido, intente de nuevo");
      }
    } while (telefono.length() != 10);
    return telefono;
  }

  //Funciones de procesos

  static double calcularSubtotalInicial(
    double peso,
    int numDocenas,
    int piezasPlanchado,
    int piezasDelicadas,
    int numEdredonesCobijas
  ) {
    double subtotalPorKilo = peso * costoKilo;
    double subtotalPorDocena = numDocenas * costoDocenas;
    double subtotalPlanchadoExpress = piezasPlanchado * costoPlanchado;
    double subtotalDelicados = piezasDelicadas * costoPzDelicada;
    double subtotalEdredonCobija = numEdredonesCobijas * costoEdredonesCobijas;

    return (
      subtotalPorKilo +
      subtotalPorDocena +
      subtotalPlanchadoExpress +
      subtotalDelicados +
      subtotalEdredonCobija
    );
  }

  static double calcularSubtotal(double[] cantidades) {
    double subtotal = 0;
    for (int i = 0; i < cantidades.length; i++) {
      subtotal += cantidades[i] * TARIFAS[i];
    }
    return subtotal;
  }

  static double calcularDescuento(double subtotal, boolean tieneCupon) {
    if (tieneCupon) {
      return subtotal * TASA_DESCUENTO;
    }
    return 0;
  }

  static double calcularIva(double subtotal, double descuento) {
    double subtotalConDescuento = subtotal - descuento;
    return subtotalConDescuento * TASA_IVA;
  }

  static String calcularFechaEntrega(String fechaRecepcion) {
    String[] partes = fechaRecepcion.split("/");
    int dia = Integer.parseInt(partes[0]) + 1;
    int mes = Integer.parseInt(partes[1]);
    int anio = Integer.parseInt(partes[2]);
    if (dia > DIAS_MES[mes - 1]) {
      dia = 1;
      mes++;
      if (mes > 12) {
        mes = 1;
        anio++;
      }
    }
    return String.format("%02d/%02d/%04d", dia, mes, anio);
  }


  static double calcularIva(double subtotalConDescuento) {
    return subtotalConDescuento * 0.16;
  }



  static void agregarRegistroCliente(String nombre, String telefono) {
    folios[totalClientes] = siguienteFolio;
    nombres[totalClientes] = nombre;
    telefonos[totalClientes] = telefono;
    tienePedido[totalClientes] = false;
    totales[totalClientes] = 0.0;
    entregas[totalClientes] = "N/A";
    formasPago[totalClientes] = "N/A";
    fechasEntrega[totalClientes] = "N/A";

    System.out.println("\nCliente registrado con exito.");
    System.out.println("Folio asignado: " + siguienteFolio);

    totalClientes++;
    siguienteFolio++;
    guardarClientes();
  
  }
 static void agregarServicio(int opcion, double[] cantidades) {
    int pos = opcion - 1;
    if (pos == 0) {
      cantidades[pos] += leerDecimalPositivo("Ingrese los kilos de ropa: ");
    } else {
      cantidades[pos] += leerEnteroPositivo(
        "Ingrese la cantidad (" + UNIDADES[pos] + "): "
      );
    }
    System.out.println("Servicio agregado al carrito.");
  }
  static int confirmarPedido(
    int indice,
    double totalPedido,
    String entrega,
    String pago,
    String fechaEnt
  ) {
    System.out.println("1. Confirmar pago y finalizar");
    System.out.println("2. Modificar pedido");
    System.out.println("3. Cancelar pedido");
    int decision = leerEnteroEnRango("Seleccione una opcion (1-3): ", 1, 3);
    if (decision == 1) {
      totales[indice] += totalPedido;
      tienePedido[indice] = true;
      entregas[indice] = entrega;
      formasPago[indice] = pago;
      fechasEntrega[indice] = fechaEnt;
      guardarClientes();
      System.out.println("Pedido confirmado y guardado.");
    } else if (decision == 3) {
      System.out.println("Pedido cancelado.");
    }
    return decision;
  }
    static void imprimirSeparador(char caracter, int longitud) {
    for (int i = 0; i < longitud; i++) {
      System.out.print(caracter);
    }
    System.out.println();
  }

  static void esperarEnter() {
    System.out.print("\nPresione Enter para continuar...");
    sc.nextLine();
  }

  static void mostrarMenuPrincipal() {
    System.out.println();
    imprimirSeparador('=', 46);
    System.out.println("           - B U B B L E S O F T -");
    System.out.println(
      " Clientes registrados: " + totalClientes + "/" + MAX_CLIENTES
    );
    imprimirSeparador('-', 46);
    System.out.println("1. Registrar Nuevo Cliente");
    System.out.println("2. Nuevo Pedido");
    System.out.println("3. Catalogo de Tarifas y Servicios");
    System.out.println("4. Consultar Estado de Pedido");
    System.out.println("5. Salir");
    imprimirSeparador('-', 46);
  }

  static void mostrarCatalogoServicios() {
    for (int i = 0; i < SERVICIOS.length; i++) {
      System.out.printf(
        "%d. %-32s $%.2f/%s\n",
        (i + 1),
        SERVICIOS[i],
        TARIFAS[i],
        UNIDADES[i]
      );
    }
  }

  static void mostrarMenuPedido(int indice) {
    System.out.println("\nREGISTRO DE NUEVO PEDIDO");
    System.out.println(
      "Folio: " + folios[indice] + " | Cliente: " + nombres[indice]
    );
    imprimirSeparador('-', 48);
    mostrarCatalogoServicios();
    System.out.println("6. Terminar pedido y generar ticket");
    imprimirSeparador('-', 48);
  }
  static void registrarCliente() {
    if (totalClientes >= MAX_CLIENTES) {
      System.out.println("Capacidad maxima de clientes alcanzada.");
      return;
    }
    System.out.println("\nREGISTRO DE NUEVO CLIENTE");
    imprimirSeparador('-', 46);
    String nuevoNombre = leerNombreCliente(
      "Ingrese Nombre (x para cancelar): "
    );
    if (nuevoNombre.equalsIgnoreCase("x")) {
      System.out.println("Registro cancelado.");
      return;
    }
    String nuevoTelefono = leerTelefonoCliente(
      "Ingrese Telefono de 10 digitos (0 para cancelar): "
    );
    if (nuevoTelefono.equals("0")) {
      System.out.println("Registro cancelado.");
      return;
    }
    agregarRegistroCliente(nuevoNombre, nuevoTelefono);
  }

  static int seleccionarCliente() {
    ordenarPorNombre();
    System.out.println("\nSELECCIONAR CLIENTE PARA EL PEDIDO");
    imprimirSeparador('-', 48);
    for (int i = 0; i < totalClientes; i++) {
      System.out.printf(
        "%d. [Folio: %d] %s - Tel: %s\n",
        (i + 1),
        folios[i],
        nombres[i],
        telefonos[i]
      );
    }
    System.out.println((totalClientes + 1) + ". Cancelar y volver");
    imprimirSeparador('-', 48);

    int seleccion = leerEnteroEnRango(
      "Seleccione el numero de cliente: ",
      1,
      totalClientes + 1
    );
    if (seleccion == totalClientes + 1) {
      return -1;
    }
    return seleccion - 1;
  }

  static int finalizarPedido(int indice, double[] cantidades) {
    double subtotal = calcularSubtotal(cantidades);
    if (subtotal <= 0) {
      System.out.println("No se agregaron servicios al pedido.");
      return 3;
    }
    String prendas = leerTextoNoVacio("Tipo de prendas (ej. Ropa diaria): ");
    String fechaRec = leerFecha("Fecha de recepcion (DD/MM/AAAA): ");
    String fechaEnt = calcularFechaEntrega(fechaRec);
    String entrega = leerTipoEntrega();
    String pago = leerFormaPago();
    boolean tieneCupon = preguntarCupon();

    double descuento = calcularDescuento(subtotal, tieneCupon);
    double iva = calcularIva(subtotal, descuento);
    double totalPedido = (subtotal - descuento) + iva;

    mostrarEncabezadoTicket(indice, prendas, entrega, pago, fechaRec, fechaEnt);
    mostrarDetalleServicios(cantidades);
    mostrarTotalesTicket(subtotal, descuento, iva, totalPedido, tieneCupon);
    return confirmarPedido(indice, totalPedido, entrega, pago, fechaEnt);
  }

  static void gestionarPedido() {
    if (totalClientes == 0) {
      System.out.println("Registra al menos un cliente primero.");
      return;
    }
    int indice = seleccionarCliente();
    if (indice == -1) {
      return;
    }
    double[] cantidades = new double[SERVICIOS.length];
    boolean terminar = false;
    while (!terminar) {
      mostrarMenuPedido(indice);
      int opcion = leerEnteroEnRango("Seleccione una opcion (1-6): ", 1, 6);
      if (opcion >= 1 && opcion <= 5) {
        agregarServicio(opcion, cantidades);
      } else {
        int decision = finalizarPedido(indice, cantidades);
        terminar = (decision != 2);
      }
    }
  }
  static void verCatalogo() {
    System.out.println("\nCATALOGO DE TARIFAS Y SERVICIOS");
    imprimirSeparador('-', 48);
    mostrarCatalogoServicios();
    imprimirSeparador('-', 48);
    esperarEnter();
  }

  static void mostrarResultadoBusqueda(int indice) {
    if (indice == -1) {
      System.out.println("No se encontro ningun cliente con ese dato.");
    } else {
      mostrarDatosCliente(indice);
    }
    esperarEnter();
  }

  static void consultarPorFolio() {
    System.out.println("\nCONSULTA POR FOLIO");
    int folio = leerFolio("Ingrese Folio del Cliente (0 para cancelar): ");
    if (folio != 0) {
      mostrarResultadoBusqueda(buscarPorFolio(folio));
    }
  }

  static void consultarPorNombre() {
    System.out.println("\nCONSULTA POR NOMBRE");
    String nombre = leerNombreCliente(
      "Ingrese Nombre del Cliente (x para cancelar): "
    );
    if (!nombre.equalsIgnoreCase("x")) {
      mostrarResultadoBusqueda(buscarPorNombre(nombre));
    }
  }

  static void consultarPorTelefono() {
    System.out.println("\nCONSULTA POR TELEFONO");
    String telefono = leerTelefonoCliente(
      "Ingrese Telefono de 10 digitos (0 para cancelar): "
    );
    if (!telefono.equals("0")) {
      mostrarResultadoBusqueda(buscarPorTelefono(telefono));
    }
  }

  static void gestionarConsulta() {
    if (totalClientes == 0) {
      System.out.println("No hay clientes registrados para consultar.");
      return;
    }
    int opcion;
    do {
      mostrarMenuConsulta();
      opcion = leerEnteroEnRango("Seleccione una opcion (1-5): ", 1, 5);
      switch (opcion) {
        case 1:
          consultarPorFolio();
          break;
        case 2:
          consultarPorNombre();
          break;
        case 3:
          consultarPorTelefono();
          break;
        case 4:
          mostrarDirectorioOrdenado();
          esperarEnter();
          break;
        case 5:
          System.out.println("Regresando al menu principal...");
          break;
      }
    } while (opcion != 5);
  }
  public static void main(String[] args) {
    int opcionMenu, opcionPedido, opcionConsulta;
    String nombre = "",
      telefono = "";
    boolean hayCliente = false;
    boolean hayPedido = false;

    // Variables del pedido y totales
    double peso = 0;
    int numDocenas = 0;
    int piezasPlanchado = 0;
    int piezasDelicadas = 0;
    int numEdredonesCobijas = 0;
    double subtotal = 0,
      descuento = 0,
      iva = 0,
      total = 0;

    limpiarConsola();

    do {
      limpiarConsola();
      mostrarMenuPrincipal(hayCliente);
      opcionMenu = leerOpcionMenuPrincipal();
      sc.nextLine(); // Limpiar el buffer

      switch (opcionMenu) {
        case 1:
          limpiarConsola();
          mostrarRegistroClientesNombre();
          nombre = leerNombreCliente();

          if (nombre.equalsIgnoreCase("x")) {
            System.out.println("Registro cancelado.");
            pausar(1000);
            break; // Sale del switch y regresa al menú principal
          }

          mostrarRegistroClienteTelefono();
          telefono = leerTelefonoCliente();

          if (telefono.equals("0")) {
            System.out.println("Registro cancelado.");
            pausar(1000);
            break;
          }

          hayCliente = true;
          hayPedido = false; // Reiniciar estado de pedido para nuevo cliente
          break;
        case 2:
          if (hayCliente) {
            // Reiniciar contadores para el carrito actual
            peso = 0;
            numDocenas = 0;
            piezasPlanchado = 0;
            piezasDelicadas = 0;
            numEdredonesCobijas = 0;

            do {
              limpiarConsola();
              mostrarMenuNuevoPedido(nombre, telefono);
              System.out.print("Seleccione una opcion (1-6): ");
              opcionPedido = leerOpcionPedido();

              switch (opcionPedido) {
                case 1:
                  System.out.print("Ingrese los kilos de ropa: ");
                  peso += sc.nextDouble();
                  System.out.println("Agregado al carrito.");
                  pausar(800);
                  break;
                case 2:
                  System.out.print("Ingrese el numero de docenas: ");
                  numDocenas += sc.nextInt();
                  System.out.println("Agregado al carrito.");
                  pausar(800);
                  break;
                case 3:
                  System.out.print(
                    "Ingrese el numero de piezas para planchado: "
                  );
                  piezasPlanchado += sc.nextInt();
                  System.out.println("Agregado al carrito.");
                  pausar(800);
                  break;
                case 4:
                  System.out.print("Ingrese el numero de piezas delicadas: ");
                  piezasDelicadas += sc.nextInt();
                  System.out.println("Agregado al carrito.");
                  pausar(800);
                  break;
                case 5:
                  System.out.print("Ingrese el numero de edredones/cobijas: ");
                  numEdredonesCobijas += sc.nextInt();
                  System.out.println("Agregado al carrito.");
                  pausar(800);
                  break;
                case 6:
                  sc.nextLine(); // Limpiar el buffer
                  subtotal = calcularSubtotalInicial(
                    peso,
                    numDocenas,
                    piezasPlanchado,
                    piezasDelicadas,
                    numEdredonesCobijas
                  );

                  if (subtotal > 0) {
                    System.out.print("¿Cuenta con cupon de descuento? (s/n): ");
                    String respCupon = sc.nextLine().trim();
                    boolean tieneCupon = respCupon.equalsIgnoreCase("s");

                    descuento = calcularDescuento(subtotal, tieneCupon);
                    double subtotalConDescuento = subtotal - descuento;
                    iva = calcularIva(subtotalConDescuento);
                    total = subtotalConDescuento + iva;
                    hayPedido = true;

                    limpiarConsola();
                    mostrarTicket(
                      nombre,
                      telefono,
                      peso,
                      numDocenas,
                      piezasPlanchado,
                      piezasDelicadas,
                      numEdredonesCobijas,
                      subtotal,
                      descuento,
                      iva,
                      total
                    );
                    System.out.print("Presione Enter para volver al menú...");
                    sc.nextLine();
                  } else {
                    System.out.println("No se agregaron servicios al pedido.");
                    pausar(1000);
                  }
                  break;
                default:
                  break;
              }
            } while (opcionPedido != 6);
          } else {
            System.out.println("Registra un cliente primero");
            pausar(1000);
          }
          break;
        case 3:
          limpiarConsola();
          mostrarCatalogoServiciosyTarifas();
          System.out.print("Presione Enter para volver al menú...");
          sc.nextLine();
          break;
        case 4:
          do {
            limpiarConsola();
            mostrarMenuConsulta();
            opcionConsulta = leerOpcionConsulta();
            sc.nextLine(); // Limpiar el buffer

            switch (opcionConsulta) {
              case 1:
                System.out.println("Consulta por folio pendiente...");
                pausar(1000);
                break;
              case 2:
                limpiarConsola();
                System.out.println("CONSULTA POR NOMBRE");
                System.out.print(
                  "Ingrese Nombre del Cliente (x para cancelar): "
                );
                String nombreBuscar = leerNombreCliente();

                if (nombreBuscar.equalsIgnoreCase("x")) {
                  break;
                }

                if (hayCliente && nombreBuscar.equalsIgnoreCase(nombre)) {
                  System.out.println("--- CLIENTE ENCONTRADO ---");
                  System.out.println("Nombre: " + nombre);
                  System.out.println("Telefono: " + telefono);
                  if (hayPedido) {
                    System.out.println("Estado del pedido: En proceso");
                    System.out.printf("Total a pagar: $%.2f", total);
                  } else {
                    System.out.println(
                      "Estado del pedido: Sin pedidos registrados."
                    );
                  }
                } else {
                  System.out.println(
                    "No se encontro ningun cliente con ese nombre."
                  );
                }
                System.out.print("\nPresione Enter para continuar...");
                sc.nextLine();
                break;
              case 3:
                limpiarConsola();
                System.out.println("CONSULTA POR TELEFONO");
                System.out.print(
                  "Ingrese Numero Telefonico (0 para cancelar): "
                );
                String telefonoBuscar = leerTelefonoCliente();

                if (telefonoBuscar.equals("0")) {
                  break;
                }

                if (hayCliente && telefonoBuscar.equals(telefono)) {
                  System.out.println("\n--- CLIENTE ENCONTRADO ---");
                  System.out.println("Nombre: " + nombre);
                  System.out.println("Telefono: " + telefono);
                  if (hayPedido) {
                    System.out.println("Estado del pedido: En proceso");
                    System.out.printf("Total a pagar: $%.2f\n", total);
                  } else {
                    System.out.println(
                      "Estado del pedido: Sin pedidos registrados."
                    );
                  }
                } else {
                  System.out.println(
                    "No se encontro ningun cliente con ese telefono."
                  );
                }
                System.out.print("\nPresione Enter para continuar...");
                sc.nextLine();
                break;
              case 4:
                System.out.println("Regresando al menu principal...");
                pausar(800);
                break;
              default:
                break;
            }
            
          } while (opcionConsulta != 4);
          break;
        case 5:
          System.out.println("Saliendo del programa...");
          break;
      }
    } while (opcionMenu != 5);
  }
}
