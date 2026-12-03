
package ma.fpl.etudiantservice.service;

import ma.fpl.etudiantservice.clients.FiliereClient;
import ma.fpl.etudiantservice.dto.FiliereDto;
import ma.fpl.etudiantservice.dto.RequestEtudiantDto;
import ma.fpl.etudiantservice.dto.ResponseEtudiantDto;
import ma.fpl.etudiantservice.entities.Etudiant;
import ma.fpl.etudiantservice.mapper.EtudiantMapper;
import ma.fpl.etudiantservice.repository.EtudiantRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EtudiantService {

    private final EtudiantRepository etudiantRepository;
    private final EtudiantMapper etudiantMapper;
    private final FiliereClient filiereClient;

    public EtudiantService(
            EtudiantRepository etudiantRepository,
            EtudiantMapper etudiantMapper,
            FiliereClient filiereClient) {

        this.etudiantRepository = etudiantRepository;
        this.etudiantMapper = etudiantMapper;
        this.filiereClient = filiereClient;
    }

    private Etudiant trouverEtudiant(Long id) {
        return etudiantRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Etudiant introuvable : " + id
                        )
                );
    }

    public ResponseEtudiantDto ajouter(RequestEtudiantDto dto) {

        if (etudiantRepository.existsByCne(dto.cne())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Un étudiant avec ce CNE existe déjà"
            );
        }

        FiliereDto filiereDto = filiereClient.getFiliere(dto.filiereId());

        Etudiant etudiant = etudiantMapper.toEntity(dto);
        Etudiant etudiantEnregistree = etudiantRepository.save(etudiant);

        return etudiantMapper.toDto(etudiantEnregistree, filiereDto);
    }

    public ResponseEtudiantDto modifier(Long id, RequestEtudiantDto dto) {

        Etudiant etudiant = trouverEtudiant(id);

        if (etudiantRepository.existsByCneAndIdNot(dto.cne(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Un autre étudiant utilise déjà ce CNE"
            );
        }

        FiliereDto filiereDto = filiereClient.getFiliere(dto.filiereId());

        etudiantMapper.updateEntity(etudiant, dto);

        Etudiant etudiantModifiee = etudiantRepository.save(etudiant);

        return etudiantMapper.toDto(etudiantModifiee, filiereDto);
    }

    public void supprimer(Long id) {
        Etudiant etudiant = trouverEtudiant(id);
        etudiantRepository.delete(etudiant);
    }

    public ResponseEtudiantDto afficherParId(Long id) {

        Etudiant etudiant = trouverEtudiant(id);

        FiliereDto filiereDto =
                filiereClient.getFiliere(etudiant.getFiliereId());

        return etudiantMapper.toDto(etudiant, filiereDto);
    }

    public List<ResponseEtudiantDto> afficherTous() {

        return etudiantRepository.findAll()
                .stream()
                .map(etudiant -> {

                    FiliereDto filiereDto =
                            filiereClient.getFiliere(etudiant.getFiliereId());

                    return etudiantMapper.toDto(etudiant, filiereDto);
                })
                .toList();
    }
}
