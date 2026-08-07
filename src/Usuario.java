public abstract class Usuario implements Autenticavel {
    protected int id;
    protected String nome;
    protected String email;
    protected String senha;
    protected NivelAcesso nivel;
    protected int tentativasErradas;
    protected boolean bloqueado;

    public Usuario(int id, String nome, String email, String senha, NivelAcesso nivel) {
        if (senha == null || senha.trim().isEmpty()) {
            throw new IllegalArgumentException("Senha não pode ser vazia.");
        }
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.nivel = nivel;
        this.tentativasErradas = 0;
        this.bloqueado = false;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getSenha() { return senha; }
    public NivelAcesso getNivel() { return nivel; }
    public boolean getBloqueado() { return bloqueado; }

    public void setSenha(String novaSenha) {
        this.senha = novaSenha;
    }

    public boolean login(String senha) {
        if (bloqueado) {
            System.out.println("Conta bloqueada.");
            return false;
        }

        if (autenticar(senha)) {
            tentativasErradas = 0;
            return true;
        }

        tentativasErradas++;
        if (tentativasErradas >= 3) {
            bloqueado = true;
            System.out.println("Senha incorreta. Conta bloqueada.");
        } else {
            System.out.println("Senha incorreta.");
        }
        return false;
    }

    public void logout() {
        System.out.println("Encerrando sessão");
    }

    public void alterarSenha(String senhaAtual, String novaSenha) {
        if (!this.senha.equals(senhaAtual)) {
            System.out.println("Senha atual incorreta.");
            return;
        }
        if (novaSenha == null || novaSenha.trim().isEmpty()) {
            System.out.println("Nova senha não pode ser vazia.");
            return;
        }
        this.senha = novaSenha;
        System.out.println("Senha alterada com sucesso.");
    }

    public abstract void mostrarInformacoes();
}