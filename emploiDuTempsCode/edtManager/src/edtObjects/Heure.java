package edtObjects;

public class Heure {
	private Integer heure;
	private Integer minutes;
	
	public Heure(Integer heure,int minutes) {
		this.heure = heure;
		this.minutes = minutes;
	}

	public Integer getHeure() {
		return heure;
	}

	public void setHeure(Integer heure) throws IllegalArgumentException {
		if(heure >= 8 & heure <= 18)
		this.heure = heure;
		
		throw new IllegalArgumentException("L'heure doit être comprise entre 8 et 18.");
	}

	public Integer getMinutes() {
		return minutes;
	}

	public void setMinutes(Integer minutes) {
		if(minutes >= 0 & minutes <= 60)
		this.minutes = minutes;
	}
	
	
	
	

}
