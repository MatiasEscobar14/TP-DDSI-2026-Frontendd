package ar.edu.utn.frba.ddsi.donatrack_frontend.services;

import ar.edu.utn.frba.ddsi.donatrack_frontend.clients.donaciones.PersonasApiClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class AdminDonantesService {

    private final PersonasApiClient personasApiClient;

    public void importarDonantesCsv(MultipartFile archivoCsv) {
        personasApiClient.importarDonantesCsv(archivoCsv);
    }
}
