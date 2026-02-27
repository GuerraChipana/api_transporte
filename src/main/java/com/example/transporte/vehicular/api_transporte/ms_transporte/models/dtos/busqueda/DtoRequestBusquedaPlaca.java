package com.example.transporte.vehicular.api_transporte.ms_transporte.models.dtos.busqueda;

import lombok.Data;

@Data
public class DtoRequestBusquedaPlaca {
    private String placa;

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    
}
