package model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ModelosTest {

    @Test
    void testUsuarioConstructoresYGettersSetters() {
        Usuario vacio = new Usuario();
        vacio.setId(10);
        vacio.setUsername("operador");
        vacio.setRol("USER");

        assertEquals(10, vacio.getId());
        assertEquals("operador", vacio.getUsername());
        assertEquals("USER", vacio.getRol());

        Usuario completo = new Usuario(1, "admin", "ADMIN");
        assertEquals(1, completo.getId());
        assertEquals("admin", completo.getUsername());
        assertEquals("ADMIN", completo.getRol());
    }

    @Test
    void testPropietarioConstructoresGettersSettersYToString() {
        Propietario vacio = new Propietario();
        vacio.setId(5);
        vacio.setNombre("Ana");
        vacio.setApellido("Gomez");
        vacio.setDni("30111222");
        vacio.setTelefono("2657-111111");
        vacio.setEmail("ana@correo.com");

        assertEquals(5, vacio.getId());
        assertEquals("Ana", vacio.getNombre());
        assertEquals("Gomez", vacio.getApellido());
        assertEquals("30111222", vacio.getDni());
        assertEquals("2657-111111", vacio.getTelefono());
        assertEquals("ana@correo.com", vacio.getEmail());
        assertEquals("Ana Gomez", vacio.toString());

        Propietario sinId = new Propietario("Juan", "Perez", "25000111", "2657-222222", "juan@correo.com");
        assertEquals(0, sinId.getId());
        assertEquals("Juan Perez", sinId.toString());

        Propietario conId = new Propietario(7, "Carlos", "Mendez", "20123456", "2657-401234", "carlos@gmail.com");
        assertEquals(7, conId.getId());
        assertEquals("Carlos Mendez", conId.toString());
    }

    @Test
    void testInquilinoConstructoresYGettersSetters() {
        Inquilino vacio = new Inquilino();
        vacio.setId(3);
        vacio.setNombre("Lucia");
        vacio.setApellido("Diaz");
        vacio.setDni("41222333");
        vacio.setTelefono("2657-333333");

        assertEquals(3, vacio.getId());
        assertEquals("Lucia", vacio.getNombre());
        assertEquals("Diaz", vacio.getApellido());
        assertEquals("41222333", vacio.getDni());
        assertEquals("2657-333333", vacio.getTelefono());

        Inquilino sinId = new Inquilino("Marcos", "Rodriguez", "38111222", "2657-405678");
        assertEquals(0, sinId.getId());
        assertEquals("Marcos", sinId.getNombre());

        Inquilino conId = new Inquilino(9, "Sofia", "Lopez", "40222333", "2657-406789");
        assertEquals(9, conId.getId());
        assertEquals("Lopez", conId.getApellido());
    }

    @Test
    void testPropiedadConstructoresGettersSettersYToString() {
        Propiedad vacia = new Propiedad();
        vacia.setId(4);
        vacia.setDireccion("Belgrano 430");
        vacia.setTipo("Casa");
        vacia.setPrecioMensual(200000.0);
        vacia.setDisponible(false);
        vacia.setIdPropietario(1);

        assertEquals(4, vacia.getId());
        assertEquals("Belgrano 430", vacia.getDireccion());
        assertEquals("Casa", vacia.getTipo());
        assertEquals(200000.0, vacia.getPrecioMensual());
        assertFalse(vacia.isDisponible());
        assertEquals(1, vacia.getIdPropietario());
        assertEquals("Belgrano 430 (Casa)", vacia.toString());

        Propiedad completa = new Propiedad(1, "Av. San Martin 1250", "Departamento", 120000.0, true, 2);
        assertTrue(completa.isDisponible());
        assertEquals("Av. San Martin 1250 (Departamento)", completa.toString());
    }

    @Test
    void testContratoConstructoresGettersSettersYToString() {
        LocalDate inicio = LocalDate.of(2025, 1, 1);
        LocalDate fin = LocalDate.of(2026, 1, 1);

        Contrato vacio = new Contrato();
        vacio.setId(2);
        vacio.setIdPropiedad(5);
        vacio.setIdInquilino(3);
        vacio.setFechaInicio(inicio);
        vacio.setFechaFin(fin);
        vacio.setMonto(180000.0);

        assertEquals(2, vacio.getId());
        assertEquals(5, vacio.getIdPropiedad());
        assertEquals(3, vacio.getIdInquilino());
        assertEquals(inicio, vacio.getFechaInicio());
        assertEquals(fin, vacio.getFechaFin());
        assertEquals(180000.0, vacio.getMonto());
        assertEquals("Contrato #2 - Propiedad 5 / Inquilino 3", vacio.toString());

        Contrato completo = new Contrato(1, 2, 1, inicio, fin, 200000.0);
        assertEquals("Contrato #1 - Propiedad 2 / Inquilino 1", completo.toString());
    }

    @Test
    void testPagoConstructoresGettersSettersYFormatoMoneda() {
        LocalDate fecha = LocalDate.of(2025, 3, 10);

        Pago vacio = new Pago();
        vacio.setId(8);
        vacio.setMes("Marzo 2025");
        vacio.setMonto(200000.5);
        vacio.setEstado("Pagado");
        vacio.setFechaPago(fecha);
        vacio.setIdContrato(1);

        assertEquals(8, vacio.getId());
        assertEquals("Marzo 2025", vacio.getMes());
        assertEquals(200000.5, vacio.getMonto());
        assertEquals("Pagado", vacio.getEstado());
        assertEquals(fecha, vacio.getFechaPago());
        assertEquals(1, vacio.getIdContrato());
        assertEquals("Pago #8 - Marzo 2025 ($ 200.000,50)", vacio.toString());

        Pago completo = new Pago(1, "Enero 2025", 150000.0, "Pendiente", fecha, 2);
        assertEquals("Pago #1 - Enero 2025 ($ 150.000,00)", completo.toString());
    }
}
