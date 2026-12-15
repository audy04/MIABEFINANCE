package com.memoire.miabefinance.repository;

import com.memoire.miabefinance.domain.Tontine;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;

public interface TontineRepositoryWithBagRelationships {
    Optional<Tontine> fetchBagRelationships(Optional<Tontine> tontine);

    List<Tontine> fetchBagRelationships(List<Tontine> tontines);

    Page<Tontine> fetchBagRelationships(Page<Tontine> tontines);
}
