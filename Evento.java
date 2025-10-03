import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Set;

public class Evento {
    private int id;
    private String nome;
    private String Endereço;
    private String Categoria;
    private LocalDateTime dateTime;
    private String descrição;
    private int Duração_em_horas; // opcional, default 2
    private String cidade;
    private Set<String> participants = new HashSet<>();

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public Evento(int id, String nome, String Endereço, String Categoria, LocalDateTime dateTime,
            String descrição, int Duração_em_horas, String cidade) {
        this.id = id;
        this.nome = sanitize(nome);
        this.Endereço = sanitize(Endereço);
        this.Categoria = sanitize(Categoria);
        this.dateTime = dateTime;
        this.descrição = sanitize(descrição);
        this.Duração_em_horas = Duração_em_horas;
        this.cidade = sanitize(cidade);
    }

    public Evento(String nome, String Endereço, String Categoria, LocalDateTime dateTime,
            String descrição, int Duração_em_horas, String cidade) {
        this(0, nome, Endereço, Categoria, dateTime, descrição, Duração_em_horas, cidade);
    }

    // Getters / setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getnome() {
        return nome;
    }

    public String getEndereço() {
        return Endereço;
    }

    public String getCategoria() {
        return Categoria;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public String getdescrição() {
        return descrição;
    }

    public int getDuração_em_horas() {
        return Duração_em_horas;
    }

    public String getcidade() {
        return cidade;
    }

    public Set<String> getParticipants() {
        return participants;
    }

    public void addParticipant(String email) {
        participants.add(email.toLowerCase());
    }

    public void removeParticipant(String email) {
        participants.remove(email.toLowerCase());
    }

    public boolean hasParticipant(String email) {
        return participants.contains(email.toLowerCase());
    }

    public boolean isHappeningNow() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime end = dateTime.plusHours(Duração_em_horas);
        return !now.isBefore(dateTime) && now.isBefore(end);
    }

    public boolean hasAlreadyOccurred() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime end = dateTime.plusHours(Duração_em_horas);
        return now.isAfter(end) || now.isEqual(end);
    }

    public String toDataString() {
        String joined = String.join(",", participants);
        // id|nome|Endereço|Categoria|yyyy-MM-dd HH:mm|descrição|duration|cidade|p1,p2
        return id + "|" + nome + "|" + Endereço + "|" + Categoria + "|" +
                dateTime.format(FORMATTER) + "|" + descrição + "|" + Duração_em_horas + "|" +
                cidade + "|" + joined;
    }

    public static Evento fromDataString(String line) {
        String[] tokens = line.split("\\|", -1);
        // expected 9 tokens (last may be empty)
        int id = Integer.parseInt(tokens[0]);
        String nome = tokens[1];
        String Endereço = tokens[2];
        String Categoria = tokens[3];
        LocalDateTime dt = LocalDateTime.parse(tokens[4], FORMATTER);
        String descrição = tokens[5];
        int duration = Integer.parseInt(tokens[6]);
        String cidade = tokens[7];
        Evento e = new Evento(id, nome, Endereço, Categoria, dt, descrição, duration, cidade);
        if (tokens.length > 8 && !tokens[8].isEmpty()) {
            String[] parts = tokens[8].split(",");
            for (String p : parts) {
                if (!p.trim().isEmpty())
                    e.addParticipant(p.trim());
            }
        }
        return e;
    }

    private String sanitize(String s) {
        if (s == null)
            return "";
        return s.replace("|", "/"); // evita quebra do separador
    }

    @Override
    public String toString() {
        return String.format("ID:%d | %s | %s | %s | %s | %s | %dh | cidade:%s | confirmados:%d",
                id, nome, Categoria, Endereço, dateTime.format(FORMATTER), descrição,
                Duração_em_horas, cidade, participants.size());
    }
}
