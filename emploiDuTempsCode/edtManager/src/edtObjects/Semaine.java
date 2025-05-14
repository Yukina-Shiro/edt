package edtObjects;

import java.util.*;

public class Semaine {
	private List<Jour> jours;
	private Integer numero;
	
	public Semaine(Integer numero) {
		this.numero = numero;
	}

	public Integer getNumero() {
		return numero;
	}

	public List<Jour> getJours() {
		return jours;
	}

	public void setJours(List<Jour> jours) {
		this.jours = jours;
	}

	public void setNumero(Integer numero) {
		this.numero = numero;
	}
	
	
}
