package edtObjects;

import java.util.*;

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
	
	
	

}
