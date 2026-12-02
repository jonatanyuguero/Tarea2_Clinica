package com.clinica.dao;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.clinica.model.Alergia;

public class AlergiaDAO {

    private static final String CARPETA_ALERGIAS = "alergias";

    public AlergiaDAO() {
        File dir = new File(CARPETA_ALERGIAS);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public List<Alergia> listarTodas() throws IOException, ClassNotFoundException {
        List<Alergia> lista = new ArrayList<>();
        File dir = new File(CARPETA_ALERGIAS);
        File[] ficheros = dir.listFiles((d, name) -> name.endsWith(".dat"));

        if (ficheros != null) {
            for (File f : ficheros) {
                try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
                    Alergia alergia = (Alergia) ois.readObject();
                    lista.add(alergia);
                }
            }
        }

        lista.sort(Comparator.comparingInt(Alergia::getIdAlergia));
        return lista;
    }

    public Alergia buscarPorId(int idAlergia) throws IOException, ClassNotFoundException {
        File fichero = new File(CARPETA_ALERGIAS, "alergia_" + idAlergia + ".dat");
        if (!fichero.exists()) {
            return null;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fichero))) {
            return (Alergia) ois.readObject();
        }
    }

    public int obtenerSiguienteId() throws IOException, ClassNotFoundException {
        List<Alergia> existentes = listarTodas();
        int maxId = 0;
        for (Alergia a : existentes) {
            if (a.getIdAlergia() > maxId) {
                maxId = a.getIdAlergia();
            }
        }
        return maxId + 1;
    }

    public void guardar(Alergia alergia) throws IOException {
        File fichero = new File(CARPETA_ALERGIAS, "alergia_" + alergia.getIdAlergia() + ".dat");
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fichero))) {
            oos.writeObject(alergia);
        }
    }
}