import java.util.HashMap;
import java.util.Scanner;

public class SistemaLogin {

    private Scanner scanner = new Scanner(System.in);
    private HashMap<Integer, Usuario> usuarios = new HashMap<>();
    private Usuario usuarioLogado;
    private int opcao;

    public void iniciar() {
        do {
            if (usuarioLogado == null) {
                menuInicial();
            } else {
                menuLogado();
            }
        } while (opcao != -1); // -1 = sair de vez do programa
    }

    private void menuInicial() {
        System.out.println("\n========== LOGIN ==========");
        System.out.println("1 - Entrar");
        System.out.println("2 - Cadastrar usuário");
        System.out.println("0 - Sair");
        System.out.print("Escolha uma opção: ");
        opcao = scanner.nextInt();
        scanner.nextLine();

        switch (opcao) {
            case 1: fazerLogin(); break;
            case 2: cadastrarUsuario(); break;
            case 0: opcao = -1; System.out.println("Até mais! 👋"); break;
            default: System.out.println("Opção inválida.");
        }
    }

    private void menuLogado() {
        NivelAcesso nivel = usuarioLogado.getNivel();

        if (nivel == NivelAcesso.ADMIN) {
            System.out.println("\n1 - Listar usuários");
            System.out.println("2 - Buscar usuário");
            System.out.println("3 - Remover usuário");
            System.out.println("4 - Alterar senha de outro usuário");
            System.out.println("5 - Logout");
            System.out.print("Escolha uma opção: ");
            int op = scanner.nextInt();
            scanner.nextLine();
            switch (op) {
                case 1: listarUsuarios(); break;
                case 2: buscarUsuario(); break;
                case 3: removerUsuario(); break;
                case 4: alterarSenhaDeOutro(); break;
                case 5: fazerLogout(); break;
                default: System.out.println("Opção inválida.");
            }

        } else if (nivel == NivelAcesso.FUNCIONARIO) {
            System.out.println("\n1 - Listar usuários");
            System.out.println("2 - Buscar usuário");
            System.out.println("3 - Logout");
            System.out.print("Escolha uma opção: ");
            int op = scanner.nextInt();
            scanner.nextLine();
            switch (op) {
                case 1: listarUsuarios(); break;
                case 2: buscarUsuario(); break;
                case 3: fazerLogout(); break;
                default: System.out.println("Opção inválida.");
            }

        } else { // CLIENTE
            System.out.println("\n1 - Meus dados");
            System.out.println("2 - Alterar senha");
            System.out.println("3 - Logout");
            System.out.print("Escolha uma opção: ");
            int op = scanner.nextInt();
            scanner.nextLine();
            switch (op) {
                case 1: usuarioLogado.mostrarInformacoes(); break;
                case 2: alterarSenhaPropria(); break;
                case 3: fazerLogout(); break;
                default: System.out.println("Opção inválida.");
            }
        }
    }

    private void cadastrarUsuario() {
        try {
            System.out.println("ID:");
            int id = scanner.nextInt();
            scanner.nextLine();

            System.out.println("Nome:");
            String nome = scanner.nextLine();

            System.out.println("Email:");
            String email = scanner.nextLine();

            if (buscarPorEmail(email) != null) {
                System.out.println("Email já existe.");
                return;
            }

            System.out.println("Senha:");
            String senha = scanner.nextLine();

            System.out.println("Tipo (1 - admin, 2 - funcionario, 3 - cliente):");
            int tipo = scanner.nextInt();
            scanner.nextLine();

            Usuario novoUsuario;
            switch (tipo) {
                case 1:
                    novoUsuario = new Administrador(id, nome, email, senha);
                    break;
                case 2:
                    novoUsuario = new Funcionario(id, nome, email, senha);
                    break;
                case 3:
                    novoUsuario = new Cliente(id, nome, email, senha);
                    break;
                default:
                    System.out.println("Tipo inválido.");
                    return;
            }
            usuarios.put(id, novoUsuario);
            System.out.println("Usuário cadastrado com sucesso.");

        } catch (IllegalArgumentException e) {
            System.out.println("Erro ao criar usuário: " + e.getMessage());
        }
    }

    private void fazerLogin() {
        System.out.println("Digite seu email:");
        String email = scanner.nextLine();

        System.out.println("Digite sua senha:");
        String senha = scanner.nextLine();

        Usuario usuario = buscarPorEmail(email);

        if (usuario == null) {
            System.out.println("Usuário não encontrado.");
            return;
        }

        if (usuario.login(senha)) {
            usuarioLogado = usuario;
            System.out.println("Login realizado com sucesso! Bem-vindo(a), " + usuario.getNome() + ".");
        }
    }

    private Usuario buscarPorEmail(String email) {
        for (Usuario u : usuarios.values()) {
            if (u.getEmail().equalsIgnoreCase(email)) {
                return u;
            }
        }
        return null;
    }

    private void listarUsuarios() {
        if (usuarios.isEmpty()) {
            System.out.println("Nenhum usuário cadastrado.");
            return;
        }
        for (Usuario u : usuarios.values()) {
            u.mostrarInformacoes();
            System.out.println("---------");
        }
    }

    private void buscarUsuario() {
        System.out.println("Buscar por (1-ID, 2-Email):");
        int opcaoBusca = scanner.nextInt();
        scanner.nextLine();

        Usuario encontrado = null;
        if (opcaoBusca == 1) {
            System.out.println("Digite o ID:");
            int id = scanner.nextInt();
            scanner.nextLine();
            encontrado = usuarios.get(id);

        } else if (opcaoBusca == 2) {
            System.out.println("Digite o Email:");
            String email = scanner.nextLine();
            encontrado = buscarPorEmail(email);

        } else {
            System.out.println("Opção inválida.");
            return;
        }

        if (encontrado != null) {
            encontrado.mostrarInformacoes();
        } else {
            System.out.println("Usuário não encontrado.");
        }
    }

    private void removerUsuario() {
        System.out.println("ID do usuário a remover:");
        int id = scanner.nextInt();
        scanner.nextLine();

        Usuario alvo = usuarios.get(id);

        if (alvo == null) {
            System.out.println("Usuário com ID " + id + " não existe.");
            return;
        }

        if (alvo.getNivel() == NivelAcesso.ADMIN) {
            int totalAdmins = 0;
            for (Usuario u : usuarios.values()) {
                if (u.getNivel() == NivelAcesso.ADMIN) {
                    totalAdmins++;
                }
            }
            if (totalAdmins <= 1) {
                System.out.println("Não é possível remover o último administrador.");
                return;
            }
        }
        usuarios.remove(id);
        System.out.println("Usuário removido com sucesso.");
    }

    private void alterarSenhaPropria() {
        System.out.println("Senha atual:");
        String senhaAtual = scanner.nextLine();

        System.out.println("Nova senha:");
        String novaSenha = scanner.nextLine();

        usuarioLogado.alterarSenha(senhaAtual, novaSenha);
    }

    private void alterarSenhaDeOutro() {
        System.out.println("ID do usuário:");
        int id = scanner.nextInt();
        scanner.nextLine();

        Usuario alvo = usuarios.get(id);

        if (alvo == null) {
            System.out.println("Usuário com ID " + id + " não existe.");
            return;
        }

        System.out.println("Nova senha:");
        String novaSenha = scanner.nextLine();

        if (novaSenha == null || novaSenha.trim().isEmpty()) {
            System.out.println("Nova senha não pode ser vazia.");
            return;
        }

        alvo.setSenha(novaSenha);
        System.out.println("Senha do usuário " + alvo.getNome() + " alterada com sucesso.");
    }

    private void fazerLogout() {
        usuarioLogado.logout();
        usuarioLogado = null;
    }
}