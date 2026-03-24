package bouda.med.company.dao;

import bouda.med.company.models.Projet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface ProjetDao extends JpaRepository<Projet, String> {
    List<Projet> findByChefId(String userId);
    List<Projet> findByIsActive(boolean isActive);


    @Query("SELECT p FROM Projet p WHERE p.start_date <= :currentDate AND p.end_date >= :currentDate")
    List<Projet> findActiveProjects(Date currentDate);



    //List<Projet> findByStartDateBeforeAndEndDateAfter(Date startDateBefore, Date endDateAfter);
}
