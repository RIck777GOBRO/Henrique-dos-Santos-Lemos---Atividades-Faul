import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final DateTimeFormatter INPUT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static EventManager manager = new EventManager();
    private static User currentUser;

    public static void main(String[] args) {
        System.out.println("=== Sistema de Eventos (Console) ===");
        System.out.println("Carregando eventos do arquivo events.data...");
        // manager já carrega no construtor

        registerOrLoadUser();
        showNotifications();

        while (true) {
            showMenu();
            String opt = scanner.nextLine().trim();
            switch (opt) {
                case "1":
                    createEvent();
                    break;
                case "2":
                    listEventsInMycidade();
                    break;
                case "3":
                    listAllEvents();
                    break;
                case "4":
                    joinEvent();
                    break;
                case "5":
                    cancelParticipation();
                    break;
                case "6":
                    viewMyConfirmedEvents();
                    break;
                case "7":
                    System.out.println("Saindo e salvando...");
                    manager.saveEvents();
                    System.exit(0);
                    break;
                default:
                    System.out.println("Opção inválida. Tente novamente.");
                    break;
            }
        }
    }

    private static void registerOrLoadUser() {
        System.out.println("Cadastre-se para usar o sistema (mínimo: nome, email, cidade).");
        System.out.print("Nome: ");
        String nome = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim().toLowerCase();
        System.out.print("Cidade: ");
        String cidade = scanner.nextLine().trim();
        System.out.print("Telefone (opcional): ");
        String tel = scanner.nextLine().trim();
        currentUser = new User(nome, email, cidade, tel);
        System.out.println("Olá, " + currentUser.getnome() + "! Você está registrado como: " + currentUser);
    }

    private static void showMenu() {
        System.out.println("\n--- Menu ---");
        System.out.println("1 - Criar evento");
        System.out.println("2 - Listar eventos na minha cidade (" + currentUser.getcidade() + ")");
        System.out.println("3 - Listar todos os eventos");
        System.out.println("4 - Confirmar participação em evento (por ID)");
        System.out.println("5 - Cancelar participação em evento (por ID)");
        System.out.println("6 - Ver meus eventos confirmados");
        System.out.println("7 - Sair (salvar)");
        System.out.print("Escolha: ");
    }

    private static void createEvent() {
        try {
            System.out.println("=== Criar Evento ===");
            System.out.print("Nome: ");
            String name = scanner.nextLine().trim();
            System.out.print("Endereço: ");
            String addr = scanner.nextLine().trim();
            System.out.print("Categoria (ex: FESTA, ESPORTE, SHOW, CONFERENCIA, OUTRO): ");
            String cat = scanner.nextLine().trim();
            System.out.print("Data e hora (formato: yyyy-MM-dd HH:mm): ");
            String dtStr = scanner.nextLine().trim();
            LocalDateTime dt = LocalDateTime.parse(dtStr, INPUT_FMT);
            System.out.print("Descrição: ");
            String desc = scanner.nextLine().trim();
            System.out.print("Duração em horas (enter para 2): ");
            String durStr = scanner.nextLine().trim();
            int dur = durStr.isEmpty() ? 2 : Integer.parseInt(durStr);
            System.out.print("Cidade do evento: ");
            String cidade = scanner.nextLine().trim();

            Evento e = new Evento(name, addr, cat, dt, desc, dur, cidade);
            manager.addEvent(e);
            System.out.println("Evento criado com sucesso! ID = " + e.getId());
        } catch (Exception ex) {
            System.out.println("Erro ao criar evento: " + ex.getMessage());
        }
    }

    private static void listEventsInMycidade() {
        System.out.println("=== Eventos em " + currentUser.getcidade() + " ===");
        List<Evento> evs = manager.getEventsBycidade(currentUser.getcidade());
        if (evs.isEmpty()) {
            System.out.println("Nenhum evento cadastrado nessa cidade.");
            return;
        }
        for (Evento e : evs) {
            printEventWithStatus(e);
        }
    }

    private static void listAllEvents() {
        System.out.println("=== Todos os eventos (ordenados por horário) ===");
        List<Evento> evs = manager.getAllEvents();
        if (evs.isEmpty()) {
            System.out.println("Nenhum evento cadastrado.");
            return;
        }
        for (Evento e : evs)
            printEventWithStatus(e);
    }

    private static void joinEvent() {
        try {
            System.out.print("Informe o ID do evento para confirmar participação: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            boolean ok = manager.joinEvent(id, currentUser.getEmail());
            if (ok)
                System.out.println("Participação confirmada no evento " + id);
            else
                System.out.println("Não foi possível confirmar (já participa ou ID inválido).");
        } catch (Exception ex) {
            System.out.println("Entrada inválida.");
        }
    }

    private static void cancelParticipation() {
        try {
            System.out.print("Informe o ID do evento para cancelar sua participação: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            boolean ok = manager.cancelParticipation(id, currentUser.getEmail());
            if (ok)
                System.out.println("Participação cancelada no evento " + id);
            else
                System.out.println("Não foi possível cancelar (não participa ou ID inválido).");
        } catch (Exception ex) {
            System.out.println("Entrada inválida.");
        }
    }

    private static void viewMyConfirmedEvents() {
        System.out.println("=== Meus eventos confirmados ===");
        List<Evento> evs = manager.getEventsUserJoined(currentUser.getEmail());
        if (evs.isEmpty()) {
            System.out.println("Você não confirmou presença em nenhum evento.");
            return;
        }
        for (Evento e : evs)
            printEventWithStatus(e);
    }

    private static void printEventWithStatus(Evento e) {
        String status = e.isHappeningNow() ? "[OCORRENDO AGORA]"
                : (e.hasAlreadyOccurred() ? "[JÁ OCORREU]" : "[FUTURO]");
        System.out.println(e.toString() + " " + status);
    }

    private static void showNotifications() {
        System.out.println("\nNotificações: eventos ocorrendo agora na sua cidade:");
        List<Evento> nowIncidade = manager.getEventsBycidade(currentUser.getcidade())
                .stream()
                .filter(Evento::isHappeningNow)
                .toList();
        if (nowIncidade.isEmpty())
            System.out.println("Nenhum evento ocorrendo neste momento na sua cidade.");
        else {
            for (Evento e : nowIncidade) {
                System.out.println(">> " + e.getnome() + " (ID " + e.getId() + ") está ocorrendo agora! Endereço: "
                        + e.getEndereço());
            }
        }
    }
}
