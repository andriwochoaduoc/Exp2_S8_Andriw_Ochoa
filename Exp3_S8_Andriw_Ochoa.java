package exp3_s8_andriw_ochoa;

import java.util.*;
import java.time.LocalDate;

/**
 * Exp3_S8_Andriw_Ochoa_Interactivo
 * 
 * Versión interactiva opcional del sistema Teatro Moro.
 * Permite al usuario registrar clientes, eventos, asientos y realizar ventas
 * aplicando descuentos (10% estudiantes, 15% tercera edad).
 */
public class Exp3_S8_Andriw_Ochoa {

    enum CategoriaCliente {
        GENERAL, ESTUDIANTE, TERCERA_EDAD
    }

    static class Descuento {
        private CategoriaCliente categoria;
        private double porcentaje;

        public Descuento(CategoriaCliente categoria, double porcentaje) {
            this.categoria = categoria;
            this.porcentaje = porcentaje;
        }

        public CategoriaCliente getCategoria() { return categoria; }
        public double getPorcentaje() { return porcentaje; }
    }

    static class Cliente {
        private int id;
        private String nombre;

        public Cliente(int id, String nombre) {
            this.id = id;
            this.nombre = nombre;
        }

        public int getId() { return id; }
        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }

        @Override
        public String toString() {
            return "Cliente{id=" + id + ", nombre='" + nombre + "'}";
        }
    }

    static class Asiento {
        private int id;
        private int eventId;
        private String ubicacion;
        private boolean disponible;

        public Asiento(int id, int eventId, String ubicacion, boolean disponible) {
            this.id = id;
            this.eventId = eventId;
            this.ubicacion = ubicacion;
            this.disponible = disponible;
        }

        public int getId() { return id; }
        public int getEventId() { return eventId; }
        public String getUbicacion() { return ubicacion; }
        public boolean isDisponible() { return disponible; }
        public void setDisponible(boolean disponible) { this.disponible = disponible; }

        @Override
        public String toString() {
            return "Asiento{id=" + id + ", ubicacion='" + ubicacion + "', disponible=" + disponible + "}";
        }
    }

    static class Venta {
        private int id;
        private int eventId;
        private int clienteId;
        private int[] asientoIds;
        private int cantidad;
        private double total;
        private String fechaISO;
        private CategoriaCliente categoria;

        public Venta(int id, int eventId, int clienteId, int[] asientoIds, int cantidad, double total, String fechaISO, CategoriaCliente categoria) {
            this.id = id;
            this.eventId = eventId;
            this.clienteId = clienteId;
            this.asientoIds = asientoIds;
            this.cantidad = cantidad;
            this.total = total;
            this.fechaISO = fechaISO;
            this.categoria = categoria;
        }

        @Override
        public String toString() {
            return "Venta{id=" + id + ", evento=" + eventId +
                   ", cliente=" + clienteId + ", cantidad=" + cantidad +
                   ", total=$" + total + ", fecha=" + fechaISO +
                   ", categoria=" + categoria + "}";
        }
    }

    static class Evento {
        private int id;
        private String nombre;
        private List<Venta> ventas;

        public Evento(int id, String nombre) {
            this.id = id;
            this.nombre = nombre;
            this.ventas = new ArrayList<>();
        }

        public int getId() { return id; }
        public String getNombre() { return nombre; }
        public List<Venta> getVentas() { return ventas; }

        public void agregarVenta(Venta v) { ventas.add(v); }

        @Override
        public String toString() {
            return "Evento{id=" + id + ", nombre='" + nombre + "', ventas=" + ventas.size() + "}";
        }
    }

    // === SISTEMA PRINCIPAL ===
    static class SistemaTeatroMoro {
        private Cliente[] clientes = new Cliente[0];
        private Asiento[] asientos = new Asiento[0];
        private Venta[] ventas = new Venta[0];
        private List<Evento> eventos = new ArrayList<>();
        private List<Descuento> descuentos = new ArrayList<>();
        private int seqVenta = 1;
        private int seqAsiento = 1;

        public SistemaTeatroMoro() {
            descuentos.add(new Descuento(CategoriaCliente.ESTUDIANTE, 0.10));
            descuentos.add(new Descuento(CategoriaCliente.TERCERA_EDAD, 0.15));
            descuentos.add(new Descuento(CategoriaCliente.GENERAL, 0.0));
        }

        private <T> T[] append(T[] arr, T item) {
            arr = Arrays.copyOf(arr, arr.length + 1);
            arr[arr.length - 1] = item;
            return arr;
        }

        public void agregarCliente(Cliente c) { clientes = append(clientes, c); }
        public void agregarEvento(int id, String nombre) { eventos.add(new Evento(id, nombre)); }

        public Asiento agregarAsiento(int eventId, String ubicacion) {
            Asiento a = new Asiento(seqAsiento++, eventId, ubicacion, true);
            asientos = append(asientos, a);
            return a;
        }

        public double obtenerDescuento(CategoriaCliente cat) {
            for (Descuento d : descuentos)
                if (d.getCategoria() == cat) return d.getPorcentaje();
            return 0.0;
        }

        public Asiento[] asientosDisponibles(int eventId) {
            return Arrays.stream(asientos)
                    .filter(a -> a.getEventId() == eventId && a.isDisponible())
                    .toArray(Asiento[]::new);
        }

        public Venta realizarVenta(int eventId, int clienteId, int cantidad, CategoriaCliente categoria, double precioBase) {
            Asiento[] disp = asientosDisponibles(eventId);
            if (disp.length < cantidad) throw new IllegalStateException("No hay suficientes asientos disponibles");

            int[] ids = new int[cantidad];
            for (int i = 0; i < cantidad; i++) {
                disp[i].setDisponible(false);
                ids[i] = disp[i].getId();
            }

            double desc = obtenerDescuento(categoria);
            double total = cantidad * precioBase * (1 - desc);
            Venta v = new Venta(seqVenta++, eventId, clienteId, ids, cantidad, total, LocalDate.now().toString(), categoria);
            ventas = append(ventas, v);
            for (Evento e : eventos) if (e.getId() == eventId) e.agregarVenta(v);
            return v;
        }

        public double ingresosEvento(int eventId) {
            return Arrays.stream(ventas).filter(v -> v.eventId == eventId).mapToDouble(v -> v.total).sum();
        }

        public int entradasVendidas(int eventId) {
            return Arrays.stream(ventas).filter(v -> v.eventId == eventId).mapToInt(v -> v.cantidad).sum();
        }

        public Cliente[] getClientes() { return clientes; }
        public List<Evento> getEventos() { return eventos; }
    }

    // === MAIN ===
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        SistemaTeatroMoro sistema = new SistemaTeatroMoro();

        int opcion;
        do {
            System.out.println("\n=== SISTEMA TEATRO MORO ===");
            System.out.println("1. Registrar cliente");
            System.out.println("2. Registrar evento");
            System.out.println("3. Agregar asientos");
            System.out.println("4. Realizar venta");
            System.out.println("5. Ver ingresos por evento");
            System.out.println("6. Salir");
            System.out.print("Seleccione una opción: ");
            opcion = sc.nextInt();
            sc.nextLine();

            try {
                switch (opcion) {
                    case 1 -> {
                        System.out.print("ID del cliente: ");
                        int id = sc.nextInt(); sc.nextLine();
                        System.out.print("Nombre del cliente: ");
                        String nombre = sc.nextLine();
                        sistema.agregarCliente(new Cliente(id, nombre));
                        System.out.println("Cliente registrado correctamente.");
                    }
                    case 2 -> {
                        System.out.print("ID del evento: ");
                        int id = sc.nextInt(); sc.nextLine();
                        System.out.print("Nombre del evento: ");
                        String nombre = sc.nextLine();
                        sistema.agregarEvento(id, nombre);
                        System.out.println("Evento agregado correctamente.");
                    }
                    case 3 -> {
                        System.out.print("ID del evento: ");
                        int eventId = sc.nextInt(); sc.nextLine();
                        System.out.print("Cantidad de asientos a crear: ");
                        int cant = sc.nextInt(); sc.nextLine();
                        for (int i = 1; i <= cant; i++) {
                            sistema.agregarAsiento(eventId, "Asiento Nº " + i);
                        }
                        System.out.println("Asientos agregados correctamente.");
                    }
                    case 4 -> {
                        System.out.print("ID del evento: ");
                        int eventId = sc.nextInt();
                        System.out.print("ID del cliente: ");
                        int clienteId = sc.nextInt();
                        System.out.print("Cantidad de entradas: ");
                        int cantidad = sc.nextInt();
                        System.out.print("Precio base de la entrada: ");
                        double precio = sc.nextDouble();
                        System.out.println("Seleccione categoría del cliente: ");
                        System.out.println("1. General  2. Estudiante  3. Tercera edad");
                        int cat = sc.nextInt();

                        CategoriaCliente categoria = switch (cat) {
                            case 2 -> CategoriaCliente.ESTUDIANTE;
                            case 3 -> CategoriaCliente.TERCERA_EDAD;
                            default -> CategoriaCliente.GENERAL;
                        };

                        Venta v = sistema.realizarVenta(eventId, clienteId, cantidad, categoria, precio);
                        System.out.println("Venta realizada: " + v);
                    }
                    case 5 -> {
                        System.out.print("Ingrese ID del evento: ");
                        int eventId = sc.nextInt();
                        System.out.println("Entradas vendidas: " + sistema.entradasVendidas(eventId));
                        System.out.println("Ingresos totales: $" + sistema.ingresosEvento(eventId));
                    }
                    case 6 -> System.out.println("Saliendo del sistema...");
                    default -> System.out.println("Opción no válida.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }

        } while (opcion != 6);
    }
}
