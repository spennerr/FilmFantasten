package repository;

import java.util.List;
import java.util.Optional;

/**
 * Detta är ett INTERFACE som använder GENERICS (<T>).
 * Det fungerar som ett kontrakt: alla klasser som "implementerar" detta interface
 * lovar att ha metoder för att hämta alla, hitta per ID, spara och ta bort.
 * <T> betyder att vi kan använda detta för vilken klass som helst (Movie, Customer etc.).
 * Detta är ett exempel på ABSTRAKTION.
 */
public interface Repository<T> {
    List<T> findAll();               // Hämta alla objekt av typen T
    Optional<T> findById(int id);    // Hitta ett specifikt objekt (kan vara tomt, därav Optional)
    T save(T entity);                // Spara (eller uppdatera) ett objekt
    void delete(int id);             // Ta bort ett objekt via dess ID
}
