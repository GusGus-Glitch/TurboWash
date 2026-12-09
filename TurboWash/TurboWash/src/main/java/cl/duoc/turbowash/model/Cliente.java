package cl.duoc.turbowash.model;

public class Cliente {

    private String rut;
    private String nombre;
    private String telefono;

    public Cliente(String rut, String nombre, String telefono) {
        setRut(rut);
        setNombre(nombre);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        // 9 o 10 caracteres con guion: 7 u 8 dígitos, guion y dígito verificador
        if (rut == null || !rut.trim().matches("\\d{7,8}-[0-9Kk]")) {
            throw new IllegalArgumentException("RUT: debe tener entre 9 y 10 caracteres con guion (por ejemplo 12345678-9).");
        }
        this.rut = rut.trim().toUpperCase();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().length() < 3 || nombre.trim().length() > 40) {
            throw new IllegalArgumentException("Nombre: debe tener entre 3 y 40 caracteres.");
        }
        this.nombre = nombre.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("\\d{9}")) {
            throw new IllegalArgumentException("Teléfono: debe tener exactamente 9 dígitos.");
        }
        this.telefono = telefono.trim();
    }
}
