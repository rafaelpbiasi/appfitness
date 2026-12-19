package br.com.appfitness.aplicacao;

public class PerfilNaoCadastradoException extends RuntimeException {
    public PerfilNaoCadastradoException() {
        super("Cadastre seu perfil primeiro.");
    }
}
