package br.com.appfitness.dominio.dieta;

import br.com.appfitness.dominio.perfil.Alergeno;
import br.com.appfitness.dominio.perfil.Objetivo;
import br.com.appfitness.dominio.perfil.Perfil;
import br.com.appfitness.dominio.perfil.PreferenciaAlimentar;

import java.util.ArrayList;
import java.util.List;

/** Informações gerais sobre suplementos. Nunca dose individual: isso é com o profissional. */
public class SugestaoSuplementos {

    public List<String> sugerir(Perfil perfil, int faltaProteinaG) {
        List<String> itens = new ArrayList<>();

        if (faltaProteinaG >= 15) {
            String tipo;
            if (perfil.preferencia() == PreferenciaAlimentar.VEGANO) {
                tipo = perfil.alergias().contains(Alergeno.SOJA)
                        ? "proteína vegetal de ervilha ou arroz"
                        : "proteína vegetal (ervilha, arroz ou soja)";
            } else if (perfil.alergias().contains(Alergeno.LACTOSE)) {
                tipo = "whey isolado (tem pouca lactose) ou proteína vegetal";
            } else {
                tipo = "whey protein";
            }
            itens.add("Proteína em pó: faltam cerca de %d g de proteína por dia na sugestão. Uma dose de %s pode ajudar a completar."
                    .formatted(faltaProteinaG, tipo));
        }
        if (perfil.objetivo() != Objetivo.MANTER) {
            itens.add("Creatina monoidratada: um dos suplementos mais estudados para força e massa muscular. "
                    + "Peça ao profissional a dose adequada, principalmente se tiver problema nos rins.");
        }
        if (perfil.preferencia() == PreferenciaAlimentar.VEGANO) {
            itens.add("Vitamina B12: quem não consome alimentos de origem animal costuma precisar suplementar. Converse com um profissional.");
        }
        itens.add("Vitamina D, ferro e outros: só com exame de sangue e orientação profissional.");
        return itens;
    }
}
