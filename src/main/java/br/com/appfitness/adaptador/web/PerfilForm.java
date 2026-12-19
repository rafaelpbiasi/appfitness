package br.com.appfitness.adaptador.web;

import br.com.appfitness.dominio.perfil.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Objeto do formulário (JavaBean, para o Thymeleaf). Converte para o domínio em {@link #paraPerfil()}. */
public class PerfilForm {

    @Size(max = 80)
    private String nome;

    @NotNull(message = "Informe a idade")
    @Min(value = Perfil.IDADE_MINIMA, message = "Este app é para maiores de 18 anos")
    @Max(value = Perfil.IDADE_MAXIMA, message = "Idade máxima: 100")
    private Integer idade;

    @NotNull(message = "Escolha uma opção")
    private Sexo sexo;

    @NotNull(message = "Informe a altura")
    @DecimalMin(value = "120", message = "Altura mínima: 120 cm")
    @DecimalMax(value = "230", message = "Altura máxima: 230 cm")
    private Double alturaCm;

    @NotNull(message = "Informe o peso")
    @DecimalMin(value = "30", message = "Peso mínimo: 30 kg")
    @DecimalMax(value = "300", message = "Peso máximo: 300 kg")
    private Double pesoKg;

    @NotNull(message = "Escolha uma opção")
    private NivelAtividade nivelAtividade;

    @NotNull(message = "Escolha uma opção")
    private Objetivo objetivo;

    @NotNull(message = "Escolha uma opção")
    private PreferenciaAlimentar preferencia = PreferenciaAlimentar.ONIVORO;

    private List<Alergeno> alergias = new ArrayList<>();

    @Size(max = 400, message = "Texto muito longo")
    private String alimentosEvitar;

    @NotNull(message = "Escolha uma opção")
    @Min(2) @Max(6)
    private Integer diasTreino = 3;

    @NotNull(message = "Escolha uma opção")
    private LocalTreino localTreino = LocalTreino.ACADEMIA;

    @NotNull(message = "Escolha uma opção")
    private Experiencia experiencia = Experiencia.INICIANTE;

    public static PerfilForm de(Perfil p) {
        PerfilForm f = new PerfilForm();
        f.nome = p.nome();
        f.idade = p.idade();
        f.sexo = p.sexo();
        f.alturaCm = p.alturaCm();
        f.pesoKg = p.pesoKg();
        f.nivelAtividade = p.nivelAtividade();
        f.objetivo = p.objetivo();
        f.preferencia = p.preferencia();
        f.alergias = new ArrayList<>(p.alergias());
        f.alimentosEvitar = String.join(", ", p.alimentosEvitar());
        f.diasTreino = p.diasTreino();
        f.localTreino = p.localTreino();
        f.experiencia = p.experiencia();
        return f;
    }

    public Perfil paraPerfil() {
        List<String> evitar = alimentosEvitar == null ? List.of() : Arrays.asList(alimentosEvitar.split(","));
        return new Perfil(nome, idade, sexo, alturaCm, pesoKg, nivelAtividade, objetivo, preferencia,
                alergias == null ? null : java.util.Set.copyOf(alergias), evitar, diasTreino, localTreino, experiencia);
    }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public Integer getIdade() { return idade; }
    public void setIdade(Integer idade) { this.idade = idade; }
    public Sexo getSexo() { return sexo; }
    public void setSexo(Sexo sexo) { this.sexo = sexo; }
    public Double getAlturaCm() { return alturaCm; }
    public void setAlturaCm(Double alturaCm) { this.alturaCm = alturaCm; }
    public Double getPesoKg() { return pesoKg; }
    public void setPesoKg(Double pesoKg) { this.pesoKg = pesoKg; }
    public NivelAtividade getNivelAtividade() { return nivelAtividade; }
    public void setNivelAtividade(NivelAtividade nivelAtividade) { this.nivelAtividade = nivelAtividade; }
    public Objetivo getObjetivo() { return objetivo; }
    public void setObjetivo(Objetivo objetivo) { this.objetivo = objetivo; }
    public PreferenciaAlimentar getPreferencia() { return preferencia; }
    public void setPreferencia(PreferenciaAlimentar preferencia) { this.preferencia = preferencia; }
    public List<Alergeno> getAlergias() { return alergias; }
    public void setAlergias(List<Alergeno> alergias) { this.alergias = alergias; }
    public String getAlimentosEvitar() { return alimentosEvitar; }
    public void setAlimentosEvitar(String alimentosEvitar) { this.alimentosEvitar = alimentosEvitar; }
    public Integer getDiasTreino() { return diasTreino; }
    public void setDiasTreino(Integer diasTreino) { this.diasTreino = diasTreino; }
    public LocalTreino getLocalTreino() { return localTreino; }
    public void setLocalTreino(LocalTreino localTreino) { this.localTreino = localTreino; }
    public Experiencia getExperiencia() { return experiencia; }
    public void setExperiencia(Experiencia experiencia) { this.experiencia = experiencia; }
}
