package modelo;

import java.util.ArrayList;

public class Cliente {

    private int dni;
    private String nombre;
    private String apellido;
    private String email;
    private ArrayList<Envio> historialDeEnvios;

    public Cliente(int dni, String nombre, String apellido, String email) {
        this.dni = dni;
        this.nombre = nombre;
        this.apellido = apellido;
        this.email = email;
        this.historialDeEnvios = new ArrayList<>();
    }

    public void registrarEnvio(Envio envio) {
        this.historialDeEnvios.add(envio);
    }

    // Informativo: lo usa RegistroCentral para buscar sin pedirle el DNI con un getter.
    public boolean tieneDni(int dni) {
        return this.dni == dni;
    }

    // Informativo: lo usa RegistroCentral para no registrar dos veces el mismo DNI.
    public boolean tieneMismoDniQue(Cliente otro) {
        return otro.tieneDni(this.dni);
    }

    public String toString() {
        return "Cliente " + this.nombre + " " + this.apellido + " (DNI " + this.dni + ")";
    }
}
