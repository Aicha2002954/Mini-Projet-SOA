
package ma.fpl.etudiantservice.clients;

import ma.fpl.etudiantservice.dto.FiliereDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class FiliereClient {

    private final RestClient restClient;

    public FiliereClient(
            RestClient.Builder restClientBuilder,
            @Value("${services.filiere.url}") String filiereUrl
    ) {
        this.restClient = restClientBuilder
                .baseUrl(filiereUrl)
                .build();
    }

    public FiliereDto getFiliere(Long id) {

        try {
            FiliereDto filiereDto = restClient
                    .get()
                    .uri("/api/filieres/{id}", id)
                    .retrieve()
                    .body(FiliereDto.class);

            if (filiereDto == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Filiere response is empty"
                );
            }

            return filiereDto;

        } catch (org.springframework.web.client.HttpClientErrorException e) {

            throw new ResponseStatusException(
                    e.getStatusCode(),
                    "Erreur Filière : " + e.getStatusText()
            );

        } catch (RestClientException e) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Impossible de contacter Filiere Service"
            );
        }
    }
}
