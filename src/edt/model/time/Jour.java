package edt.model.time;


import edt.model.planning.*;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;
import java.util.regex.Pattern;

public class Jour {
	private JourSemaines joursSemaine;
	private List<Creneau<TD>> creneauxTD;
	private List<Creneau<CM>> creneauxCM;
	
	public Jour(JourSemaines joursSemaine) {
		this.joursSemaine = joursSemaine;
		this.creneauxTD = new ArrayList<>();
		this.creneauxCM = new ArrayList<>();
	}

	public List<Creneau<TD>> getCreneauxTD() {
		return creneauxTD;
	}

	public void setCreneauxTD(List<Creneau<TD>> creneauxTD) {
		this.creneauxTD = creneauxTD;
	}

	public List<Creneau<CM>> getCreneauxCM() {
		return creneauxCM;
	}

	public void setCreneauxCM(List<Creneau<CM>> creneauxCM) {
		this.creneauxCM = creneauxCM;
	}

	public JourSemaines getJoursSemaine() {
		return joursSemaine;
	}

	public void setJoursSemaine(JourSemaines joursSemaine) {
		this.joursSemaine = joursSemaine;
	}

	//sans methode test
	public void ajouterCreneauTD(Creneau<TD> creneau) {
		this.creneauxTD.add(creneau);
	}
	//sans methode test
	public void ajouterCreneauCM(Creneau<CM> creneau) {
		this.creneauxCM.add(creneau);
	}

	/*
	private <T extends Seance> List<List<Creneau<T>>> importerHoraires() throws FileNotFoundException {
		List<Creneau<CM>> creaneauListCm = new ArrayList<>();
		List<Creneau<TD>> creaneauListTd = new ArrayList<>();
		File file =new File("doc/exemples-fichiers/config/horaires.txt");
		Scanner sc = new Scanner(file);
		int duree = 0;
		Integer heure;
		Integer minute;
		Pattern del = null;
		while (sc.hasNext()) {
			if (Objects.equals(sc.next(), "[CM]")) {
				sc.nextLine();
				if (Objects.equals(sc.next(), "durée:")) {
					duree = sc.nextInt();
				} else {
					System.out.println("Impossible de lire la durée, format correct :\ndurée:");
				}
				if (Objects.equals(sc.next(), "horaires:")) {
					del=sc.delimiter();
					sc.useDelimiter("\\s+|:|, |\\n");
					while (!sc.hasNext("\\[TD]")) {

						heure = Integer.valueOf(sc.next());
						minute = Integer.valueOf(sc.next());
						Heure h = new Heure(heure, minute);
						creaneauListCm.add(new Creneau<CM>(h, duree));
						System.out.println(h.toString());

					}

				} else {
					System.out.println("pas trouve horaire");
				}


			}

			sc.useDelimiter(del);
			if (sc.hasNext("\\[TD]")) {

				//Objects.equals(sc.next(), "[TD]")
				sc.next();
				//System.out.println(sc.next());
				if (Objects.equals(sc.next(), "durée:")) {
					duree = sc.nextInt();
					System.out.println(duree);
				} else {
					System.out.println("Impossible de lire la durée, format correct :\ndurée:");
				}
				if (Objects.equals(sc.next(), "horaires:")) {
					sc.useDelimiter("\\s+|:|, |\\n");


					while (sc.hasNext()) {
						heure = Integer.valueOf(sc.next());
						minute = Integer.valueOf(sc.next());
						Heure h = new Heure(heure, minute);
						creaneauListTd.add(new Creneau<>(h, duree));
						System.out.println(h.toString());
					}

				} else {
					System.out.println("pas trouve horaire");
				}


			}


		}
		List<List<Creneau<T>>> retours = new ArrayList<>();
		retours.add((List<Creneau<T>>) (List<?>) creaneauListCm);
		retours.add((List<Creneau<T>>) (List<?>) creaneauListTd);

		return retours;

	}

	 */
	
	

}
