package interfaces;

import java.util.List;
import java.util.Optional;

// Generics Repository using interface to hide the data and interface to create 

public interface  IRepository <T, ID> {

    void save (T entity);

    List<T> findAll();

    Optional <T> findById(ID id);

    void update (ID id, T entity);

    void delete (ID id);
    
}
