package br.com.appfitness.dominio.dieta;

import br.com.appfitness.dominio.alimento.Alimento;
import br.com.appfitness.dominio.alimento.CategoriaAlimento;
import br.com.appfitness.dominio.alimento.TipoRefeicao;
import br.com.appfitness.dominio.calculo.MetaNutricional;
import br.com.appfitness.dominio.perfil.Perfil;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static br.com.appfitness.dominio.alimento.CategoriaAlimento.*;

/**
 * Monta um dia de refeições: cada refeição tem "vagas" por categoria. Primeiro entram as porções
 * fixas (verduras, fruta, feijão), depois a proteína é ajustada para a meta de proteína da refeição
 * e, por último, o carboidrato (ou gordura) completa as calorias.
 */
public class GeradorDieta {

    enum Papel { FIXO, AJUSTA_PROTEINA, AJUSTA_ENERGIA }

    /** Diferença aceita entre as calorias da refeição e a meta antes de complementar porções. */
    static final double MARGEM_CALORICA = 0.05;

    record Vaga(Set<CategoriaAlimento> categorias, Papel papel) {
        static Vaga de(Papel papel, CategoriaAlimento... categorias) {
            return new Vaga(EnumSet.of(categorias[0], categorias), papel);
        }
    }

    private static final List<Vaga> CAFE = List.of(
            Vaga.de(Papel.FIXO, FRUTA),
            Vaga.de(Papel.AJUSTA_PROTEINA, PROTEINA, LATICINIO),
            Vaga.de(Papel.AJUSTA_ENERGIA, CARBOIDRATO));

    private static final List<Vaga> PRINCIPAL = List.of(
            Vaga.de(Papel.FIXO, VEGETAL),
            Vaga.de(Papel.FIXO, VEGETAL),
            Vaga.de(Papel.FIXO, LEGUMINOSA),
            Vaga.de(Papel.FIXO, GORDURA),
            Vaga.de(Papel.AJUSTA_PROTEINA, PROTEINA),
            Vaga.de(Papel.AJUSTA_ENERGIA, CARBOIDRATO));

    private static final List<Vaga> LANCHE = List.of(
            Vaga.de(Papel.FIXO, FRUTA),
            Vaga.de(Papel.AJUSTA_PROTEINA, LATICINIO, PROTEINA),
            Vaga.de(Papel.AJUSTA_ENERGIA, GORDURA, CARBOIDRATO));

    private final SugestaoSuplementos suplementos = new SugestaoSuplementos();

    /**
     * @param variacao muda a escolha dos alimentos para gerar outra sugestão com as mesmas metas
     */
    public PlanoAlimentar gerar(Perfil perfil, MetaNutricional meta, List<Alimento> catalogo, int variacao) {
        List<Alimento> permitidos = catalogo.stream()
                .filter(a -> a.compativelCom(perfil))
                .sorted(Comparator.comparing(Alimento::id))
                .toList();

        List<RefeicaoSugerida> refeicoes = new ArrayList<>();
        for (TipoRefeicao tipo : TipoRefeicao.values()) {
            refeicoes.add(montarRefeicao(tipo, vagasDe(tipo), meta, permitidos, variacao));
        }

        List<String> observacoes = new ArrayList<>();
        int proteinaPlano = (int) Math.round(refeicoes.stream().mapToDouble(RefeicaoSugerida::proteina).sum());
        int faltaProteina = meta.proteinaG() - proteinaPlano;
        if (faltaProteina > meta.proteinaG() * 0.10) {
            observacoes.add("A sugestão ficou cerca de %d g abaixo da meta de proteína com os alimentos permitidos."
                    .formatted(faltaProteina));
        }
        if (meta.caloriasNoPisoMinimo()) {
            observacoes.add("A meta foi mantida no mínimo de calorias recomendado para uso sem acompanhamento.");
        }
        if (!perfil.alergias().isEmpty() || !perfil.alimentosEvitar().isEmpty()) {
            observacoes.add("Alimentos com suas alergias ou que você pediu para evitar foram retirados. "
                    + "Confira sempre o rótulo: pode haver traços.");
        }
        return new PlanoAlimentar(refeicoes, meta, observacoes,
                suplementos.sugerir(perfil, Math.max(0, faltaProteina)));
    }

    private static List<Vaga> vagasDe(TipoRefeicao tipo) {
        return switch (tipo) {
            case CAFE -> CAFE;
            case ALMOCO, JANTAR -> PRINCIPAL;
            case LANCHE -> LANCHE;
        };
    }

    private RefeicaoSugerida montarRefeicao(TipoRefeicao tipo, List<Vaga> vagas, MetaNutricional meta,
                                            List<Alimento> permitidos, int variacao) {
        double kcalMeta = meta.calorias() * tipo.fracaoDoDia();
        double proteinaMeta = meta.proteinaG() * tipo.fracaoDoDia();

        // Ordem de preenchimento: fixos, proteína, energia. A ordem de exibição segue a das vagas.
        Alimento[] escolhidos = new Alimento[vagas.size()];
        int[] gramas = new int[vagas.size()];
        double kcal = 0;
        double proteina = 0;

        for (Papel papel : Papel.values()) {
            for (int i = 0; i < vagas.size(); i++) {
                Vaga vaga = vagas.get(i);
                if (vaga.papel() != papel) {
                    continue;
                }
                Alimento alimento = escolher(tipo, vaga, i, permitidos, escolhidos, variacao);
                if (alimento == null) {
                    continue;
                }
                int g = switch (papel) {
                    case FIXO -> alimento.porcaoPadraoG();
                    case AJUSTA_PROTEINA -> porcaoPara(proteinaMeta - proteina, alimento.proteina(), alimento);
                    case AJUSTA_ENERGIA -> porcaoPara(kcalMeta - kcal, alimento.kcal(), alimento);
                };
                escolhidos[i] = alimento;
                gramas[i] = g;
                kcal += alimento.kcal() * g / 100.0;
                proteina += alimento.proteina() * g / 100.0;
            }
        }

        // Se o carboidrato bateu na porção máxima e ainda faltam calorias, aumenta as outras porções
        // (exceto verduras) até o máximo de cada uma.
        for (Papel papel : List.of(Papel.AJUSTA_ENERGIA, Papel.FIXO, Papel.AJUSTA_PROTEINA)) {
            for (int i = 0; i < vagas.size(); i++) {
                double falta = kcalMeta - kcal;
                if (falta <= kcalMeta * MARGEM_CALORICA) {
                    break;
                }
                Alimento a = escolhidos[i];
                if (vagas.get(i).papel() != papel || a == null || a.categoria() == VEGETAL) {
                    continue;
                }
                double kcalItem = a.kcal() * gramas[i] / 100.0;
                int novo = Math.max(gramas[i], porcaoPara(kcalItem + falta, a.kcal(), a));
                kcal += a.kcal() * (novo - gramas[i]) / 100.0;
                gramas[i] = novo;
            }
        }

        List<ItemRefeicao> itens = new ArrayList<>();
        for (int i = 0; i < vagas.size(); i++) {
            if (escolhidos[i] != null) {
                itens.add(new ItemRefeicao(escolhidos[i], gramas[i]));
            }
        }
        return new RefeicaoSugerida(tipo, itens, (int) Math.round(kcalMeta));
    }

    private static Alimento escolher(TipoRefeicao tipo, Vaga vaga, int indiceVaga, List<Alimento> permitidos,
                                     Alimento[] jaEscolhidos, int variacao) {
        List<Alimento> candidatos = permitidos.stream()
                .filter(a -> a.refeicoes().contains(tipo))
                .filter(a -> vaga.categorias().contains(a.categoria()))
                .filter(a -> !contem(jaEscolhidos, a))
                .toList();
        if (candidatos.isEmpty()) {
            return null;
        }
        int deslocamento = tipo.ordinal() * 7 + indiceVaga * 3;
        return candidatos.get(Math.floorMod(variacao + deslocamento, candidatos.size()));
    }

    private static boolean contem(Alimento[] lista, Alimento alimento) {
        for (Alimento a : lista) {
            if (a != null && a.id().equals(alimento.id())) {
                return true;
            }
        }
        return false;
    }

    /** Gramas necessárias para cobrir {@code falta} de um nutriente, respeitando a faixa da porção. */
    static int porcaoPara(double falta, double nutrientePor100g, Alimento alimento) {
        double bruto = nutrientePor100g <= 0 ? alimento.porcaoMinG() : falta / nutrientePor100g * 100;
        double limitado = Math.clamp(bruto, alimento.porcaoMinG(), alimento.porcaoMaxG());
        if (alimento.contavel()) {
            int unidade = alimento.gramasUnidade();
            long maxUnidades = Math.max(1, alimento.porcaoMaxG() / unidade);
            long unidades = Math.clamp(Math.round(limitado / unidade), 1, maxUnidades);
            return (int) (unidades * unidade);
        }
        return (int) Math.max(5, Math.round(limitado / 5) * 5);
    }
}
