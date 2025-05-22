package edt.model.time;

public class Heure {
    private Integer heure;
    private Integer minutes;

    public Heure(Integer heure, Integer minutes) {
        if (heure < 8 || (heure == 17 && minutes > 45) || heure > 17 || minutes < 0 || minutes >= 60) {
            throw new IllegalArgumentException("L'heure doit être comprise entre 8h00 et 17h45.");
        }

        this.heure = heure;
        this.minutes = minutes;
    }

    public Integer getHeure() {
        return heure;
    }

    public void setHeure(Integer heure) {
        if (heure < 8 || heure > 17 || (heure == 17 && this.minutes != null && this.minutes > 45)) {
            throw new IllegalArgumentException("L'heure doit être comprise entre 8h00 et 17h45.");
        }
        this.heure = heure;
    }

    public Integer getMinute() {
        return minutes;
    }

    public void setMinutes(Integer minutes) {
        if (minutes < 0 || minutes >= 60 || (this.heure != null && this.heure == 17 && minutes > 45)) {
            throw new IllegalArgumentException("Les minutes doivent être entre 0 et 59, et au max 45 si l'heure est 17h45.");
        }
        this.minutes = minutes;
    }

    @Override
    public String toString() {
        String h = "";
        String m = "";
        if(this.heure <= 9){
            h += "0";
            h += this.heure;
        }else{
            h += this.heure;
        }
        if(this.minutes <= 9){
            m += "0";
            m += this.minutes;
        }else{
            m += this.minutes;
        }
        return (h+":"+m);
    }
}
