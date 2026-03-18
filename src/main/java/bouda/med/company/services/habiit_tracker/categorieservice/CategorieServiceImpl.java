package bouda.med.company.services.habiit_tracker.categorieservice;

import bouda.med.company.dao.habiit_tracker.CategorieRepository;
import bouda.med.company.dto.habiit_tracker.categorie.CategorieRequestDto;
import bouda.med.company.dto.habiit_tracker.categorie.CategorieResponseDto;
import bouda.med.company.models.habiit_tracker.Categorie;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategorieServiceImpl implements CategorieService {

    private final CategorieRepository categorieRepository;

    @Override
    @Transactional
    public CategorieResponseDto createCategorie(CategorieRequestDto request) {
        log.info("Creating new category: {}", request.getNom());

        if (categorieRepository.existsByNom(request.getNom())) {
            throw new IllegalArgumentException("Category with name " + request.getNom() + " already exists");
        }

        Categorie categorie = Categorie.builder()
                .nom(request.getNom())
                .couleurHex(request.getCouleurHex())
                .icone(request.getIcone())
                .build();

        Categorie savedCategorie = categorieRepository.save(categorie);
        return mapToDto(savedCategorie);
    }

    @Override
    @Transactional
    public CategorieResponseDto updateCategorie(Long id, CategorieRequestDto request) {
        log.info("Updating category with id: {}", id);

        Categorie categorie = categorieRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found with id: " + id));

        // Check if name is being changed and if new name already exists
        if (!categorie.getNom().equals(request.getNom()) && categorieRepository.existsByNom(request.getNom())) {
            throw new IllegalArgumentException("Category with name " + request.getNom() + " already exists");
        }

        categorie.setNom(request.getNom());
        categorie.setCouleurHex(request.getCouleurHex());
        categorie.setIcone(request.getIcone());

        Categorie updatedCategorie = categorieRepository.save(categorie);
        return mapToDto(updatedCategorie);
    }

    @Override
    @Transactional
    public void deleteCategorie(Long id) {
        log.info("Deleting category with id: {}", id);
        if (!categorieRepository.existsById(id)) {
            throw new IllegalArgumentException("Category not found with id: " + id);
        }
        categorieRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public CategorieResponseDto getCategorieById(Long id) {
        log.info("Fetching category with id: {}", id);
        Categorie categorie = categorieRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found with id: " + id));
        return mapToDto(categorie);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategorieResponseDto> getAllCategories() {
        log.info("Fetching all categories");
        return categorieRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private CategorieResponseDto mapToDto(Categorie categorie) {
        return CategorieResponseDto.builder()
                .id(categorie.getId())
                .nom(categorie.getNom())
                .couleurHex(categorie.getCouleurHex())
                .icone(categorie.getIcone())
                .build();
    }
}
