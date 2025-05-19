package edt.test.participants;


import edt.model.participants.Groupe;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class GroupeTest {

    private Groupe groupe;

    @BeforeEach
    public void setUp() {
        groupe = new Groupe("02");
    }

    @Test
    public void testConstructor() {
        assertEquals("02", groupe.getNom());
    }

    @Test
    public void testGetNom() {
        assertEquals("02", groupe.getNom());
    }

    @Test
    public void testSetNom() {
        groupe.setNom("Cuttoli");
        groupe.setNom("03");
        assertEquals("03", groupe.getNom());
    }

}



