package pharmacie.service;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import pharmacie.dao.MedicamentRepository;
import pharmacie.entity.Commande;
import pharmacie.entity.Medicament;

@SpringBootTest
@Transactional
class GestionStockServiceTest {

    @Autowired private CommandeService service;
    @Autowired private MedicamentRepository medicamentDao;

    @Test
    void testCycleDeVieCommandeEtStock() {
        // 1. Préparation d'un médicament test
        int refMed = 1; // Assurez-vous que l'ID 1 existe dans data.sql
        Medicament med = medicamentDao.findById(refMed).orElseThrow();
        med.setUnitesEnStock(50);
        med.setUnitesCommandees(0);
        medicamentDao.saveAndFlush(med);

        // 2. Création de commande et ajout de ligne (Réservation)
        Commande cmd = service.creerCommande("0COM");
        service.ajouterLigne(cmd.getNumero(), refMed, 10);
        
        Medicament medApresAjout = medicamentDao.findById(refMed).get();
        assertEquals(10, medApresAjout.getUnitesCommandees(), "Le stock commandé doit augmenter de 10");
        assertEquals(50, medApresAjout.getUnitesEnStock(), "Le stock physique ne doit pas encore changer");

        // 3. Expédition (Mise à jour réelle du stock)
        service.enregistreExpedition(cmd.getNumero());
        
        Medicament medFinal = medicamentDao.findById(refMed).get();
        assertEquals(40, medFinal.getUnitesEnStock(), "Le stock physique doit être de 40 après envoi");
        assertEquals(0, medFinal.getUnitesCommandees(), "La réservation doit être remise à zéro");
    }
}