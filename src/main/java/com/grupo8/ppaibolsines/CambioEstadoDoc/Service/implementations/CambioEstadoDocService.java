package com.grupo8.ppaibolsines.CambioEstadoDoc.Service.implementations;

import com.grupo8.ppaibolsines.CambioEstadoDoc.Data.Model.CambioEstadoDoc;
import com.grupo8.ppaibolsines.CambioEstadoDoc.Repository.ICambioEstadoDocRepository;
import com.grupo8.ppaibolsines.CambioEstadoDoc.Service.interfaces.ICambioEstadoDocService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CambioEstadoDocService implements ICambioEstadoDocService {

    private final ICambioEstadoDocRepository cambioEstadoDocRepository;

    @Autowired
    public CambioEstadoDocService(ICambioEstadoDocRepository cambioEstadoDocRepository) {
        this.cambioEstadoDocRepository = cambioEstadoDocRepository;
    }

    @Override
    public CambioEstadoDoc guardar(CambioEstadoDoc cambioEstadoDoc) {
        return cambioEstadoDocRepository.save(cambioEstadoDoc);
    }
}
