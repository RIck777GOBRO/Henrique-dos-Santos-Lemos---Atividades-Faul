import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class EventManager {
    private List<Evento> events = new ArrayList<>();
    private int nextId = 1;
    private static final String DATA_FILE = "events.data";

    public EventManager() {
        loadEvents();
    }

    public synchronized void addEvent(Evento e) {
        e.setId(nextId++);
        events.add(e);
        saveEvents();
    }

    public synchronized boolean joinEvent(int eventId, String userEmail) {
        Evento e = findEventById(eventId);
        if (e == null)
            return false;
        if (e.hasParticipant(userEmail))
            return false;
        e.addParticipant(userEmail);
        saveEvents();
        return true;
    }

    public synchronized boolean cancelParticipation(int eventId, String userEmail) {
        Evento e = findEventById(eventId);
        if (e == null)
            return false;
        if (!e.hasParticipant(userEmail))
            return false;
        e.removeParticipant(userEmail);
        saveEvents();
        return true;
    }

    public Evento findEventById(int id) {
        Optional<Evento> opt = events.stream().filter(ev -> ev.getId() == id).findFirst();
        return opt.orElse(null);
    }

    public List<Evento> getAllEvents() {
        return events.stream()
                .sorted(Comparator.comparing(Evento::getDateTime))
                .collect(Collectors.toList());
    }

    public List<Evento> getEventsBycidade(String cidade) {
        return events.stream()
                .filter(e -> e.getcidade().equalsIgnoreCase(cidade))
                .sorted(Comparator.comparing(Evento::getDateTime))
                .collect(Collectors.toList());
    }

    public List<Evento> getUpcomingEvents() {
        return events.stream()
                .filter(e -> !e.hasAlreadyOccurred())
                .sorted(Comparator.comparing(Evento::getDateTime))
                .collect(Collectors.toList());
    }

    public List<Evento> getEventsUserJoined(String userEmail) {
        return events.stream()
                .filter(e -> e.hasParticipant(userEmail))
                .sorted(Comparator.comparing(Evento::getDateTime))
                .collect(Collectors.toList());
    }

    public void saveEvents() {
        Path p = Paths.get(DATA_FILE);
        List<String> lines = events.stream().map(Evento::toDataString).collect(Collectors.toList());
        try {
            Files.write(p, lines);
        } catch (IOException ex) {
            System.out.println("Erro ao salvar events.data: " + ex.getMessage());
        }
    }

    public void loadEvents() {
        Path p = Paths.get(DATA_FILE);
        if (!Files.exists(p))
            return;
        try {
            List<String> lines = Files.readAllLines(p);
            for (String l : lines) {
                if (l.trim().isEmpty())
                    continue;
                try {
                    Evento e = Evento.fromDataString(l);
                    events.add(e);
                } catch (Exception ex) {
                    System.out.println("Linha inválida em events.data (pulada): " + l);
                }
            }
            // set nextId
            int max = events.stream().mapToInt(Evento::getId).max().orElse(0);
            nextId = max + 1;
        } catch (IOException ex) {
            System.out.println("Erro ao ler events.data: " + ex.getMessage());
        }
    }
}
