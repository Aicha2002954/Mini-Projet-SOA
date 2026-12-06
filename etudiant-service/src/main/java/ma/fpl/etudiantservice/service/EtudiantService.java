
package ma.fpl.etudiantservice.service;

import ma.fpl.etudiantservice.dto.FiliereDto;
import ma.fpl.etudiantservice.dto.RequestEtudiantDto;
import ma.fpl.etudiantservice.dto.ResponseEtudiantDto;
import ma.fpl.etudiantservice.entities.Etudiant;
import ma.fpl.etudiantservice.entities.FiliereSnapshot;
import ma.fpl.etudiantservice.mapper.EtudiantMapper;
import ma.fpl.etudiantservice.repository.EtudiantRepository;
import ma.fpl.etudiantservice.repository.FiliereSnapshotRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EtudiantService {

    private final EtudiantRepository etudiantRepository;
    private final EtudiantMapper etudiantMapper;
    private final FiliereSnapshotRepository filiereSnapshotRepository;

    public EtudiantService(
            EtudiantRepository etudiantRepository,
            EtudiantMapper etudiantMapper,
            FiliereSnapshotRepository filiereSnapshotRepository) {

        this.etudiantRepository = etudiantRepository;
        this.etudiantMapper = etudiantMapper;
        this.filiereSnapshotRepository = filiereSnapshotRepository;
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

    private FiliereSnapshot trouverFiliereActive(Long id) {

        FiliereSnapshot filiere = filiereSnapshotRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Filiere introuvable : " + id
                        )
                );

        if (!filiere.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cette filiere est inactive"
            );
        }

        return filiere;
    }

    private FiliereDto toFiliereDto(FiliereSnapshot filiere) {
        return new FiliereDto(
                filiere.getId(),
                filiere.getCode(),
                filiere.getLibelle()
        );
    }

    public ResponseEtudiantDto ajouter(RequestEtudiantDto dto) {

        if (etudiantRepository.existsByCne(dto.cne())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Un étudiant avec ce CNE existe déjà"
            );
        }

        FiliereSnapshot filiere =
                trouverFiliereActive(dto.filiereId());

        Etudiant etudiant = etudiantMapper.toEntity(dto);

        Etudiant enregistre = etudiantRepository.save(etudiant);

        return etudiantMapper.toDto(
                enregistre,
                toFiliereDto(filiere)
        );
    }

    public ResponseEtudiantDto modifier(Long id, RequestEtudiantDto dto) {

        Etudiant etudiant = trouverEtudiant(id);

        if (etudiantRepository.existsByCneAndIdNot(dto.cne(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Un autre étudiant utilise déjà ce CNE"
            );
        }

        FiliereSnapshot filiere =
                trouverFiliereActive(dto.filiereId());

        etudiantMapper.updateEntity(etudiant, dto);

        Etudiant modifie = etudiantRepository.save(etudiant);

        return etudiantMapper.toDto(
                modifie,
                toFiliereDto(filiere)
        );
    }

    public void supprimer(Long id) {
        Etudiant etudiant = trouverEtudiant(id);
        etudiantRepository.delete(etudiant);
    }

    public ResponseEtudiantDto afficherParId(Long id) {

        Etudiant etudiant = trouverEtudiant(id);

        FiliereSnapshot filiere =
                filiereSnapshotRepository.findById(etudiant.getFiliereId())
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Filiere introuvable"
                                )
                        );

        return etudiantMapper.toDto(
                etudiant,
                toFiliereDto(filiere)
        );
    }

    public List<ResponseEtudiantDto> afficherTous() {

        return etudiantRepository.findAll()
                .stream()
                .map(etudiant -> {

                    FiliereSnapshot filiere =
                            filiereSnapshotRepository.findById(
                                    etudiant.getFiliereId()
                            ).orElseThrow(() ->
                                    new ResponseStatusException(
                                            HttpStatus.NOT_FOUND,
                                            "Filiere introuvable"
                                    )
                            );

                    return etudiantMapper.toDto(
                            etudiant,
                            toFiliereDto(filiere)
                    );
                })
                .toList();
    }
}
