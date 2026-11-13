package ma.ensa.caisse.model;

import jakarta.persistence.*;

/** Table du restaurant ("Table" est un mot réservé SQL). */
@Entity
@Table(name = "table_restaurant")
public class TableRestaurant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private int numero;

    @Column(nullable = false)
    private int capacite;

    @Column(nullable = false)
    private boolean active = true;

    public TableRestaurant() { }

    public TableRestaurant(int numero, int capacite) {
        this.numero = numero;
        this.capacite = capacite;
    }

    public Long getId() { return id; }
    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }
    public int getCapacite() { return capacite; }
    public void setCapacite(int capacite) { this.capacite = capacite; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
