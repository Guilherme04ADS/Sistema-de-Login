public class Administrador extends Usuario implements Autenticavel {

    public Administrador(int id, String nome, String email, String senha) {
        super(id, nome, email, senha, NivelAcesso.ADMIN);
    }

    @Override
    public boolean autenticar(String senha) {
        return this.getSenha().equals(senha);
    }

    @Override
    public void mostrarInformacoes() {
        System.out.println("ID: " + getId());
        System.out.println("Nome: " + getNome());
        System.out.println("Email: " + getEmail());
        System.out.println("Nível: " + getNivel());
    }
}