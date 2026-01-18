package github.com.dusansisarica.videogameshop.repository;

import github.com.dusansisarica.videogameshop.model.CentralInventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Set;

public interface CentralInventoryRepository extends JpaRepository<CentralInventory, Integer> {

    CentralInventory findByGameID(Integer gameId);
    List<CentralInventory> findByGameIDIn(Set<Integer> gameIds);

}
