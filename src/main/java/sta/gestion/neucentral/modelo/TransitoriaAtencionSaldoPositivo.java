package sta.gestion.neucentral.modelo;

import java.math.*;

import org.openxava.annotations.*;

public class TransitoriaAtencionSaldoPositivo {
	
	@Label
    private BigDecimal vuelto;
 
    public BigDecimal getVuelto() {
        return vuelto;
    }
 
    public void setVuelto(BigDecimal saldo) {
        this.vuelto = saldo;
    }
 
}