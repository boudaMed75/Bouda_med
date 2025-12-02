package bouda.med.company.dao;

import bouda.med.company.models.Chapitre;
import bouda.med.company.models.Modules;
import bouda.med.company.models.SousModules;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ChapitreDaoTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ChapitreDao chapitreDao;

    private SousModules testSousModule;
    private Chapitre testChapitre1;
    private Chapitre testChapitre2;

    @BeforeEach
    void setUp() {
        // Create a module first
        Modules module = new Modules();
        module.setId(UUID.randomUUID().toString());
        module.setName("Test Module");
        module.setDescription("Test Module Description");
        module.setStart_date(new Date());
        module.setEnd_date(new Date(System.currentTimeMillis() + 86400000)); // +1 day
        entityManager.persistAndFlush(module);

        // Create a sous-module
        testSousModule = new SousModules();
        testSousModule.setId(UUID.randomUUID().toString());
        testSousModule.setName("Test Sous Module");
        testSousModule.setDescription("Test Sous Module Description");
        testSousModule.setStart_date(new Date());
        testSousModule.setEnd_date(new Date(System.currentTimeMillis() + 86400000)); // +1 day
        testSousModule.setModule(module);
        entityManager.persistAndFlush(testSousModule);

        // Create test chapters
        testChapitre1 = new Chapitre();
        testChapitre1.setName("Chapter 1");
        testChapitre1.setDescription("First chapter");
        testChapitre1.setSousModules(testSousModule);
        testChapitre1.generateId(); // Generate ID using the @PrePersist method

        testChapitre2 = new Chapitre();
        testChapitre2.setName("Chapter 2");
        testChapitre2.setDescription("Second chapter");
        testChapitre2.setSousModules(testSousModule);
        testChapitre2.generateId(); // Generate ID using the @PrePersist method

        entityManager.persistAndFlush(testChapitre1);
        entityManager.persistAndFlush(testChapitre2);
    }

    @AfterEach
    void tearDown() {
        chapitreDao.deleteAll();
        entityManager.flush();
    }

    @Test
    void findTopByOrderByIdDesc_ShouldReturnLatestChapter() {
        // Create another chapter to be the latest
        Chapitre latestChapitre = new Chapitre();
        latestChapitre.setName("Latest Chapter");
        latestChapitre.setDescription("Latest chapter description");
        latestChapitre.setSousModules(testSousModule);
        latestChapitre.generateId(); // Generate ID using the @PrePersist method
        entityManager.persistAndFlush(latestChapitre);

        Optional<Chapitre> result = chapitreDao.findTopByOrderByIdDesc();

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("Latest Chapter");
    }

    @Test
    void findBySousModules_ShouldReturnAllChaptersForGivenSousModule() {
        List<Chapitre> result = chapitreDao.findBySousModules(testSousModule);

        assertThat(result).hasSize(2);
        assertThat(result).extracting(Chapitre::getName)
                .containsExactlyInAnyOrder("Chapter 1", "Chapter 2");
    }

    @Test
    void findBySousModulesId_ShouldReturnAllChaptersForGivenSousModuleId() {
        List<Chapitre> result = chapitreDao.findBySousModulesId(testSousModule.getId());

        assertThat(result).hasSize(2);
        assertThat(result).extracting(Chapitre::getName)
                .containsExactlyInAnyOrder("Chapter 1", "Chapter 2");
    }

    @Test
    void deleteBySousModuleId_ShouldDeleteAllChaptersForGivenSousModuleId() {
        // Verify chapters exist before deletion
        List<Chapitre> chaptersBefore = chapitreDao.findBySousModulesId(testSousModule.getId());
        assertThat(chaptersBefore).hasSize(2);

        // Delete chapters
        chapitreDao.deleteBySousModuleId(testSousModule.getId());

        // Verify chapters are deleted
        List<Chapitre> chaptersAfter = chapitreDao.findBySousModulesId(testSousModule.getId());
        assertThat(chaptersAfter).isEmpty();
    }

    @Test
    void saveAndFindById_ShouldSaveAndRetrieveChapter() {
        // This test verifies the basic JPA functionality inherited from JpaRepository
        Chapitre newChapitre = new Chapitre();
        newChapitre.setName("New Chapter");
        newChapitre.setDescription("New chapter description");
        newChapitre.setSousModules(testSousModule);
        newChapitre.generateId(); // Generate ID using the @PrePersist method

        // Save the chapter
        Chapitre savedChapitre = chapitreDao.save(newChapitre);

        // Verify it was saved
        assertThat(savedChapitre.getId()).isNotNull();

        // Retrieve by ID
        Optional<Chapitre> foundChapitre = chapitreDao.findById(savedChapitre.getId());

        assertThat(foundChapitre).isPresent();
        assertThat(foundChapitre.get().getName()).isEqualTo("New Chapter");
        assertThat(foundChapitre.get().getDescription()).isEqualTo("New chapter description");
    }
}