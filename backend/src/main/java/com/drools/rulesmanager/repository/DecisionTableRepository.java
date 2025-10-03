package com.drools.rulesmanager.repository;

import com.drools.rulesmanager.model.DecisionTable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class DecisionTableRepository {
    private DecisionTable currentTable;
    private DecisionTable originalTable;

    public void save(DecisionTable table) {
        this.currentTable = table;
    }

    public void saveOriginal(DecisionTable table) {
        this.originalTable = table;
    }

    public Optional<DecisionTable> getCurrent() {
        return Optional.ofNullable(currentTable);
    }

    public Optional<DecisionTable> getOriginal() {
        return Optional.ofNullable(originalTable);
    }

    public void clear() {
        this.currentTable = null;
        this.originalTable = null;
    }
}
