package bouda.med.company.services.habiit_tracker.categorieservice;

import bouda.med.company.dto.habiit_tracker.categorie.CategorieRequestDto;
import bouda.med.company.dto.habiit_tracker.categorie.CategorieResponseDto;

import java.util.List;

public interface CategorieService {
    CategorieResponseDto createCategorie(CategorieRequestDto request);

    CategorieResponseDto updateCategorie(Long id, CategorieRequestDto request);

    void deleteCategorie(Long id);

    CategorieResponseDto getCategorieById(Long id);

    List<CategorieResponseDto> getAllCategories();
}
