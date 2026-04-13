package vallegrande.edu.pe.sistematransporte.controller;

import vallegrande.edu.pe.sistematransporte.model.Vehiculo;

import java.util.ArrayList;

public class VehiculoController {

    ArrayList<Vehiculo> lista = new ArrayList<>();

    public void agregar(Vehiculo v){
        lista.add(v);
    }
    public void eliminar(int i ){
        if (i >= 0)
            lista.remove(i);
    }
    public void editar(int i, String marca, String modelo){
        lista.get(i).setMarca(marca);
        lista.get(i).setModelo(modelo);
    }

    public ArrayList<Vehiculo> getLista() {
        return lista;
    }
}
