package edt.model.planning;


import edt.model.time.Heure;

import java.util.ArrayList;
import java.util.List;

//<T extends Seance> sert a dire quon utilise
//que des enfants qui herites de Seance 
//pas que la classe herite de 
//la classe 
public class Creneau <T extends Seance>{
	private Heure debut;
	private Integer duree;
	private List<T> seances;
	
	
	public Creneau(Heure debut,Integer duree) {
		this.debut = debut;
		this.duree = duree;
		this.seances = new ArrayList<>();
	}


	public Heure getDebut() {
		return debut;
	}


	public void setDebut(Heure debut) {
		this.debut = debut;
	}


	public Integer getDuree() {
		return duree;
	}


	public void setDuree(Integer duree) {
		this.duree = duree;
	}


	public List<T> getSeances() {
		return seances;
	}


	public void setSeances(List<T> seances) {
		this.seances = seances;
	}
	
	
	

}
