package modelo;

public class EnvioInternacional extends Envio {

    public EnvioInternacional(int codigo, Paquete[] paquetes) {
        super(codigo, paquetes);
    }

    protected void calcularCosto() {
        double total = 0;
        for (Paquete paquete : paquetes) {
            if (paquete != null) {
                total = total + paquete.getPeso() * 50;
            }
        }
        this.costo = total * 1.35;
    }
}
