public class User {
    private String nome;
    private String email;
    private String cidade;
    private String celular; // opcional

    public User(String nome, String email, String cidade, String celular) {
        this.nome = nome;
        this.email = email.toLowerCase();
        this.cidade = cidade;
        this.celular = celular;
    }

    public String getnome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getcidade() {
        return cidade;
    }

    public String getcelular() {
        return celular;
    }

    @Override
    public String toString() {
        return String.format("%s <%s> - %s (tel: %s)", nome, email, cidade, celular);
    }
}
